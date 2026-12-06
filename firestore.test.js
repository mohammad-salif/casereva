import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} from '@firebase/rules-unit-testing';
import {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  collection,
  getDocs,
  query,
  where,
} from 'firebase/firestore';

const PROJECT_ID = 'gen-lang-client-0798351584';
const DATABASE_ID = 'ai-studio-android-atelier-e425b678-7a30-40a3-8ffa-485ad119ed62';

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: readFileSync('firestore.rules', 'utf8'),
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

after(async () => {
  await testEnv?.cleanup();
});

function dbFor(uid) {
  const ctx = uid ? testEnv.authenticatedContext(uid) : testEnv.unauthenticatedContext();
  return ctx.firestore(DATABASE_ID);
}

test('unauthenticated users cannot read or write user profiles or shared summaries', async () => {
  const anonDb = dbFor(null);
  await assertFails(getDoc(doc(anonDb, 'users/alice')));
  await assertFails(setDoc(doc(anonDb, 'users/alice'), {
    uid: 'alice',
    displayName: 'Alice',
    inviteCode: 'ARCH1234',
    xp: 0,
    level: 1,
  }));
  await assertFails(getDoc(doc(anonDb, 'sharedSummaries/alice')));
  await assertFails(getDoc(doc(anonDb, 'inviteDirectory/ARCH1234')));
});

test('owner can create and read own profile, cardProgress, compositionLogs, books; other users are denied', async () => {
  const aliceDb = dbFor('alice');
  const bobDb = dbFor('bob');

  await assertSucceeds(setDoc(doc(aliceDb, 'users/alice'), {
    uid: 'alice',
    displayName: 'Alice Architect',
    inviteCode: 'ARCH2026',
    xp: 120,
    level: 1,
  }));
  await assertSucceeds(getDoc(doc(aliceDb, 'users/alice')));
  await assertFails(getDoc(doc(bobDb, 'users/alice')));
  await assertFails(updateDoc(doc(bobDb, 'users/alice'), { xp: 9999 }));

  await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/cardProgress/deck1_02'), {
    cardId: 'deck1_02',
    deckId: 1,
    cardNumber: 2,
    status: 'APPROVED',
  }));
  await assertFails(getDoc(doc(bobDb, 'users/alice/cardProgress/deck1_02')));

  await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/compositionLogs/2026-12-06'), {
    dateKey: '2026-12-06',
    artistName: 'Tadao Ando',
    status: 'BLOOMED',
    durationSeconds: 900,
  }));
  await assertFails(setDoc(doc(aliceDb, 'users/alice/compositionLogs/2026-12-07'), {
    dateKey: '2026-12-07',
    artistName: 'Tadao Ando',
    status: 'INVALID_STATUS',
    durationSeconds: 900,
  }));

  await assertSucceeds(setDoc(doc(aliceDb, 'users/alice/books/book1'), {
    bookId: 'book1',
    title: 'Towards a New Architecture',
    author: 'Le Corbusier',
    progressPercent: 100,
    completed: true,
  }));
});

test('inviteDirectory allows exact get for signed-in users but forbids list discovery', async () => {
  const aliceDb = dbFor('alice');
  const bobDb = dbFor('bob');

  await assertSucceeds(setDoc(doc(aliceDb, 'inviteDirectory/ARCH2026'), {
    inviteCode: 'ARCH2026',
    ownerUid: 'alice',
    displayName: 'Alice Architect',
  }));

  // Exact lookup succeeds
  await assertSucceeds(getDoc(doc(bobDb, 'inviteDirectory/ARCH2026')));
  // Listing/enumeration fails (no public discovery)
  await assertFails(getDocs(collection(bobDb, 'inviteDirectory')));
  // Spoofing someone else's invite fails
  await assertFails(setDoc(doc(bobDb, 'inviteDirectory/FAKE9999'), {
    inviteCode: 'FAKE9999',
    ownerUid: 'alice',
    displayName: 'Spoof',
  }));
});

test('friendRequests and sharedSummaries enforce two-party confirmation and friend-only visibility', async () => {
  const aliceDb = dbFor('alice');
  const bobDb = dbFor('bob');
  const charlieDb = dbFor('charlie');

  // Bob initiates request to Alice
  await assertSucceeds(setDoc(doc(bobDb, 'friendRequests/alice_bob'), {
    requestId: 'alice_bob',
    fromUid: 'bob',
    fromName: 'Bob',
    toUid: 'alice',
    toName: 'Alice',
    memberUids: ['bob', 'alice'],
    status: 'PENDING',
  }));

  // Charlie cannot read request
  await assertFails(getDoc(doc(charlieDb, 'friendRequests/alice_bob')));
  // Sender Bob cannot self-accept his own request
  await assertFails(updateDoc(doc(bobDb, 'friendRequests/alice_bob'), { status: 'ACCEPTED' }));
  // Recipient Alice can accept
  await assertSucceeds(updateDoc(doc(aliceDb, 'friendRequests/alice_bob'), { status: 'ACCEPTED' }));

  // Alice writes sharedSummary granting Bob access
  await assertSucceeds(setDoc(doc(aliceDb, 'sharedSummaries/alice'), {
    uid: 'alice',
    displayName: 'Alice Architect',
    xp: 240,
    level: 2,
    friendUids: ['bob'],
  }));

  // Bob can read Alice's sharedSummary, Charlie cannot
  await assertSucceeds(getDoc(doc(bobDb, 'sharedSummaries/alice')));
  await assertFails(getDoc(doc(charlieDb, 'sharedSummaries/alice')));
  await assertSucceeds(getDocs(query(collection(bobDb, 'sharedSummaries'), where('friendUids', 'array-contains', 'bob'))));
});

test('partnerNudges enforces membership and message validation', async () => {
  const aliceDb = dbFor('alice');
  const charlieDb = dbFor('charlie');

  await assertSucceeds(setDoc(doc(aliceDb, 'partnerNudges/n1'), {
    nudgeId: 'n1',
    fromUid: 'alice',
    fromName: 'Alice',
    toUid: 'bob',
    memberUids: ['alice', 'bob'],
    message: 'Great section sketch today!',
  }));

  await assertFails(getDoc(doc(charlieDb, 'partnerNudges/n1')));
  await assertFails(setDoc(doc(charlieDb, 'partnerNudges/n2'), {
    nudgeId: 'n2',
    fromUid: 'alice',
    toUid: 'bob',
    memberUids: ['alice', 'bob'],
    message: 'Impersonated nudge',
  }));
});
