package com.example.model

enum class CardSourceFlag {
    COMPLETE,
    MISSING_IN_SOURCE,
    CONFLICT_FLAGGED,
    EDITORIAL_NOTE
}

enum class CardStatus {
    LOCKED,
    AVAILABLE,
    IN_PROGRESS,
    NEEDS_IMPROVEMENT,
    UNABLE_TO_ASSESS,
    APPROVED
}

enum class ReviewOutcome {
    APPROVED,
    NEEDS_IMPROVEMENT,
    UNABLE_TO_ASSESS
}

enum class CompositionStatus {
    BLOOMED,
    RESTED_OPENED
}

enum class DailyUnlockRule {
    ONE_PER_DAY,
    MULTI_DECK_DAILY
}

enum class FriendGateMode {
    NONE,
    STREAK_SYNC,
    PARTNER_CHECKIN
}

data class LevelConfig(
    val level: Int,
    val defaultName: String,
    val xpThreshold: Int,
    val architecturalEra: String,
    val themeDescription: String
)

data class DesignDeck(
    val id: Int,
    val title: String,
    val territoryName: String,
    val subtitle: String,
    val totalTargetCards: Int,
    val missingCardsNote: String? = null,
    val editorialNote: String? = null
)

data class SeasonVariation(
    val seasonNumber: Int,
    val title: String,
    val constraintDetail: String
)

data class ChallengeCard(
    val id: String,
    val deckId: Int,
    val number: Int,
    val title: String,
    val tierLabel: String,
    val mission: String,
    val objective: String,
    val brief: String,
    val checklist: List<String>,
    val requiredOutput: String,
    val skills: List<String>,
    val difficultyStars: Int,
    val estimatedTime: String,
    val xpReward: Int,
    val architectMindset: String? = null,
    val mentalModel: String? = null,
    val designAmbition: String? = null,
    val constraintLabel: String? = null,
    val supportsCustomBrief: Boolean = false,
    val defaultCompetitionBrief: String? = null,
    val seasonVariations: List<SeasonVariation> = emptyList(),
    val sourceFlag: CardSourceFlag = CardSourceFlag.COMPLETE,
    val sourceAuditNote: String? = null,
    val alternateTitle: String? = null,
    val alternateChecklist: List<String> = emptyList()
)

data class MasterStudio(
    val id: Int,
    val title: String,
    val subtitle: String,
    val unlockXp: Int,
    val durationLabel: String,
    val durationConflictNote: String? = null,
    val brief: String,
    val deliverables: List<String>,
    val juryCriteria: List<String>,
    val xpReward: Int
)

data class DesignExpedition(
    val id: Int,
    val romanNumeral: String,
    val title: String,
    val dayMilestone: Int,
    val themeSummary: String,
    val briefs: List<String>,
    val deliverables: List<String>,
    val xpReward: Int = 500
)

data class ArtistArtwork(
    val id: String,
    val title: String,
    val yearAndMedium: String,
    val compositionFocus: String,
    val studyPrompt: String,
    val archetypeKey: String
)

data class MasterArtist(
    val id: String,
    val name: String,
    val era: String,
    val spatialPrinciple: String,
    val artworks: List<ArtistArtwork>
)

data class ActiveArtistWeek(
    val artist: MasterArtist,
    val artwork: ArtistArtwork,
    val weekNumber: Int,
    val dayInWeek: Int
)

data class CompositionStudy(
    val id: String,
    val practitioner: String,
    val role: String,
    val title: String,
    val observationCue: String,
    val studyPrompt: String,
    val drawableKey: String
)

data class InfluenceProfile(
    val id: String,
    val name: String,
    val discipline: String,
    val eraOrPlace: String,
    val keyWork: String,
    val coreIdea: String,
    val practiceTakeaway: String,
    val recommendedReading: String
)

data class Stage1Readiness(
    val approvedCards: Int,
    val targetCards: Int = 7,
    val territoriesCovered: Int,
    val targetTerritories: Int = 4,
    val studiosCompleted: Int,
    val targetStudios: Int = 1,
    val bloomedFlowers: Int,
    val targetFlowers: Int = 7,
    val milestoneAssessmentPassed: Boolean,
    val level2Unlocked: Boolean
) {
    val criteriaMet: Boolean
        get() = approvedCards >= targetCards &&
            territoriesCovered >= targetTerritories &&
            studiosCompleted >= targetStudios &&
            bloomedFlowers >= targetFlowers

    val readinessFraction: Float
        get() {
            val parts = listOf(
                (approvedCards.toFloat() / targetCards).coerceIn(0f, 1f),
                (territoriesCovered.toFloat() / targetTerritories).coerceIn(0f, 1f),
                (studiosCompleted.toFloat() / targetStudios).coerceIn(0f, 1f),
                (bloomedFlowers.toFloat() / targetFlowers).coerceIn(0f, 1f),
                if (milestoneAssessmentPassed) 1f else 0f
            )
            return (parts.sum() / parts.size).coerceIn(0f, 1f)
        }
}

data class UserProfile(
    val uid: String = "",
    val displayName: String = "Architect",
    val photoUrl: String = "",
    val inviteCode: String = "",
    val xp: Int = 0,
    val level: Int = 1,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val bloomedFlowers: Int = 0,
    val restingBuds: Int = 0,
    val unlockedExpeditionCount: Int = 0,
    val activePartnerUid: String = "",
    val requireFriendProgressionGate: Boolean = false,
    val friendGateMode: FriendGateMode = FriendGateMode.NONE,
    val dailyUnlockRule: DailyUnlockRule = DailyUnlockRule.ONE_PER_DAY,
    val lastDailyUnlockDate: String = "",
    val lastCompositionDate: String = "",
    val hasCompletedOnboarding: Boolean = false,
    val selectedDeckId: Int = 1,
    val notificationEnabled: Boolean = false,
    val notificationHour: Int = 9,
    val notificationMinute: Int = 0,
    val eveningReminderEnabled: Boolean = false,
    val customLevelNames: Map<Int, String> = emptyMap(),
    val journeyStartDate: String = "",
    val milestoneAssessmentPassed: Boolean = false,
    val level2Unlocked: Boolean = false,
    val milestoneDefenseNotes: String = "",
    val milestoneReviewFeedback: String = ""
)

data class CardProgress(
    val cardId: String = "",
    val deckId: Int = 1,
    val cardNumber: Int = 1,
    val checklistDone: List<Int> = emptyList(),
    val draftNotes: String = "",
    val competitionBrief: String = "",
    val selectedSeason: Int = 1,
    val status: CardStatus = CardStatus.LOCKED,
    val reviewFeedback: String = "",
    val missingItems: List<String> = emptyList(),
    val submissionLabel: String = ""
)

data class CompositionLog(
    val dateKey: String = "",
    val artistName: String = "",
    val studyTitle: String = "",
    val durationSeconds: Int = 900,
    val notes: String = "",
    val status: CompositionStatus = CompositionStatus.BLOOMED,
    val sourceMode: String = "SKETCH"
)

data class StudioProgress(
    val studioId: Int = 1,
    val deliverablesDone: List<Int> = emptyList(),
    val notes: String = "",
    val status: String = "LOCKED"
)

data class ExpeditionProgress(
    val expeditionId: Int = 1,
    val selectedBriefIndex: Int = 0,
    val notes: String = "",
    val status: String = "LOCKED"
)

data class BookEntry(
    val bookId: String = "",
    val title: String = "",
    val author: String = "",
    val progressPercent: Int = 0,
    val completed: Boolean = false,
    val notes: String = "",
    val linkedTargetId: String = "",
    val linkedTargetLabel: String = ""
)

data class SavedInfluence(
    val influenceId: String = "",
    val name: String = "",
    val notes: String = ""
)

data class FriendLink(
    val friendUid: String = "",
    val displayName: String = "",
    val isAccountabilityPartner: Boolean = false
)

data class FriendRequest(
    val requestId: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toName: String = "",
    val memberUids: List<String> = emptyList(),
    val status: String = "PENDING"
)

data class SharedSummary(
    val uid: String = "",
    val displayName: String = "",
    val xp: Int = 0,
    val level: Int = 1,
    val currentStreak: Int = 0,
    val bloomedFlowers: Int = 0,
    val completedCards: Int = 0,
    val completedStudios: Int = 0,
    val completedExpeditions: Int = 0,
    val friendUids: List<String> = emptyList()
)

data class PartnerNudge(
    val nudgeId: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val memberUids: List<String> = emptyList(),
    val message: String = ""
)

data class AiReviewResult(
    val outcome: ReviewOutcome,
    val summary: String,
    val checklistFeedback: List<String>,
    val missingElements: List<String>,
    val nextAction: String
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)
