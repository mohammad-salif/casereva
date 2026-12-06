package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.firebase.FirestoreErrorHandler
import com.example.firebase.OperationType
import com.example.model.AiReviewResult
import com.example.model.BookEntry
import com.example.model.CardProgress
import com.example.model.CardSourceFlag
import com.example.model.CardStatus
import com.example.model.ChallengeCard
import com.example.model.CompositionLog
import com.example.model.CompositionStatus
import com.example.model.DailyUnlockRule
import com.example.model.ExpeditionProgress
import com.example.model.FriendGateMode
import com.example.model.FriendLink
import com.example.model.FriendRequest
import com.example.model.PartnerNudge
import com.example.model.ReviewOutcome
import com.example.model.SavedInfluence
import com.example.model.SharedSummary
import com.example.model.StudioProgress
import com.example.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class AtelierRepository(private val context: Context) {

    private val db: FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private val isoDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayDateKey(): String = isoDateFormat.format(Date())

    fun parseDate(dateKey: String): Date? = runCatching { isoDateFormat.parse(dateKey) }.getOrNull()

    fun daysSince(startDateKey: String): Int {
        val start = parseDate(startDateKey) ?: return 0
        val today = parseDate(todayDateKey()) ?: return 0
        val diff = today.time - start.time
        return (diff / (1000L * 60L * 60L * 24L)).toInt().coerceAtLeast(0)
    }

    fun pastDateKeysBetween(startDateKey: String): List<String> {
        val start = parseDate(startDateKey) ?: return emptyList()
        val todayStr = todayDateKey()
        val today = parseDate(todayStr) ?: return emptyList()
        val cal = Calendar.getInstance().apply { time = start }
        val result = mutableListOf<String>()
        while (cal.time.before(today)) {
            val key = isoDateFormat.format(cal.time)
            if (key != todayStr) result.add(key)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    suspend fun ensureUserInitialized(firebaseUser: FirebaseUser): Result<Unit> {
        return try {
            val uid = firebaseUser.uid
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val today = todayDateKey()
            val cleanName = firebaseUser.displayName?.take(80)?.ifBlank { null } ?: "Architect"
            if (!snap.exists()) {
                val inviteCode = generateInviteCode(uid)
                val initialData = mapOf(
                    "uid" to uid,
                    "displayName" to cleanName,
                    "photoUrl" to (firebaseUser.photoUrl?.toString() ?: ""),
                    "inviteCode" to inviteCode,
                    "xp" to 0,
                    "level" to 1,
                    "currentStreak" to 0,
                    "longestStreak" to 0,
                    "bloomedFlowers" to 0,
                    "restingBuds" to 0,
                    "unlockedExpeditionCount" to 0,
                    "activePartnerUid" to "",
                    "requireFriendProgressionGate" to false,
                    "friendGateMode" to FriendGateMode.NONE.name,
                    "dailyUnlockRule" to DailyUnlockRule.ONE_PER_DAY.name,
                    "lastDailyUnlockDate" to today,
                    "lastCompositionDate" to "",
                    "hasCompletedOnboarding" to false,
                    "selectedDeckId" to 1,
                    "notificationEnabled" to false,
                    "notificationHour" to 9,
                    "notificationMinute" to 0,
                    "eveningReminderEnabled" to false,
                    "customLevelNames" to "{}",
                    "journeyStartDate" to today,
                    "milestoneAssessmentPassed" to false,
                    "level2Unlocked" to false,
                    "milestoneDefenseNotes" to "",
                    "milestoneReviewFeedback" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userRef.set(initialData).await()

                // Register exact-code lookup document
                db.collection("inviteDirectory").document(inviteCode).set(
                    mapOf(
                        "inviteCode" to inviteCode,
                        "ownerUid" to uid,
                        "displayName" to cleanName,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Seed starter card in Deck 1 (Card 02 since Card 01 is missing in source)
                userRef.collection("cardProgress").document("deck1_02").set(
                    mapOf(
                        "cardId" to "deck1_02",
                        "deckId" to 1,
                        "cardNumber" to 2,
                        "checklistDone" to emptyList<Int>(),
                        "draftNotes" to "",
                        "competitionBrief" to "",
                        "selectedSeason" to 1,
                        "status" to CardStatus.AVAILABLE.name,
                        "reviewFeedback" to "",
                        "missingItems" to emptyList<String>(),
                        "submissionLabel" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Create privacy-safe SharedSummary
                db.collection("sharedSummaries").document(uid).set(
                    mapOf(
                        "uid" to uid,
                        "displayName" to cleanName,
                        "xp" to 0,
                        "level" to 1,
                        "currentStreak" to 0,
                        "bloomedFlowers" to 0,
                        "completedCards" to 0,
                        "completedStudios" to 0,
                        "completedExpeditions" to 0,
                        "friendUids" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                // Ensure invite directory and shared summary exist for older docs
                val inviteCode = snap.getString("inviteCode").orEmpty().ifBlank { generateInviteCode(uid) }
                val summaryRef = db.collection("sharedSummaries").document(uid)
                if (!summaryRef.get().await().exists()) {
                    summaryRef.set(
                        mapOf(
                            "uid" to uid,
                            "displayName" to (snap.getString("displayName") ?: cleanName),
                            "xp" to (snap.getLong("xp")?.toInt() ?: 0),
                            "level" to (snap.getLong("level")?.toInt() ?: 1),
                            "currentStreak" to (snap.getLong("currentStreak")?.toInt() ?: 0),
                            "bloomedFlowers" to (snap.getLong("bloomedFlowers")?.toInt() ?: 0),
                            "completedCards" to 0,
                            "completedStudios" to 0,
                            "completedExpeditions" to 0,
                            "friendUids" to emptyList<String>(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                val inviteRef = db.collection("inviteDirectory").document(inviteCode)
                if (!inviteRef.get().await().exists()) {
                    inviteRef.set(
                        mapOf(
                            "inviteCode" to inviteCode,
                            "ownerUid" to uid,
                            "displayName" to (snap.getString("displayName") ?: cleanName),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/${firebaseUser.uid}")
            Result.failure(e)
        }
    }

    private fun generateInviteCode(uid: String): String {
        val base = uid.uppercase().filter { it.isLetterOrDigit() }.take(4).padEnd(4, 'A')
        val suffix = UUID.randomUUID().toString().uppercase().filter { it.isLetterOrDigit() }.take(4)
        return "$base$suffix"
    }

    fun observeProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val ref = db.collection("users").document(uid)
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.GET, "users/$uid")
                return@addSnapshotListener
            }
            if (snap != null && snap.exists()) {
                trySend(parseProfile(snap))
            } else {
                trySend(null)
            }
        }
        awaitClose { reg.remove() }
    }

    fun observeCardProgress(uid: String): Flow<Map<String, CardProgress>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("cardProgress")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/cardProgress")
                return@addSnapshotListener
            }
            val map = buildMap {
                snap?.documents?.forEach { doc ->
                    val statusStr = doc.getString("status") ?: CardStatus.LOCKED.name
                    val status = runCatching { CardStatus.valueOf(statusStr) }.getOrDefault(CardStatus.LOCKED)
                    val checklist = (doc.get("checklistDone") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()
                    val missing = (doc.get("missingItems") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                    val id = doc.getString("cardId") ?: doc.id
                    put(
                        id,
                        CardProgress(
                            cardId = id,
                            deckId = doc.getLong("deckId")?.toInt() ?: 1,
                            cardNumber = doc.getLong("cardNumber")?.toInt() ?: 1,
                            checklistDone = checklist,
                            draftNotes = doc.getString("draftNotes") ?: "",
                            competitionBrief = doc.getString("competitionBrief") ?: "",
                            selectedSeason = doc.getLong("selectedSeason")?.toInt() ?: 1,
                            status = status,
                            reviewFeedback = doc.getString("reviewFeedback") ?: "",
                            missingItems = missing,
                            submissionLabel = doc.getString("submissionLabel") ?: ""
                        )
                    )
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observeCompositionLogs(uid: String): Flow<Map<String, CompositionLog>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("compositionLogs")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/compositionLogs")
                return@addSnapshotListener
            }
            val map = buildMap {
                snap?.documents?.forEach { doc ->
                    val statusStr = doc.getString("status") ?: CompositionStatus.BLOOMED.name
                    val status = runCatching { CompositionStatus.valueOf(statusStr) }.getOrDefault(CompositionStatus.BLOOMED)
                    val key = doc.getString("dateKey") ?: doc.id
                    put(
                        key,
                        CompositionLog(
                            dateKey = key,
                            artistName = doc.getString("artistName") ?: "",
                            studyTitle = doc.getString("studyTitle") ?: "",
                            durationSeconds = doc.getLong("durationSeconds")?.toInt() ?: 900,
                            notes = doc.getString("notes") ?: "",
                            status = status,
                            sourceMode = doc.getString("sourceMode") ?: "SKETCH"
                        )
                    )
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observeStudioProgress(uid: String): Flow<Map<Int, StudioProgress>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("studioProgress")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/studioProgress")
                return@addSnapshotListener
            }
            val map = buildMap {
                snap?.documents?.forEach { doc ->
                    val studioId = doc.getLong("studioId")?.toInt() ?: doc.id.toIntOrNull() ?: return@forEach
                    val done = (doc.get("deliverablesDone") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList()
                    put(
                        studioId,
                        StudioProgress(
                            studioId = studioId,
                            deliverablesDone = done,
                            notes = doc.getString("notes") ?: "",
                            status = doc.getString("status") ?: "LOCKED"
                        )
                    )
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observeExpeditionProgress(uid: String): Flow<Map<Int, ExpeditionProgress>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("expeditionProgress")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/expeditionProgress")
                return@addSnapshotListener
            }
            val map = buildMap {
                snap?.documents?.forEach { doc ->
                    val expId = doc.getLong("expeditionId")?.toInt() ?: doc.id.toIntOrNull() ?: return@forEach
                    put(
                        expId,
                        ExpeditionProgress(
                            expeditionId = expId,
                            selectedBriefIndex = doc.getLong("selectedBriefIndex")?.toInt() ?: 0,
                            notes = doc.getString("notes") ?: "",
                            status = doc.getString("status") ?: "LOCKED"
                        )
                    )
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observeBooks(uid: String): Flow<List<BookEntry>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("books")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/books")
                return@addSnapshotListener
            }
            val items = snap?.documents?.map { doc ->
                BookEntry(
                    bookId = doc.getString("bookId") ?: doc.id,
                    title = doc.getString("title") ?: "",
                    author = doc.getString("author") ?: "",
                    progressPercent = doc.getLong("progressPercent")?.toInt() ?: 0,
                    completed = doc.getBoolean("completed") ?: false,
                    notes = doc.getString("notes") ?: "",
                    linkedTargetId = doc.getString("linkedTargetId") ?: "",
                    linkedTargetLabel = doc.getString("linkedTargetLabel") ?: ""
                )
            } ?: emptyList()
            trySend(items)
        }
        awaitClose { reg.remove() }
    }

    fun observeSavedInfluences(uid: String): Flow<Map<String, SavedInfluence>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("savedInfluences")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/savedInfluences")
                return@addSnapshotListener
            }
            val map = buildMap {
                snap?.documents?.forEach { doc ->
                    val id = doc.getString("influenceId") ?: doc.id
                    put(
                        id,
                        SavedInfluence(
                            influenceId = id,
                            name = doc.getString("name") ?: "",
                            notes = doc.getString("notes") ?: ""
                        )
                    )
                }
            }
            trySend(map)
        }
        awaitClose { reg.remove() }
    }

    fun observeFriends(uid: String): Flow<List<FriendLink>> = callbackFlow {
        val ref = db.collection("users").document(uid).collection("friends")
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "users/$uid/friends")
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { doc ->
                FriendLink(
                    friendUid = doc.getString("friendUid") ?: doc.id,
                    displayName = doc.getString("displayName") ?: "Architect",
                    isAccountabilityPartner = doc.getBoolean("isAccountabilityPartner") ?: false
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>> = callbackFlow {
        val ref = db.collection("friendRequests")
            .whereArrayContains("memberUids", uid)
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "friendRequests")
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { doc ->
                FriendRequest(
                    requestId = doc.getString("requestId") ?: doc.id,
                    fromUid = doc.getString("fromUid") ?: "",
                    fromName = doc.getString("fromName") ?: "",
                    toUid = doc.getString("toUid") ?: "",
                    toName = doc.getString("toName") ?: "",
                    memberUids = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    status = doc.getString("status") ?: "PENDING"
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeFriendSummaries(uid: String): Flow<List<SharedSummary>> = callbackFlow {
        val ref = db.collection("sharedSummaries")
            .whereArrayContains("friendUids", uid)
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "sharedSummaries")
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { doc -> parseSharedSummary(doc) } ?: emptyList()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observePartnerNudges(uid: String): Flow<List<PartnerNudge>> = callbackFlow {
        val ref = db.collection("partnerNudges")
            .whereArrayContains("memberUids", uid)
        val reg = ref.addSnapshotListener(MetadataChanges.EXCLUDE) { snap, err ->
            if (err != null) {
                FirestoreErrorHandler.handleFirestoreError(err, OperationType.LIST, "partnerNudges")
                return@addSnapshotListener
            }
            val list = snap?.documents?.map { doc ->
                PartnerNudge(
                    nudgeId = doc.getString("nudgeId") ?: doc.id,
                    fromUid = doc.getString("fromUid") ?: "",
                    fromName = doc.getString("fromName") ?: "",
                    toUid = doc.getString("toUid") ?: "",
                    memberUids = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                    message = doc.getString("message") ?: ""
                )
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    // Mutations

    suspend fun completeOnboarding(uid: String, selectedDeckId: Int): Result<Unit> = runFirestoreWrite("users/$uid") {
        db.collection("users").document(uid).update(
            mapOf(
                "hasCompletedOnboarding" to true,
                "selectedDeckId" to selectedDeckId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        // Unlock starter card of chosen deck immediately if not deck 1
        val starterCard = starterCardForDeck(selectedDeckId)
        val cardRef = db.collection("users").document(uid).collection("cardProgress").document(starterCard.id)
        if (!cardRef.get().await().exists()) {
            cardRef.set(
                mapOf(
                    "cardId" to starterCard.id,
                    "deckId" to starterCard.deckId,
                    "cardNumber" to starterCard.number,
                    "checklistDone" to emptyList<Int>(),
                    "draftNotes" to "",
                    "competitionBrief" to (starterCard.defaultCompetitionBrief ?: ""),
                    "selectedSeason" to 1,
                    "status" to CardStatus.AVAILABLE.name,
                    "reviewFeedback" to "",
                    "missingItems" to emptyList<String>(),
                    "submissionLabel" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun selectActiveDeck(uid: String, deckId: Int, dailyRule: DailyUnlockRule): Result<Unit> = runFirestoreWrite("users/$uid") {
        val userRef = db.collection("users").document(uid)
        userRef.update(
            mapOf(
                "selectedDeckId" to deckId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        // Ensure the starter card of each parallel territory is immediately available when explored
        val starter = starterCardForDeck(deckId)
        val starterRef = userRef.collection("cardProgress").document(starter.id)
        if (!starterRef.get().await().exists()) {
            starterRef.set(
                mapOf(
                    "cardId" to starter.id,
                    "deckId" to starter.deckId,
                    "cardNumber" to starter.number,
                    "checklistDone" to emptyList<Int>(),
                    "draftNotes" to "",
                    "competitionBrief" to (starter.defaultCompetitionBrief ?: ""),
                    "selectedSeason" to 1,
                    "status" to CardStatus.AVAILABLE.name,
                    "reviewFeedback" to "",
                    "missingItems" to emptyList<String>(),
                    "submissionLabel" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun saveMilestoneAssessmentResult(
        uid: String,
        defenseNotes: String,
        feedback: String,
        passed: Boolean
    ): Result<Unit> = runFirestoreWrite("users/$uid") {
        val updates = buildMap<String, Any> {
            put("milestoneDefenseNotes", defenseNotes.take(4000))
            put("milestoneReviewFeedback", feedback.take(4000))
            if (passed) {
                put("milestoneAssessmentPassed", true)
                put("level2Unlocked", true)
            }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("users").document(uid).update(updates).await()
    }

    suspend fun saveCardDraft(
        uid: String,
        card: ChallengeCard,
        progress: CardProgress
    ): Result<Unit> = runFirestoreWrite("users/$uid/cardProgress/${card.id}") {
        val newStatus = if (progress.status == CardStatus.AVAILABLE && (progress.draftNotes.isNotBlank() || progress.checklistDone.isNotEmpty())) {
            CardStatus.IN_PROGRESS
        } else {
            progress.status
        }
        db.collection("users").document(uid).collection("cardProgress").document(card.id)
            .set(
                mapOf(
                    "cardId" to card.id,
                    "deckId" to card.deckId,
                    "cardNumber" to card.number,
                    "checklistDone" to progress.checklistDone,
                    "draftNotes" to progress.draftNotes.take(9000),
                    "competitionBrief" to progress.competitionBrief.take(450),
                    "selectedSeason" to progress.selectedSeason.coerceIn(1, 5),
                    "status" to newStatus.name,
                    "reviewFeedback" to progress.reviewFeedback.take(5500),
                    "missingItems" to progress.missingItems,
                    "submissionLabel" to progress.submissionLabel.take(280),
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
    }

    suspend fun applyAiReviewResult(
        uid: String,
        profile: UserProfile,
        card: ChallengeCard,
        currentProgress: CardProgress,
        result: AiReviewResult,
        submissionLabel: String,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>,
        friendUids: List<String>
    ): Result<Boolean> = try {
        val newStatus = when (result.outcome) {
            ReviewOutcome.APPROVED -> CardStatus.APPROVED
            ReviewOutcome.NEEDS_IMPROVEMENT -> CardStatus.NEEDS_IMPROVEMENT
            ReviewOutcome.UNABLE_TO_ASSESS -> CardStatus.UNABLE_TO_ASSESS
        }
        val wasAlreadyApproved = currentProgress.status == CardStatus.APPROVED
        val cardRef = db.collection("users").document(uid).collection("cardProgress").document(card.id)
        cardRef.set(
            mapOf(
                "cardId" to card.id,
                "deckId" to card.deckId,
                "cardNumber" to card.number,
                "checklistDone" to currentProgress.checklistDone,
                "draftNotes" to currentProgress.draftNotes.take(9000),
                "competitionBrief" to currentProgress.competitionBrief.take(450),
                "selectedSeason" to currentProgress.selectedSeason,
                "status" to newStatus.name,
                "reviewFeedback" to "${result.summary}\n\nNext Step: ${result.nextAction}".take(5500),
                "missingItems" to result.missingElements,
                "submissionLabel" to submissionLabel.take(280),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()

        var unlockedNextCard = false
        if (result.outcome == ReviewOutcome.APPROVED) {
            val today = todayDateKey()
            val newXp = if (wasAlreadyApproved) profile.xp else (profile.xp + card.xpReward)
            val newLevel = levelForXp(newXp)

            // Unlock next card in the deck if cadence allows
            val deckCards = Deck8AndExpeditionsCurriculum.cardsForDeck(card.deckId)
                .filter { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE }
                .sortedBy { it.number }
            val nextCard = deckCards.firstOrNull { it.number > card.number }
            val canUnlockToday = when (profile.dailyUnlockRule) {
                DailyUnlockRule.MULTI_DECK_DAILY -> true
                DailyUnlockRule.ONE_PER_DAY -> profile.lastDailyUnlockDate != today
            }
            if (nextCard != null && canUnlockToday) {
                val nextRef = db.collection("users").document(uid).collection("cardProgress").document(nextCard.id)
                if (!nextRef.get().await().exists()) {
                    nextRef.set(
                        mapOf(
                            "cardId" to nextCard.id,
                            "deckId" to nextCard.deckId,
                            "cardNumber" to nextCard.number,
                            "checklistDone" to emptyList<Int>(),
                            "draftNotes" to "",
                            "competitionBrief" to (nextCard.defaultCompetitionBrief ?: ""),
                            "selectedSeason" to 1,
                            "status" to CardStatus.AVAILABLE.name,
                            "reviewFeedback" to "",
                            "missingItems" to emptyList<String>(),
                            "submissionLabel" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                    unlockedNextCard = true
                }
            }

            val updatedUserFields = buildMap<String, Any> {
                put("xp", newXp)
                put("level", newLevel)
                if (unlockedNextCard) put("lastDailyUnlockDate", today)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).update(updatedUserFields).await()

            val approvedCount = allCardsProgress.values.count { it.status == CardStatus.APPROVED } +
                if (wasAlreadyApproved) 0 else 1
            syncSharedSummary(
                uid = uid,
                displayName = profile.displayName,
                xp = newXp,
                level = newLevel,
                currentStreak = profile.currentStreak,
                bloomedFlowers = profile.bloomedFlowers,
                completedCards = approvedCount,
                completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
                completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
                friendUids = friendUids
            )
        }
        Result.success(unlockedNextCard)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/$uid/cardProgress/${card.id}")
        Result.failure(e)
    }

    suspend fun tryDailyUnlockCatchUp(
        uid: String,
        profile: UserProfile,
        allCardsProgress: Map<String, CardProgress>
    ): Result<Boolean> = try {
        val today = todayDateKey()
        if (profile.dailyUnlockRule == DailyUnlockRule.ONE_PER_DAY && profile.lastDailyUnlockDate == today) {
            Result.success(false)
        } else {
            val deckCards = Deck8AndExpeditionsCurriculum.cardsForDeck(profile.selectedDeckId)
                .filter { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE }
                .sortedBy { it.number }
            val nextToUnlock = deckCards.firstOrNull { c ->
                val p = allCardsProgress[c.id]
                p == null || p.status == CardStatus.LOCKED
            }
            val prevCard = nextToUnlock?.let { target -> deckCards.lastOrNull { it.number < target.number } }
            val prevApproved = prevCard == null || allCardsProgress[prevCard.id]?.status == CardStatus.APPROVED
            if (nextToUnlock != null && prevApproved) {
                db.collection("users").document(uid).collection("cardProgress").document(nextToUnlock.id)
                    .set(
                        mapOf(
                            "cardId" to nextToUnlock.id,
                            "deckId" to nextToUnlock.deckId,
                            "cardNumber" to nextToUnlock.number,
                            "checklistDone" to emptyList<Int>(),
                            "draftNotes" to "",
                            "competitionBrief" to (nextToUnlock.defaultCompetitionBrief ?: ""),
                            "selectedSeason" to 1,
                            "status" to CardStatus.AVAILABLE.name,
                            "reviewFeedback" to "",
                            "missingItems" to emptyList<String>(),
                            "submissionLabel" to "",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                db.collection("users").document(uid).update(
                    mapOf("lastDailyUnlockDate" to today, "updatedAt" to FieldValue.serverTimestamp())
                ).await()
                Result.success(true)
            } else {
                Result.success(false)
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun submitDailyComposition(
        uid: String,
        profile: UserProfile,
        existingLogs: Map<String, CompositionLog>,
        artistName: String,
        studyTitle: String,
        durationSeconds: Int,
        notes: String,
        sourceMode: String,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>,
        friendUids: List<String>
    ): Result<CompositionStatus> = try {
        val today = todayDateKey()
        val hasToday = existingLogs.containsKey(today)
        val missingPastKeys = pastDateKeysBetween(profile.journeyStartDate.ifBlank { today })
            .filter { !existingLogs.containsKey(it) }

        val targetDateKey: String
        val status: CompositionStatus
        if (!hasToday) {
            targetDateKey = today
            status = CompositionStatus.BLOOMED
        } else if (missingPastKeys.isNotEmpty()) {
            targetDateKey = missingPastKeys.first()
            status = CompositionStatus.RESTED_OPENED
        } else {
            // Allow extra creative practice entry keyed cleanly without double counting today's bloom if already done
            targetDateKey = today
            status = CompositionStatus.BLOOMED
        }

        val logRef = db.collection("users").document(uid).collection("compositionLogs").document(targetDateKey)
        logRef.set(
            mapOf(
                "dateKey" to targetDateKey,
                "artistName" to artistName.take(120),
                "studyTitle" to studyTitle.take(160),
                "durationSeconds" to durationSeconds.coerceIn(0, 7200),
                "notes" to notes.take(3800),
                "status" to status.name,
                "sourceMode" to sourceMode,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()

        val updatedLogs = existingLogs + (targetDateKey to CompositionLog(
            dateKey = targetDateKey,
            artistName = artistName,
            studyTitle = studyTitle,
            durationSeconds = durationSeconds,
            notes = notes,
            status = status,
            sourceMode = sourceMode
        ))
        val streak = computeCurrentStreak(updatedLogs)
        val longest = maxOf(profile.longestStreak, streak)
        val bloomCount = updatedLogs.size
        val restingCount = pastDateKeysBetween(profile.journeyStartDate.ifBlank { today })
            .count { !updatedLogs.containsKey(it) }
        val xpBonus = if (hasToday && status == CompositionStatus.BLOOMED) 0 else 25
        val newXp = profile.xp + xpBonus
        val newLevel = levelForXp(newXp)

        db.collection("users").document(uid).update(
            mapOf(
                "xp" to newXp,
                "level" to newLevel,
                "currentStreak" to streak,
                "longestStreak" to longest,
                "bloomedFlowers" to bloomCount,
                "restingBuds" to restingCount,
                "lastCompositionDate" to today,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()

        syncSharedSummary(
            uid = uid,
            displayName = profile.displayName,
            xp = newXp,
            level = newLevel,
            currentStreak = streak,
            bloomedFlowers = bloomCount,
            completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
            completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
            completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
            friendUids = friendUids
        )
        Result.success(status)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "users/$uid/compositionLogs")
        Result.failure(e)
    }

    suspend fun saveStudioProgress(
        uid: String,
        profile: UserProfile,
        studioId: Int,
        deliverablesDone: List<Int>,
        notes: String,
        markCompleted: Boolean,
        xpReward: Int,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>,
        friendUids: List<String>
    ): Result<Unit> = runFirestoreWrite("users/$uid/studioProgress/$studioId") {
        val current = studiosProgress[studioId]
        val wasCompleted = current?.status == "COMPLETED"
        val status = when {
            markCompleted || wasCompleted -> "COMPLETED"
            deliverablesDone.isNotEmpty() || notes.isNotBlank() -> "IN_PROGRESS"
            else -> "AVAILABLE"
        }
        db.collection("users").document(uid).collection("studioProgress")
            .document(studioId.toString())
            .set(
                mapOf(
                    "studioId" to studioId,
                    "deliverablesDone" to deliverablesDone,
                    "notes" to notes.take(9000),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()

        if (markCompleted && !wasCompleted) {
            val newXp = profile.xp + xpReward
            val newLevel = levelForXp(newXp)
            db.collection("users").document(uid).update(
                mapOf("xp" to newXp, "level" to newLevel, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            syncSharedSummary(
                uid = uid,
                displayName = profile.displayName,
                xp = newXp,
                level = newLevel,
                currentStreak = profile.currentStreak,
                bloomedFlowers = profile.bloomedFlowers,
                completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
                completedStudios = studiosProgress.values.count { it.status == "COMPLETED" } + 1,
                completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
                friendUids = friendUids
            )
        }
    }

    suspend fun saveExpeditionProgress(
        uid: String,
        profile: UserProfile,
        expeditionId: Int,
        selectedBriefIndex: Int,
        notes: String,
        markCompleted: Boolean,
        xpReward: Int,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>,
        friendUids: List<String>
    ): Result<Unit> = runFirestoreWrite("users/$uid/expeditionProgress/$expeditionId") {
        val current = expeditionsProgress[expeditionId]
        val wasCompleted = current?.status == "COMPLETED"
        val status = when {
            markCompleted || wasCompleted -> "COMPLETED"
            notes.isNotBlank() -> "IN_PROGRESS"
            else -> "AVAILABLE"
        }
        db.collection("users").document(uid).collection("expeditionProgress")
            .document(expeditionId.toString())
            .set(
                mapOf(
                    "expeditionId" to expeditionId,
                    "selectedBriefIndex" to selectedBriefIndex.coerceIn(0, 5),
                    "notes" to notes.take(9000),
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()

        if (markCompleted && !wasCompleted) {
            val newXp = profile.xp + xpReward
            val newLevel = levelForXp(newXp)
            db.collection("users").document(uid).update(
                mapOf("xp" to newXp, "level" to newLevel, "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            syncSharedSummary(
                uid = uid,
                displayName = profile.displayName,
                xp = newXp,
                level = newLevel,
                currentStreak = profile.currentStreak,
                bloomedFlowers = profile.bloomedFlowers,
                completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
                completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
                completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" } + 1,
                friendUids = friendUids
            )
        }
    }

    suspend fun saveBook(uid: String, book: BookEntry): Result<Unit> = runFirestoreWrite("users/$uid/books/${book.bookId}") {
        val id = book.bookId.ifBlank { UUID.randomUUID().toString() }
        db.collection("users").document(uid).collection("books").document(id).set(
            mapOf(
                "bookId" to id,
                "title" to book.title.take(190),
                "author" to book.author.take(140),
                "progressPercent" to book.progressPercent.coerceIn(0, 100),
                "completed" to (book.completed || book.progressPercent >= 100),
                "notes" to book.notes.take(7500),
                "linkedTargetId" to book.linkedTargetId.take(90),
                "linkedTargetLabel" to book.linkedTargetLabel.take(180),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
    }

    suspend fun toggleSavedInfluence(
        uid: String,
        influenceId: String,
        name: String,
        currentlySaved: Boolean,
        notes: String = ""
    ): Result<Unit> = runFirestoreWrite("users/$uid/savedInfluences/$influenceId") {
        val ref = db.collection("users").document(uid).collection("savedInfluences").document(influenceId)
        if (currentlySaved && notes.isBlank()) {
            ref.delete().await()
        } else {
            ref.set(
                mapOf(
                    "influenceId" to influenceId,
                    "name" to name.take(110),
                    "notes" to notes.take(3500),
                    "savedAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            ).await()
        }
    }

    suspend fun updateSettings(
        uid: String,
        dailyUnlockRule: DailyUnlockRule? = null,
        requireFriendGate: Boolean? = null,
        friendGateMode: FriendGateMode? = null,
        notificationEnabled: Boolean? = null,
        notificationHour: Int? = null,
        notificationMinute: Int? = null,
        eveningReminderEnabled: Boolean? = null,
        customLevelNames: Map<Int, String>? = null
    ): Result<Unit> = runFirestoreWrite("users/$uid") {
        val updates = buildMap<String, Any> {
            dailyUnlockRule?.let { put("dailyUnlockRule", it.name) }
            requireFriendGate?.let { put("requireFriendProgressionGate", it) }
            friendGateMode?.let { put("friendGateMode", it.name) }
            notificationEnabled?.let { put("notificationEnabled", it) }
            notificationHour?.let { put("notificationHour", it.coerceIn(0, 23)) }
            notificationMinute?.let { put("notificationMinute", it.coerceIn(0, 59)) }
            eveningReminderEnabled?.let { put("eveningReminderEnabled", it) }
            customLevelNames?.let { map ->
                val json = JSONObject()
                map.forEach { (k, v) -> json.put(k.toString(), v.take(40)) }
                put("customLevelNames", json.toString())
            }
            put("updatedAt", FieldValue.serverTimestamp())
        }
        db.collection("users").document(uid).update(updates).await()
    }

    // Friends & Accountability Partnership

    suspend fun sendFriendRequestByInviteCode(
        currentUser: UserProfile,
        rawInviteCode: String
    ): Result<String> = try {
        val code = rawInviteCode.trim().uppercase()
        if (code.length !in 6..12) {
            return Result.failure(IllegalArgumentException("Enter a valid 8-character CASAREVA invite code."))
        }
        val lookup = db.collection("inviteDirectory").document(code).get().await()
        if (!lookup.exists()) {
            return Result.failure(IllegalArgumentException("No CASAREVA invite matched code '$code'. Ask your friend to verify their code."))
        }
        val targetUid = lookup.getString("ownerUid").orEmpty()
        val targetName = lookup.getString("displayName").orEmpty().ifBlank { "Fellow Architect" }
        if (targetUid.isBlank() || targetUid == currentUser.uid) {
            return Result.failure(IllegalArgumentException("That is your own CASAREVA invite code."))
        }
        val pairId = listOf(currentUser.uid, targetUid).sorted().joinToString("_")
        db.collection("friendRequests").document(pairId).set(
            mapOf(
                "requestId" to pairId,
                "fromUid" to currentUser.uid,
                "fromName" to currentUser.displayName,
                "toUid" to targetUid,
                "toName" to targetName,
                "memberUids" to listOf(currentUser.uid, targetUid),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        Result.success(targetName)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, "friendRequests")
        Result.failure(e)
    }

    suspend fun respondToFriendRequest(
        currentUser: UserProfile,
        request: FriendRequest,
        accept: Boolean,
        existingFriends: List<FriendLink>,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>
    ): Result<Unit> = runFirestoreWrite("friendRequests/${request.requestId}") {
        val newStatus = if (accept) "ACCEPTED" else "DECLINED"
        db.collection("friendRequests").document(request.requestId)
            .update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        if (accept) {
            val otherUid = if (request.fromUid == currentUser.uid) request.toUid else request.fromUid
            val otherName = if (request.fromUid == currentUser.uid) request.toName else request.fromName
            db.collection("users").document(currentUser.uid).collection("friends").document(otherUid)
                .set(
                    mapOf(
                        "friendUid" to otherUid,
                        "displayName" to otherName.ifBlank { "Architect" },
                        "isAccountabilityPartner" to false,
                        "connectedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                ).await()
            val updatedFriendUids = (existingFriends.map { it.friendUid } + otherUid).distinct()
            syncSharedSummary(
                uid = currentUser.uid,
                displayName = currentUser.displayName,
                xp = currentUser.xp,
                level = currentUser.level,
                currentStreak = currentUser.currentStreak,
                bloomedFlowers = currentUser.bloomedFlowers,
                completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
                completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
                completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
                friendUids = updatedFriendUids
            )
        }
    }

    suspend fun syncAcceptedOutgoingRequests(
        currentUser: UserProfile,
        requests: List<FriendRequest>,
        existingFriends: List<FriendLink>,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>
    ) {
        val existingIds = existingFriends.map { it.friendUid }.toSet()
        val newlyAccepted = requests.filter {
            it.status == "ACCEPTED" && it.fromUid == currentUser.uid && it.toUid !in existingIds
        }
        val removed = requests.filter {
            it.status == "REMOVED" && ((it.fromUid == currentUser.uid && it.toUid in existingIds) || (it.toUid == currentUser.uid && it.fromUid in existingIds))
        }
        if (newlyAccepted.isEmpty() && removed.isEmpty()) return
        try {
            val nextFriendIds = existingIds.toMutableSet()
            newlyAccepted.forEach { req ->
                db.collection("users").document(currentUser.uid).collection("friends").document(req.toUid)
                    .set(
                        mapOf(
                            "friendUid" to req.toUid,
                            "displayName" to req.toName.ifBlank { "Architect" },
                            "isAccountabilityPartner" to false,
                            "connectedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    ).await()
                nextFriendIds.add(req.toUid)
            }
            removed.forEach { req ->
                val other = if (req.fromUid == currentUser.uid) req.toUid else req.fromUid
                db.collection("users").document(currentUser.uid).collection("friends").document(other)
                    .delete().await()
                nextFriendIds.remove(other)
            }
            syncSharedSummary(
                uid = currentUser.uid,
                displayName = currentUser.displayName,
                xp = currentUser.xp,
                level = currentUser.level,
                currentStreak = currentUser.currentStreak,
                bloomedFlowers = currentUser.bloomedFlowers,
                completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
                completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
                completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
                friendUids = nextFriendIds.toList()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Background friend sync skipped: ${e.message}")
        }
    }

    suspend fun removeFriend(
        currentUser: UserProfile,
        friendUid: String,
        existingFriends: List<FriendLink>,
        allCardsProgress: Map<String, CardProgress>,
        studiosProgress: Map<Int, StudioProgress>,
        expeditionsProgress: Map<Int, ExpeditionProgress>
    ): Result<Unit> = runFirestoreWrite("users/${currentUser.uid}/friends/$friendUid") {
        db.collection("users").document(currentUser.uid).collection("friends").document(friendUid).delete().await()
        if (currentUser.activePartnerUid == friendUid) {
            db.collection("users").document(currentUser.uid).update(
                mapOf("activePartnerUid" to "", "updatedAt" to FieldValue.serverTimestamp())
            ).await()
        }
        val pairId = listOf(currentUser.uid, friendUid).sorted().joinToString("_")
        runCatching {
            db.collection("friendRequests").document(pairId).delete().await()
        }
        val updated = existingFriends.map { it.friendUid }.filter { it != friendUid }
        syncSharedSummary(
            uid = currentUser.uid,
            displayName = currentUser.displayName,
            xp = currentUser.xp,
            level = currentUser.level,
            currentStreak = currentUser.currentStreak,
            bloomedFlowers = currentUser.bloomedFlowers,
            completedCards = allCardsProgress.values.count { it.status == CardStatus.APPROVED },
            completedStudios = studiosProgress.values.count { it.status == "COMPLETED" },
            completedExpeditions = expeditionsProgress.values.count { it.status == "COMPLETED" },
            friendUids = updated
        )
    }

    suspend fun setAccountabilityPartner(
        uid: String,
        partnerUid: String,
        existingFriends: List<FriendLink>
    ): Result<Unit> = runFirestoreWrite("users/$uid") {
        existingFriends.forEach { f ->
            db.collection("users").document(uid).collection("friends").document(f.friendUid)
                .update("isAccountabilityPartner", f.friendUid == partnerUid).await()
        }
        db.collection("users").document(uid).update(
            mapOf("activePartnerUid" to partnerUid, "updatedAt" to FieldValue.serverTimestamp())
        ).await()
    }

    suspend fun sendPartnerNudge(
        currentUser: UserProfile,
        partnerUid: String,
        message: String
    ): Result<Unit> = runFirestoreWrite("partnerNudges") {
        val nudgeId = UUID.randomUUID().toString()
        db.collection("partnerNudges").document(nudgeId).set(
            mapOf(
                "nudgeId" to nudgeId,
                "fromUid" to currentUser.uid,
                "fromName" to currentUser.displayName,
                "toUid" to partnerUid,
                "memberUids" to listOf(currentUser.uid, partnerUid),
                "message" to message.trim().take(235),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }

    private suspend fun syncSharedSummary(
        uid: String,
        displayName: String,
        xp: Int,
        level: Int,
        currentStreak: Int,
        bloomedFlowers: Int,
        completedCards: Int,
        completedStudios: Int,
        completedExpeditions: Int,
        friendUids: List<String>
    ) {
        db.collection("sharedSummaries").document(uid).set(
            mapOf(
                "uid" to uid,
                "displayName" to displayName.take(80),
                "xp" to xp.coerceAtLeast(0),
                "level" to level.coerceIn(1, 5),
                "currentStreak" to currentStreak.coerceAtLeast(0),
                "bloomedFlowers" to bloomedFlowers.coerceAtLeast(0),
                "completedCards" to completedCards.coerceAtLeast(0),
                "completedStudios" to completedStudios.coerceAtLeast(0),
                "completedExpeditions" to completedExpeditions.coerceAtLeast(0),
                "friendUids" to friendUids.distinct(),
                "updatedAt" to FieldValue.serverTimestamp()
            ),
            SetOptions.merge()
        ).await()
    }

    private fun starterCardForDeck(deckId: Int): ChallengeCard {
        val cards = Deck8AndExpeditionsCurriculum.cardsForDeck(deckId)
        return cards.firstOrNull { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE } ?: cards.first()
    }

    fun levelForXp(xp: Int): Int {
        val levels = CurriculumOverview.defaultLevels
        var achieved = 1
        levels.forEach { cfg ->
            if (xp >= cfg.xpThreshold) achieved = cfg.level
        }
        return achieved.coerceIn(1, 5)
    }

    private fun computeCurrentStreak(logs: Map<String, CompositionLog>): Int {
        if (logs.isEmpty()) return 0
        val cal = Calendar.getInstance()
        val today = isoDateFormat.format(cal.time)
        // If today isn't done yet, start checking from yesterday so active streaks aren't unfairly zeroed mid-day
        if (!logs.containsKey(today)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var count = 0
        while (logs.containsKey(isoDateFormat.format(cal.time))) {
            count++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }

    private fun parseProfile(doc: DocumentSnapshot): UserProfile {
        val ruleStr = doc.getString("dailyUnlockRule") ?: DailyUnlockRule.ONE_PER_DAY.name
        val gateStr = doc.getString("friendGateMode") ?: FriendGateMode.NONE.name
        val customMap = buildMap<Int, String> {
            val raw = doc.getString("customLevelNames") ?: "{}"
            runCatching {
                val obj = JSONObject(raw)
                obj.keys().forEach { k ->
                    k.toIntOrNull()?.let { lvl -> put(lvl, obj.optString(k)) }
                }
            }
        }
        return UserProfile(
            uid = doc.getString("uid") ?: doc.id,
            displayName = doc.getString("displayName") ?: "Architect",
            photoUrl = doc.getString("photoUrl") ?: "",
            inviteCode = doc.getString("inviteCode") ?: "",
            xp = doc.getLong("xp")?.toInt() ?: 0,
            level = (doc.getLong("level")?.toInt() ?: 1).coerceIn(1, 5),
            currentStreak = doc.getLong("currentStreak")?.toInt() ?: 0,
            longestStreak = doc.getLong("longestStreak")?.toInt() ?: 0,
            bloomedFlowers = doc.getLong("bloomedFlowers")?.toInt() ?: 0,
            restingBuds = doc.getLong("restingBuds")?.toInt() ?: 0,
            unlockedExpeditionCount = doc.getLong("unlockedExpeditionCount")?.toInt() ?: 0,
            activePartnerUid = doc.getString("activePartnerUid") ?: "",
            requireFriendProgressionGate = doc.getBoolean("requireFriendProgressionGate") ?: false,
            friendGateMode = runCatching { FriendGateMode.valueOf(gateStr) }.getOrDefault(FriendGateMode.NONE),
            dailyUnlockRule = runCatching { DailyUnlockRule.valueOf(ruleStr) }.getOrDefault(DailyUnlockRule.ONE_PER_DAY),
            lastDailyUnlockDate = doc.getString("lastDailyUnlockDate") ?: "",
            lastCompositionDate = doc.getString("lastCompositionDate") ?: "",
            hasCompletedOnboarding = doc.getBoolean("hasCompletedOnboarding") ?: false,
            selectedDeckId = (doc.getLong("selectedDeckId")?.toInt() ?: 1).coerceIn(1, 7),
            notificationEnabled = doc.getBoolean("notificationEnabled") ?: false,
            notificationHour = (doc.getLong("notificationHour")?.toInt() ?: 9).coerceIn(0, 23),
            notificationMinute = (doc.getLong("notificationMinute")?.toInt() ?: 0).coerceIn(0, 59),
            eveningReminderEnabled = doc.getBoolean("eveningReminderEnabled") ?: false,
            customLevelNames = customMap,
            journeyStartDate = doc.getString("journeyStartDate") ?: todayDateKey(),
            milestoneAssessmentPassed = doc.getBoolean("milestoneAssessmentPassed") ?: false,
            level2Unlocked = doc.getBoolean("level2Unlocked") ?: false,
            milestoneDefenseNotes = doc.getString("milestoneDefenseNotes") ?: "",
            milestoneReviewFeedback = doc.getString("milestoneReviewFeedback") ?: ""
        )
    }

    private fun parseSharedSummary(doc: DocumentSnapshot): SharedSummary {
        return SharedSummary(
            uid = doc.getString("uid") ?: doc.id,
            displayName = doc.getString("displayName") ?: "Architect",
            xp = doc.getLong("xp")?.toInt() ?: 0,
            level = (doc.getLong("level")?.toInt() ?: 1).coerceIn(1, 5),
            currentStreak = doc.getLong("currentStreak")?.toInt() ?: 0,
            bloomedFlowers = doc.getLong("bloomedFlowers")?.toInt() ?: 0,
            completedCards = doc.getLong("completedCards")?.toInt() ?: 0,
            completedStudios = doc.getLong("completedStudios")?.toInt() ?: 0,
            completedExpeditions = doc.getLong("completedExpeditions")?.toInt() ?: 0,
            friendUids = (doc.get("friendUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        )
    }

    private suspend inline fun runFirestoreWrite(
        path: String,
        crossinline block: suspend () -> Unit
    ): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        FirestoreErrorHandler.handleFirestoreError(e, OperationType.WRITE, path)
        Result.failure(e)
    }

    companion object {
        private const val TAG = "AtelierRepository"
    }
}
