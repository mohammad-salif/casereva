package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiReviewerRepository
import com.example.data.AtelierRepository
import com.example.data.CurriculumOverview
import com.example.data.Deck8AndExpeditionsCurriculum
import com.example.model.AchievementBadge
import com.example.model.ActiveArtistWeek
import com.example.model.AiReviewResult
import com.example.model.BookEntry
import com.example.model.CardProgress
import com.example.model.CardStatus
import com.example.model.ChallengeCard
import com.example.model.CompositionLog
import com.example.model.CompositionStudy
import com.example.model.DailyUnlockRule
import com.example.model.ExpeditionProgress
import com.example.model.FriendGateMode
import com.example.model.FriendLink
import com.example.model.FriendRequest
import com.example.model.PartnerNudge
import com.example.model.ReviewOutcome
import com.example.model.SavedInfluence
import com.example.model.SharedSummary
import com.example.model.Stage1Readiness
import com.example.model.StudioProgress
import com.example.model.UserProfile
import com.example.notifications.CompositionReminderScheduler
import com.example.util.QrCodeUtils
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AtelierUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val cardProgress: Map<String, CardProgress> = emptyMap(),
    val compositionLogs: Map<String, CompositionLog> = emptyMap(),
    val studioProgress: Map<Int, StudioProgress> = emptyMap(),
    val expeditionProgress: Map<Int, ExpeditionProgress> = emptyMap(),
    val books: List<BookEntry> = emptyList(),
    val savedInfluences: Map<String, SavedInfluence> = emptyMap(),
    val friends: List<FriendLink> = emptyList(),
    val friendRequests: List<FriendRequest> = emptyList(),
    val friendSummaries: List<SharedSummary> = emptyList(),
    val partnerNudges: List<PartnerNudge> = emptyList(),
    val todayDateKey: String = "",
    val journeyDayNumber: Int = 1,
    val restingBudCount: Int = 0,
    val isReviewingSubmission: Boolean = false,
    val isAssessingMilestone: Boolean = false,
    val aiReviewPendingUnavailable: Boolean = false,
    val latestAiReview: AiReviewResult? = null,
    val statusBannerMessage: String? = null,
    val errorMessage: String? = null,
    val justBloomedCelebration: Boolean = false
) {
    val activeLevelName: String
        get() = profile.customLevelNames[profile.level]
            ?.takeIf { it.isNotBlank() }
            ?: CurriculumOverview.defaultLevels.first { it.level == profile.level }.defaultName

    val todayCompositionDone: Boolean
        get() = compositionLogs.containsKey(todayDateKey)

    val activeArtistWeek: ActiveArtistWeek
        get() = CurriculumOverview.activeArtistWeek(journeyDayNumber)

    val todayStudy: CompositionStudy
        get() {
            val active = activeArtistWeek
            return CompositionStudy(
                id = active.artwork.id,
                practitioner = active.artist.name,
                role = active.artist.era,
                title = active.artwork.title,
                observationCue = active.artwork.compositionFocus,
                studyPrompt = active.artwork.studyPrompt,
                drawableKey = active.artwork.archetypeKey
            )
        }

    val stage1Readiness: Stage1Readiness
        get() {
            val approved = cardProgress.values.filter { it.status == CardStatus.APPROVED }
            val territoriesCovered = approved.map { it.deckId }.distinct().size
            val studiosDone = studioProgress.values.count { it.status == "COMPLETED" }
            val flowers = maxOf(profile.bloomedFlowers, compositionLogs.size)
            return Stage1Readiness(
                approvedCards = approved.size,
                territoriesCovered = territoriesCovered,
                studiosCompleted = studiosDone,
                bloomedFlowers = flowers,
                milestoneAssessmentPassed = profile.milestoneAssessmentPassed,
                level2Unlocked = profile.level2Unlocked
            )
        }

    val unlockedExpeditionIds: Set<Int>
        get() = Deck8AndExpeditionsCurriculum.designExpeditions
            .filter { journeyDayNumber >= it.dayMilestone || expeditionProgress[it.id]?.status in setOf("AVAILABLE", "IN_PROGRESS", "COMPLETED") }
            .map { it.id }
            .toSet()

    val achievements: List<AchievementBadge>
        get() {
            val approvedCount = cardProgress.values.count { it.status == CardStatus.APPROVED }
            val studioDone = studioProgress.values.count { it.status == "COMPLETED" }
            val expDone = expeditionProgress.values.count { it.status == "COMPLETED" }
            val booksDone = books.count { it.completed }
            return listOf(
                AchievementBadge("first_bloom", "First Flower Opened", "Submitted your first 15-minute daily Composition.", compositionLogs.isNotEmpty()),
                AchievementBadge("bouquet_7", "Seven-Day Bouquet", "Grown 7 opened flowers in your botanical bouquet.", compositionLogs.size >= 7),
                AchievementBadge("first_approval", "Studio Mentor Approved", "Passed your first AI architectural critique.", approvedCount >= 1),
                AchievementBadge("deck_scholar", "7 Core Challenges", "Completed and verified 7 Territory challenges.", approvedCount >= 7),
                AchievementBadge("master_builder", "Master Studio Graduate", "Completed an integrated Master Studio.", studioDone >= 1),
                AchievementBadge("expeditioner", "Expedition Laureate", "Completed a Day-7 Design Expedition milestone.", expDone >= 1),
                AchievementBadge("bibliophile", "Connected Reader", "Linked a completed architectural book to practice.", booksDone >= 1 && books.any { it.completed && it.linkedTargetId.isNotBlank() }),
                AchievementBadge("level2_ready", "WAF Studio Unlocked", "Completed Stage 1 Milestone Assessment for CASAREVA Level 2.", profile.level2Unlocked)
            )
        }
}

class AtelierViewModel(
    application: Application,
    private val firebaseUser: FirebaseUser
) : AndroidViewModel(application) {

    private val repo = AtelierRepository(application.applicationContext)
    private val aiReviewer = AiReviewerRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(
        AtelierUiState(todayDateKey = repo.todayDateKey())
    )
    val uiState: StateFlow<AtelierUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val initResult = repo.ensureUserInitialized(firebaseUser)
            if (initResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = initResult.exceptionOrNull()?.localizedMessage ?: "Failed to initialize CASAREVA profile."
                    )
                }
            }
        }

        viewModelScope.launch {
            combine(
                repo.observeProfile(firebaseUser.uid),
                repo.observeCardProgress(firebaseUser.uid),
                repo.observeCompositionLogs(firebaseUser.uid),
                repo.observeStudioProgress(firebaseUser.uid),
                repo.observeExpeditionProgress(firebaseUser.uid)
            ) { profile, cards, logs, studios, expeditions ->
                PrimarySnapshot(profile, cards, logs, studios, expeditions)
            }.collect { snap ->
                val profile = snap.profile ?: return@collect
                val today = repo.todayDateKey()
                val startKey = profile.journeyStartDate.ifBlank { today }
                val dayNum = repo.daysSince(startKey) + 1
                val resting = repo.pastDateKeysBetween(startKey).count { !snap.logs.containsKey(it) }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        profile = profile,
                        cardProgress = snap.cards,
                        compositionLogs = snap.logs,
                        studioProgress = snap.studios,
                        expeditionProgress = snap.expeditions,
                        todayDateKey = today,
                        journeyDayNumber = dayNum,
                        restingBudCount = resting
                    )
                }
                repo.tryDailyUnlockCatchUp(firebaseUser.uid, profile, snap.cards)
            }
        }

        viewModelScope.launch {
            combine(
                repo.observeBooks(firebaseUser.uid),
                repo.observeSavedInfluences(firebaseUser.uid),
                repo.observeFriends(firebaseUser.uid),
                repo.observeFriendRequests(firebaseUser.uid),
                repo.observeFriendSummaries(firebaseUser.uid),
                repo.observePartnerNudges(firebaseUser.uid)
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                SecondarySnapshot(
                    books = values[0] as List<BookEntry>,
                    savedInfluences = values[1] as Map<String, SavedInfluence>,
                    friends = values[2] as List<FriendLink>,
                    requests = values[3] as List<FriendRequest>,
                    summaries = values[4] as List<SharedSummary>,
                    nudges = values[5] as List<PartnerNudge>
                )
            }.collect { snap ->
                _uiState.update {
                    it.copy(
                        books = snap.books,
                        savedInfluences = snap.savedInfluences,
                        friends = snap.friends,
                        friendRequests = snap.requests,
                        friendSummaries = snap.summaries,
                        partnerNudges = snap.nudges
                    )
                }
                val state = _uiState.value
                if (state.profile.uid.isNotBlank()) {
                    repo.syncAcceptedOutgoingRequests(
                        currentUser = state.profile,
                        requests = snap.requests,
                        existingFriends = snap.friends,
                        allCardsProgress = state.cardProgress,
                        studiosProgress = state.studioProgress,
                        expeditionsProgress = state.expeditionProgress
                    )
                }
            }
        }
    }

    fun dismissMessages() {
        _uiState.update {
            it.copy(
                statusBannerMessage = null,
                errorMessage = null,
                justBloomedCelebration = false,
                aiReviewPendingUnavailable = false
            )
        }
    }

    fun clearLatestReview() {
        _uiState.update { it.copy(latestAiReview = null, aiReviewPendingUnavailable = false) }
    }

    fun completeOnboarding(selectedDeckId: Int) {
        viewModelScope.launch {
            val res = repo.completeOnboarding(firebaseUser.uid, selectedDeckId)
            if (res.isFailure) {
                _uiState.update { it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage) }
            }
        }
    }

    fun selectDeck(deckId: Int) {
        viewModelScope.launch {
            repo.selectActiveDeck(firebaseUser.uid, deckId, _uiState.value.profile.dailyUnlockRule)
        }
    }

    fun saveCardDraft(card: ChallengeCard, progress: CardProgress) {
        viewModelScope.launch {
            val res = repo.saveCardDraft(firebaseUser.uid, card, progress)
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Draft saved safely.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Failed to save draft.")
            }
        }
    }

    fun submitCardForAiReview(
        card: ChallengeCard,
        progress: CardProgress,
        attachmentUri: Uri?,
        attachmentLabel: String
    ) {
        val state = _uiState.value
        val activePartner = state.friendSummaries.firstOrNull { it.uid == state.profile.activePartnerUid }
        if (state.profile.requireFriendProgressionGate &&
            state.profile.friendGateMode == FriendGateMode.STREAK_SYNC &&
            activePartner != null &&
            activePartner.currentStreak == 0 &&
            state.profile.currentStreak == 0
        ) {
            _uiState.update {
                it.copy(errorMessage = "Accountability rule active: complete a 15-min Composition or sync with ${activePartner.displayName} before advancing.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isReviewingSubmission = true,
                    errorMessage = null,
                    latestAiReview = null,
                    aiReviewPendingUnavailable = false
                )
            }
            repo.saveCardDraft(firebaseUser.uid, card, progress)

            val seasonTitle = card.seasonVariations.firstOrNull { it.seasonNumber == progress.selectedSeason }?.title
            val reviewRes = aiReviewer.reviewChallengeSubmission(
                card = card,
                checkedIndices = progress.checklistDone.toSet(),
                notes = progress.draftNotes,
                competitionBrief = progress.competitionBrief,
                selectedSeasonTitle = seasonTitle,
                attachmentUri = attachmentUri
            )
            if (reviewRes.isFailure) {
                _uiState.update {
                    it.copy(
                        isReviewingSubmission = false,
                        aiReviewPendingUnavailable = true,
                        errorMessage = reviewRes.exceptionOrNull()?.localizedMessage
                            ?: "AI Review Pending / Unavailable — draft saved safely."
                    )
                }
                return@launch
            }

            val review = reviewRes.getOrThrow()
            val applyRes = repo.applyAiReviewResult(
                uid = firebaseUser.uid,
                profile = state.profile,
                card = card,
                currentProgress = progress,
                result = review,
                submissionLabel = attachmentLabel,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress,
                friendUids = state.friends.map { it.friendUid }
            )
            _uiState.update {
                val unlockedNext = applyRes.getOrDefault(false)
                val banner = when (review.outcome) {
                    ReviewOutcome.APPROVED ->
                        if (unlockedNext) "Approved! +${card.xpReward} XP awarded & next challenge unlocked."
                        else "Approved! +${card.xpReward} XP awarded."
                    ReviewOutcome.NEEDS_IMPROVEMENT ->
                        "Studio feedback ready — refine highlighted items and resubmit."
                    ReviewOutcome.UNABLE_TO_ASSESS ->
                        "Unable to assess attachment cleanly — review guidance below."
                }
                it.copy(
                    isReviewingSubmission = false,
                    aiReviewPendingUnavailable = false,
                    latestAiReview = review,
                    statusBannerMessage = banner
                )
            }
        }
    }

    fun submitLevel2MilestoneAssessment(defenseNotes: String) {
        val state = _uiState.value
        val readiness = state.stage1Readiness
        viewModelScope.launch {
            _uiState.update { it.copy(isAssessingMilestone = true, errorMessage = null) }
            val reviewRes = aiReviewer.reviewMilestoneDefense(
                approvedCards = readiness.approvedCards,
                territoriesCovered = readiness.territoriesCovered,
                studiosCompleted = readiness.studiosCompleted,
                bloomedFlowers = readiness.bloomedFlowers,
                defenseNotes = defenseNotes
            )
            if (reviewRes.isFailure) {
                repo.saveMilestoneAssessmentResult(
                    uid = firebaseUser.uid,
                    defenseNotes = defenseNotes,
                    feedback = reviewRes.exceptionOrNull()?.localizedMessage ?: "AI Assessment Pending / Unavailable.",
                    passed = false
                )
                _uiState.update {
                    it.copy(
                        isAssessingMilestone = false,
                        errorMessage = reviewRes.exceptionOrNull()?.localizedMessage
                            ?: "AI Assessment Pending / Unavailable — defense notes saved."
                    )
                }
                return@launch
            }

            val review = reviewRes.getOrThrow()
            val passed = review.outcome == ReviewOutcome.APPROVED && readiness.criteriaMet
            val feedbackText = "${review.summary}\n\nNext Step: ${review.nextAction}"
            repo.saveMilestoneAssessmentResult(
                uid = firebaseUser.uid,
                defenseNotes = defenseNotes,
                feedback = feedbackText,
                passed = passed
            )
            _uiState.update {
                it.copy(
                    isAssessingMilestone = false,
                    statusBannerMessage = if (passed) {
                        "CASAREVA Level 2 — The WAF Studio unlocked!"
                    } else {
                        "Milestone jury feedback saved — complete remaining criteria and refine your synthesis."
                    }
                )
            }
        }
    }

    fun submitComposition(
        study: CompositionStudy,
        durationSeconds: Int,
        notes: String,
        sourceMode: String
    ) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.submitDailyComposition(
                uid = firebaseUser.uid,
                profile = state.profile,
                existingLogs = state.compositionLogs,
                artistName = study.practitioner,
                studyTitle = study.title,
                durationSeconds = durationSeconds,
                notes = notes,
                sourceMode = sourceMode,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress,
                friendUids = state.friends.map { it.friendUid }
            )
            _uiState.update {
                if (res.isSuccess) {
                    val outcome = res.getOrThrow()
                    val msg = if (outcome == com.example.model.CompositionStatus.RESTED_OPENED) {
                        "A resting bud gently opened into bloom (+25 XP)."
                    } else {
                        "Today's Composition opened a flower in your bouquet (+25 XP)."
                    }
                    it.copy(justBloomedCelebration = true, statusBannerMessage = msg)
                } else {
                    it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage ?: "Unable to submit Composition.")
                }
            }
        }
    }

    fun saveStudio(studioId: Int, deliverablesDone: List<Int>, notes: String, markCompleted: Boolean, xpReward: Int) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.saveStudioProgress(
                uid = firebaseUser.uid,
                profile = state.profile,
                studioId = studioId,
                deliverablesDone = deliverablesDone,
                notes = notes,
                markCompleted = markCompleted,
                xpReward = xpReward,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress,
                friendUids = state.friends.map { it.friendUid }
            )
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(statusBannerMessage = if (markCompleted) "Master Studio completed! +$xpReward XP" else "Studio dossier saved.")
                } else {
                    it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
                }
            }
        }
    }

    fun saveExpedition(expeditionId: Int, briefIndex: Int, notes: String, markCompleted: Boolean, xpReward: Int) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.saveExpeditionProgress(
                uid = firebaseUser.uid,
                profile = state.profile,
                expeditionId = expeditionId,
                selectedBriefIndex = briefIndex,
                notes = notes,
                markCompleted = markCompleted,
                xpReward = xpReward,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress,
                friendUids = state.friends.map { it.friendUid }
            )
            _uiState.update {
                if (res.isSuccess) {
                    it.copy(statusBannerMessage = if (markCompleted) "Design Expedition completed! +$xpReward XP" else "Expedition log saved.")
                } else {
                    it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
                }
            }
        }
    }

    fun saveBook(book: BookEntry) {
        viewModelScope.launch {
            val res = repo.saveBook(firebaseUser.uid, book)
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Book entry updated.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun toggleSavedInfluence(id: String, name: String, currentlySaved: Boolean, notes: String = "") {
        viewModelScope.launch {
            repo.toggleSavedInfluence(firebaseUser.uid, id, name, currentlySaved, notes)
        }
    }

    fun addFriendByCodeOrQrImage(rawCode: String?, imageUri: Uri?) {
        viewModelScope.launch {
            val parsedCode = when {
                imageUri != null -> QrCodeUtils.decodeInviteFromImageUri(getApplication(), imageUri)
                    ?: run {
                        _uiState.update { it.copy(errorMessage = "Could not detect a valid CASAREVA QR code in that image.") }
                        return@launch
                    }
                !rawCode.isNullOrBlank() -> QrCodeUtils.parseInvitePayload(rawCode) ?: rawCode.trim().uppercase()
                else -> {
                    _uiState.update { it.copy(errorMessage = "Enter a friend's invite code or select their QR code image.") }
                    return@launch
                }
            }
            val res = repo.sendFriendRequestByInviteCode(_uiState.value.profile, parsedCode)
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Private request sent to ${res.getOrThrow()}. Awaiting confirmation.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun respondToFriendRequest(request: FriendRequest, accept: Boolean) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.respondToFriendRequest(
                currentUser = state.profile,
                request = request,
                accept = accept,
                existingFriends = state.friends,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress
            )
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = if (accept) "Connected with ${request.fromName}." else "Request declined.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun removeFriend(friendUid: String) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.removeFriend(
                currentUser = state.profile,
                friendUid = friendUid,
                existingFriends = state.friends,
                allCardsProgress = state.cardProgress,
                studiosProgress = state.studioProgress,
                expeditionsProgress = state.expeditionProgress
            )
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Removed from Studio Circle.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun setAccountabilityPartner(partnerUid: String) {
        val state = _uiState.value
        viewModelScope.launch {
            val res = repo.setAccountabilityPartner(firebaseUser.uid, partnerUid, state.friends)
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Accountability Partner updated.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun sendPartnerNudge(partnerUid: String, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            val res = repo.sendPartnerNudge(_uiState.value.profile, partnerUid, message)
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Encouragement note sent.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun updateSettings(
        dailyUnlockRule: DailyUnlockRule? = null,
        requireFriendGate: Boolean? = null,
        friendGateMode: FriendGateMode? = null,
        notificationEnabled: Boolean? = null,
        notificationHour: Int? = null,
        notificationMinute: Int? = null,
        eveningReminderEnabled: Boolean? = null,
        customLevelNames: Map<Int, String>? = null
    ) {
        val p = _uiState.value.profile
        val nextEnabled = notificationEnabled ?: p.notificationEnabled
        val nextHour = notificationHour ?: p.notificationHour
        val nextMinute = notificationMinute ?: p.notificationMinute
        val nextEvening = eveningReminderEnabled ?: p.eveningReminderEnabled

        CompositionReminderScheduler.applySchedule(
            context = getApplication(),
            enabled = nextEnabled,
            hour = nextHour,
            minute = nextMinute,
            eveningReminderEnabled = nextEvening
        )

        viewModelScope.launch {
            val res = repo.updateSettings(
                uid = firebaseUser.uid,
                dailyUnlockRule = dailyUnlockRule,
                requireFriendGate = requireFriendGate,
                friendGateMode = friendGateMode,
                notificationEnabled = notificationEnabled,
                notificationHour = notificationHour,
                notificationMinute = notificationMinute,
                eveningReminderEnabled = eveningReminderEnabled,
                customLevelNames = customLevelNames
            )
            _uiState.update {
                if (res.isSuccess) it.copy(statusBannerMessage = "Studio preferences updated.")
                else it.copy(errorMessage = res.exceptionOrNull()?.localizedMessage)
            }
        }
    }

    fun previewNotificationNow() {
        CompositionReminderScheduler.showReminderNotification(getApplication(), isEvening = false)
    }

    fun renderMyQrBitmap(): Bitmap? {
        val code = _uiState.value.profile.inviteCode
        if (code.isBlank()) return null
        return QrCodeUtils.generateQrBitmap(QrCodeUtils.buildInvitePayload(code))
    }

    private data class PrimarySnapshot(
        val profile: UserProfile?,
        val cards: Map<String, CardProgress>,
        val logs: Map<String, CompositionLog>,
        val studios: Map<Int, StudioProgress>,
        val expeditions: Map<Int, ExpeditionProgress>
    )

    private data class SecondarySnapshot(
        val books: List<BookEntry>,
        val savedInfluences: Map<String, SavedInfluence>,
        val friends: List<FriendLink>,
        val requests: List<FriendRequest>,
        val summaries: List<SharedSummary>,
        val nudges: List<PartnerNudge>
    )

    class Factory(
        private val application: Application,
        private val firebaseUser: FirebaseUser
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AtelierViewModel(application, firebaseUser) as T
        }
    }
}
