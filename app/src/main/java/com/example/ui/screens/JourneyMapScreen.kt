package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.CurriculumOverview
import com.example.data.Deck8AndExpeditionsCurriculum
import com.example.model.CardProgress
import com.example.model.CardSourceFlag
import com.example.model.CardStatus
import com.example.model.ChallengeCard
import com.example.model.DesignDeck
import com.example.model.DesignExpedition
import com.example.model.MasterStudio
import com.example.model.Stage1Readiness
import com.example.ui.components.FlowerBudSymbol
import com.example.ui.components.TerritoryTransitionOverlay
import com.example.ui.theme.CasarevaMarigold
import com.example.ui.theme.CasarevaMarigoldSoft
import com.example.ui.theme.ExpeditionGold
import com.example.ui.theme.ExpeditionGoldSoft
import com.example.ui.theme.ExpeditionObsidian
import com.example.ui.theme.ExpeditionSurface
import com.example.ui.theme.WarmOchre
import com.example.ui.theme.WarmPaperInk
import com.example.ui.theme.territoryAccentColor
import com.example.viewmodel.AtelierUiState

private enum class JourneyMode {
    CORE_TERRITORIES,
    MASTER_STUDIO,
    EXPEDITIONS
}

@Composable
fun JourneyMapScreen(
    state: AtelierUiState,
    onSelectDeck: (Int) -> Unit,
    onOpenCard: (ChallengeCard) -> Unit,
    onOpenComposition: () -> Unit,
    onSaveStudio: (studioId: Int, deliverablesDone: List<Int>, notes: String, markCompleted: Boolean, xpReward: Int) -> Unit,
    onSaveExpedition: (expeditionId: Int, briefIndex: Int, notes: String, markCompleted: Boolean, xpReward: Int) -> Unit,
    onSubmitMilestoneAssessment: (defenseNotes: String) -> Unit,
    onSpecialisedTerritoryVisibilityChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(JourneyMode.CORE_TERRITORIES) }
    var activeTerritoryId by remember { mutableStateOf<Int?>(null) }
    var transitioningDeck by remember { mutableStateOf<DesignDeck?>(null) }
    var activeStudioDialog by remember { mutableStateOf<MasterStudio?>(null) }
    var activeExpeditionDialog by remember { mutableStateOf<DesignExpedition?>(null) }
    var showLevel2Modal by remember { mutableStateOf(false) }

    LaunchedEffect(activeTerritoryId, transitioningDeck) {
        onSpecialisedTerritoryVisibilityChange(activeTerritoryId != null || transitioningDeck != null)
    }

    BackHandler(enabled = activeTerritoryId != null || transitioningDeck != null) {
        if (transitioningDeck != null) {
            transitioningDeck = null
        } else {
            activeTerritoryId = null
        }
    }

    val totalApproved = state.cardProgress.values.count { it.status == CardStatus.APPROVED }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        if (activeTerritoryId == null) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    JourneyStatusBanner(
                        state = state,
                        totalApprovedCards = totalApproved,
                        onOpenComposition = onOpenComposition
                    )
                }

                item {
                    Level2DestinationCard(
                        readiness = state.stage1Readiness,
                        onClick = { showLevel2Modal = true }
                    )
                }

                item {
                    JourneyModeSwitcher(
                        selectedMode = mode,
                        onSelectMode = { mode = it }
                    )
                }

                when (mode) {
                    JourneyMode.CORE_TERRITORIES -> {
                        item {
                            ParallelTerritoriesGrid(
                                decks = CurriculumOverview.coreDecks,
                                selectedDeckId = state.profile.selectedDeckId.coerceIn(1, 7),
                                cardProgress = state.cardProgress,
                                onSelectDeck = { deckId ->
                                    onSelectDeck(deckId)
                                    val chosen = CurriculumOverview.coreDecks.first { it.id == deckId }
                                    transitioningDeck = chosen
                                }
                            )
                        }
                    }

                    JourneyMode.MASTER_STUDIO -> {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Master Studios",
                                        style = MaterialTheme.typography.headlineLarge
                                    )
                                    Text(
                                        text = "Complete 1 capstone studio for Stage 1 readiness.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(Deck8AndExpeditionsCurriculum.masterStudios, key = { it.id }) { studio ->
                            val prevCompleted = studio.id == 1 || state.studioProgress[studio.id - 1]?.status == "COMPLETED"
                            val xpMet = state.profile.xp >= studio.unlockXp
                            val unlocked = xpMet && prevCompleted
                            val progress = state.studioProgress[studio.id]
                            val isCompleted = progress?.status == "COMPLETED"

                            OutlinedCard(
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isCompleted -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                                        unlocked -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        else -> MaterialTheme.colorScheme.outline
                                    }
                                ),
                                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeStudioDialog = studio }
                                    .testTag("studio_card_${studio.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "STUDIO ${studio.id.toString().padStart(2, '0')} · ${studio.durationLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = when {
                                                isCompleted -> MaterialTheme.colorScheme.secondaryContainer
                                                unlocked -> CasarevaMarigoldSoft
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ) {
                                            Text(
                                                text = when {
                                                    isCompleted -> "Completed"
                                                    unlocked -> "Open · +${studio.xpReward} XP"
                                                    !xpMet -> "${studio.unlockXp} XP req"
                                                    else -> "Studio ${studio.id - 1} first"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Medium,
                                                color = when {
                                                    isCompleted -> MaterialTheme.colorScheme.secondary
                                                    unlocked -> CasarevaMarigold
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${studio.title} · ${studio.subtitle}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = studio.brief,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    JourneyMode.EXPEDITIONS -> {
                        item {
                            Surface(
                                color = ExpeditionObsidian,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ExpeditionGold.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "WEEKLY MILESTONES · DAY ${state.journeyDayNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ExpeditionGold
                                        )
                                        Text(
                                            text = "Design Expeditions",
                                            style = MaterialTheme.typography.headlineLarge,
                                            color = WarmPaperInk
                                        )
                                        Text(
                                            text = "Unlocks permanently every 7th journey day.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ExpeditionGoldSoft.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }
                        }

                        items(Deck8AndExpeditionsCurriculum.designExpeditions, key = { it.id }) { exp ->
                            val unlocked = exp.id in state.unlockedExpeditionIds
                            val progress = state.expeditionProgress[exp.id]
                            val completed = progress?.status == "COMPLETED"

                            Surface(
                                color = ExpeditionSurface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (unlocked) ExpeditionGold.copy(alpha = 0.75f) else ExpeditionGold.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { activeExpeditionDialog = exp }
                                    .testTag("expedition_card_${exp.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "EXPEDITION ${exp.romanNumeral} · DAY ${exp.dayMilestone}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ExpeditionGold
                                        )
                                        Text(
                                            text = when {
                                                completed -> "Completed · +${exp.xpReward} XP"
                                                unlocked -> "Open · +${exp.xpReward} XP"
                                                else -> "Day ${exp.dayMilestone}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) CasarevaMarigold else Color(0xFFA09A8E)
                                        )
                                    }
                                    Text(
                                        text = exp.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = WarmPaperInk
                                    )
                                    Text(
                                        text = exp.themeSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD0C9BA),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        } else {
            val currentDeckId = activeTerritoryId!!.coerceIn(1, 7)
            val deck = CurriculumOverview.coreDecks.first { it.id == currentDeckId }
            val accent = territoryAccentColor(currentDeckId)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            IconButton(
                                onClick = { activeTerritoryId = null },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("territory_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Seven Territories"
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TERRITORY 0${deck.id} · ${deck.territoryName.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                                Text(
                                    text = deck.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CasarevaMarigoldSoft
                            ) {
                                Text(
                                    text = "${state.profile.xp} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CasarevaMarigold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        HorizontalDivider(color = accent.copy(alpha = 0.25f), thickness = 1.5.dp)
                    }
                }

                AnimatedContent(
                    targetState = currentDeckId,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "territory_workspace_switch",
                    modifier = Modifier.weight(1f)
                ) { animatedDeckId ->
                    val shownDeck = CurriculumOverview.coreDecks.first { it.id == animatedDeckId }
                    val shownCards = remember(animatedDeckId) { Deck8AndExpeditionsCurriculum.cardsForDeck(animatedDeckId) }
                    val shownAccent = territoryAccentColor(animatedDeckId)

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 760.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                TerritoryHeaderCard(
                                    deck = shownDeck,
                                    cards = shownCards,
                                    cardProgress = state.cardProgress
                                )
                            }

                            items(shownCards, key = { it.id }) { card ->
                                val progress = state.cardProgress[card.id]
                                val effectiveStatus = resolveCardStatus(card, shownCards, progress, state.cardProgress)
                                ChallengePathNodeRow(
                                    card = card,
                                    effectiveStatus = effectiveStatus,
                                    progress = progress,
                                    accentColor = shownAccent,
                                    onClick = { onOpenCard(card) }
                                )
                            }
                            item { Spacer(Modifier.height(12.dp)) }
                        }
                    }
                }

                PersistentTerritoryBottomSwitcher(
                    decks = CurriculumOverview.coreDecks,
                    activeDeckId = currentDeckId,
                    onSwitchDeck = { newDeckId ->
                        if (newDeckId != currentDeckId) {
                            onSelectDeck(newDeckId)
                            activeTerritoryId = newDeckId
                        }
                    }
                )
            }
        }

        transitioningDeck?.let { deck ->
            TerritoryTransitionOverlay(
                deck = deck,
                onFinished = {
                    activeTerritoryId = deck.id
                    transitioningDeck = null
                }
            )
        }
    }

    if (showLevel2Modal) {
        Level2PathwayDialog(
            state = state,
            onDismiss = { showLevel2Modal = false },
            onSubmitAssessment = onSubmitMilestoneAssessment
        )
    }

    activeStudioDialog?.let { studio ->
        val prevCompleted = studio.id == 1 || state.studioProgress[studio.id - 1]?.status == "COMPLETED"
        val unlocked = state.profile.xp >= studio.unlockXp && prevCompleted
        val prog = state.studioProgress[studio.id]
        StudioDossierDialog(
            studio = studio,
            unlocked = unlocked,
            initialDone = prog?.deliverablesDone?.toSet() ?: emptySet(),
            initialNotes = prog?.notes ?: "",
            isCompleted = prog?.status == "COMPLETED",
            onDismiss = { activeStudioDialog = null },
            onSave = { done, notes, complete ->
                onSaveStudio(studio.id, done.toList(), notes, complete, studio.xpReward)
                activeStudioDialog = null
            }
        )
    }

    activeExpeditionDialog?.let { exp ->
        val unlocked = exp.id in state.unlockedExpeditionIds
        val prog = state.expeditionProgress[exp.id]
        ExpeditionDossierDialog(
            expedition = exp,
            unlocked = unlocked,
            initialBrief = prog?.selectedBriefIndex ?: 0,
            initialNotes = prog?.notes ?: "",
            isCompleted = prog?.status == "COMPLETED",
            onDismiss = { activeExpeditionDialog = null },
            onSave = { idx, notes, complete ->
                onSaveExpedition(exp.id, idx, notes, complete, exp.xpReward)
                activeExpeditionDialog = null
            }
        )
    }
}

@Composable
private fun JourneyModeSwitcher(
    selectedMode: JourneyMode,
    onSelectMode: (JourneyMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val items = listOf(
                Triple(JourneyMode.CORE_TERRITORIES, "Territories", "tab_territories"),
                Triple(JourneyMode.MASTER_STUDIO, "Studios", "tab_master_studio"),
                Triple(JourneyMode.EXPEDITIONS, "Expeditions", "tab_expeditions")
            )
            items.forEach { (mode, label, tag) ->
                val selected = selectedMode == mode
                val isExpSelected = selected && mode == JourneyMode.EXPEDITIONS
                val container by animateColorAsState(
                    targetValue = when {
                        isExpSelected -> ExpeditionObsidian
                        selected -> MaterialTheme.colorScheme.surface
                        else -> Color.Transparent
                    },
                    label = "mode_bg"
                )
                val textColor = when {
                    isExpSelected -> ExpeditionGold
                    selected -> MaterialTheme.colorScheme.onSurface
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = container,
                    shadowElevation = if (selected) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectMode(mode) }
                        .testTag(tag)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyStatusBanner(
    state: AtelierUiState,
    totalApprovedCards: Int,
    onOpenComposition: () -> Unit
) {
    val levels = CurriculumOverview.defaultLevels
    val currentLevelCfg = levels.first { it.level == state.profile.level }
    val nextLevelCfg = levels.firstOrNull { it.level == state.profile.level + 1 }
    val levelProgress = if (nextLevelCfg != null) {
        val span = (nextLevelCfg.xpThreshold - currentLevelCfg.xpThreshold).coerceAtLeast(1)
        ((state.profile.xp - currentLevelCfg.xpThreshold).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val artistWeek = state.activeArtistWeek

    OutlinedCard(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Level ${state.profile.level} · ${state.activeLevelName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Daily Practice",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${state.profile.currentStreak}d",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "${state.profile.xp} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { levelProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (state.todayCompositionDone) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    1.dp,
                    if (state.todayCompositionDone) MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenComposition)
                    .testTag("banner_composition_cta")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlowerBudSymbol(
                        bloomProgress = if (state.todayCompositionDone) 1f else 0.16f,
                        size = 36.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.todayCompositionDone) {
                                "Sketch Done! ($totalApprovedCards/109 cards)"
                            } else {
                                "15-Min Sketch · ${artistWeek.artist.name}"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = artistWeek.artwork.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (state.todayCompositionDone) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = if (state.todayCompositionDone) "Open" else "Go!",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.todayCompositionDone) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Level2DestinationCard(
    readiness: Stage1Readiness,
    onClick: () -> Unit
) {
    OutlinedCard(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("level2_destination_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (readiness.level2Unlocked) "Level 2 · WAF Unlocked!" else "Goal · Level 2 WAF Studio",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${readiness.approvedCards}/${readiness.targetCards} cards · ${readiness.territoriesCovered}/${readiness.targetTerritories} decks · ${readiness.studiosCompleted}/${readiness.targetStudios} studio",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Inspect Level 2 pathway",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            LinearProgressIndicator(
                progress = { readiness.readinessFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ParallelTerritoriesGrid(
    decks: List<DesignDeck>,
    selectedDeckId: Int,
    cardProgress: Map<String, CardProgress>,
    onSelectDeck: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Design Decks",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "Tap any deck",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val columns = when {
                maxWidth >= 700.dp -> 3
                maxWidth >= 340.dp -> 2
                else -> 1
            }
            val rows = decks.chunked(columns)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { rowDecks ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowDecks.forEach { deck ->
                            val cards = remember(deck.id) {
                                Deck8AndExpeditionsCurriculum.cardsForDeck(deck.id)
                                    .filter { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE }
                            }
                            val done = cards.count { cardProgress[it.id]?.status == CardStatus.APPROVED }
                            val progress = if (cards.isNotEmpty()) done.toFloat() / cards.size.toFloat() else 0f
                            val isSelected = deck.id == selectedDeckId
                            val accent = territoryAccentColor(deck.id)

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.5.dp,
                                    color = if (isSelected) accent else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(122.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectDeck(deck.id) }
                                    .testTag("territory_node_${deck.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isSelected) accent else accent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "0${deck.id}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) WarmPaperInk else accent,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = "$done/${cards.size}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = deck.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = deck.territoryName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.weight(1f))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(6.dp)),
                                        color = accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                        repeat(columns - rowDecks.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TerritoryHeaderCard(
    deck: DesignDeck,
    cards: List<ChallengeCard>,
    cardProgress: Map<String, CardProgress>
) {
    val actionable = cards.filter { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE }
    val done = actionable.count { cardProgress[it.id]?.status == CardStatus.APPROVED }
    val progress = if (actionable.isNotEmpty()) done.toFloat() / actionable.size.toFloat() else 0f
    val accent = territoryAccentColor(deck.id)

    OutlinedCard(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deck.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "$done/${actionable.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            if (deck.missingCardsNote != null) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(deck.missingCardsNote, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

fun resolveCardStatus(
    card: ChallengeCard,
    deckCards: List<ChallengeCard>,
    progress: CardProgress?,
    allProgress: Map<String, CardProgress>
): CardStatus {
    if (card.sourceFlag == CardSourceFlag.MISSING_IN_SOURCE) return CardStatus.LOCKED
    if (progress != null && progress.status != CardStatus.LOCKED) return progress.status
    val actionable = deckCards.filter { it.sourceFlag != CardSourceFlag.MISSING_IN_SOURCE }.sortedBy { it.number }
    val firstActionable = actionable.firstOrNull()
    if (firstActionable?.id == card.id) {
        return CardStatus.AVAILABLE
    }
    val idx = actionable.indexOfFirst { it.id == card.id }
    val prev = if (idx > 0) actionable[idx - 1] else null
    return if (prev != null && allProgress[prev.id]?.status == CardStatus.APPROVED) {
        progress?.status ?: CardStatus.AVAILABLE
    } else {
        CardStatus.LOCKED
    }
}

@Composable
private fun ChallengePathNodeRow(
    card: ChallengeCard,
    effectiveStatus: CardStatus,
    progress: CardProgress?,
    accentColor: Color,
    onClick: () -> Unit
) {
    val isMissing = card.sourceFlag == CardSourceFlag.MISSING_IN_SOURCE
    val isLocked = effectiveStatus == CardStatus.LOCKED
    val isApproved = effectiveStatus == CardStatus.APPROVED
    val needsRevision = effectiveStatus == CardStatus.NEEDS_IMPROVEMENT || effectiveStatus == CardStatus.UNABLE_TO_ASSESS

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("challenge_card_${card.id}"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isMissing -> MaterialTheme.colorScheme.surfaceVariant
                        isApproved -> MaterialTheme.colorScheme.secondary
                        needsRevision -> MaterialTheme.colorScheme.tertiaryContainer
                        !isLocked -> accentColor
                        else -> MaterialTheme.colorScheme.surface
                    }
                )
                .border(
                    width = 2.dp,
                    color = when {
                        isApproved -> MaterialTheme.colorScheme.secondary
                        !isLocked -> accentColor
                        else -> MaterialTheme.colorScheme.outline
                    },
                    shape = CircleShape
                )
        ) {
            when {
                isApproved -> Icon(Icons.Outlined.CheckCircle, contentDescription = "Approved", tint = WarmPaperInk, modifier = Modifier.size(20.dp))
                needsRevision -> Icon(Icons.Outlined.Refresh, contentDescription = "Revision suggested", tint = MaterialTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(20.dp))
                !isLocked -> Icon(Icons.Outlined.PlayArrow, contentDescription = "Active challenge", tint = WarmPaperInk, modifier = Modifier.size(20.dp))
                else -> Icon(Icons.Outlined.Lock, contentDescription = "Preview only", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }

        OutlinedCard(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(
                width = if (!isLocked && !isApproved) 2.dp else 1.5.dp,
                color = when {
                    isApproved -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    !isLocked -> accentColor
                    else -> MaterialTheme.colorScheme.outline
                }
            ),
            colors = CardDefaults.outlinedCardColors(
                containerColor = if (isLocked) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${card.number.toString().padStart(2, '0')} · ${card.tierLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!isLocked) accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when {
                            isMissing -> "Missing"
                            isApproved -> "Done!"
                            effectiveStatus == CardStatus.NEEDS_IMPROVEMENT -> "Revise"
                            effectiveStatus == CardStatus.UNABLE_TO_ASSESS -> "Re-upload"
                            !isLocked -> "Start"
                            else -> "Locked"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isApproved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = card.title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = card.objective,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = CasarevaMarigoldSoft
                    ) {
                        Text(
                            text = "+${card.xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = CasarevaMarigold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        repeat(5) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx < card.difficultyStars) accentColor
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = card.estimatedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (progress != null && progress.checklistDone.isNotEmpty() && !isApproved) {
                    Text(
                        text = "${progress.checklistDone.size}/${card.checklist.size} deliverables checked",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun PersistentTerritoryBottomSwitcher(
    decks: List<DesignDeck>,
    activeDeckId: Int,
    onSwitchDeck: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shortNames = remember {
        mapOf(
            1 to "REV",
            2 to "IDEA",
            3 to "REAL",
            4 to "LIM",
            5 to "COMM",
            6 to "TECH",
            7 to "LEAD"
        )
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                decks.forEach { deck ->
                    val isActive = deck.id == activeDeckId
                    val accent = territoryAccentColor(deck.id)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isActive) accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSwitchDeck(deck.id) }
                            .testTag("bottom_territory_${deck.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "0${deck.id}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp,
                                color = if (isActive) WarmPaperInk else accent
                            )
                            Text(
                                text = shortNames[deck.id] ?: deck.title.take(4).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                color = if (isActive) WarmPaperInk.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Level2PathwayDialog(
    state: AtelierUiState,
    onDismiss: () -> Unit,
    onSubmitAssessment: (String) -> Unit
) {
    val readiness = state.stage1Readiness
    var defenseNotes by remember(state.profile.milestoneDefenseNotes) {
        mutableStateOf(state.profile.milestoneDefenseNotes)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("CASAREVA LEVEL 2", style = MaterialTheme.typography.labelSmall, color = CasarevaMarigold)
                    Text("The WAF Studio", style = MaterialTheme.typography.headlineLarge)
                }
                Text(
                    text = "Stage 1 builds your foundation across all 7 territories. Completing it unlocks dedicated World Architecture Festival (WAF) competition training.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmOchre.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, WarmOchre.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Proposed 100% Funding Reward (Aspirational)", style = MaterialTheme.typography.titleSmall, color = WarmOchre)
                        Text(
                            text = "Top-performing Stage 1 & Level 2 candidates may be considered for a proposed WAF competition funding award, subject to eligibility and final portfolio review.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("Stage 1 Criteria", style = MaterialTheme.typography.titleSmall)
                CriteriaRow("Approved Challenges", "${readiness.approvedCards} / ${readiness.targetCards}", readiness.approvedCards >= readiness.targetCards)
                CriteriaRow("Parallel Territories", "${readiness.territoriesCovered} / ${readiness.targetTerritories}", readiness.territoriesCovered >= readiness.targetTerritories)
                CriteriaRow("Master Studio", "${readiness.studiosCompleted} / ${readiness.targetStudios}", readiness.studiosCompleted >= readiness.targetStudios)
                CriteriaRow("Bouquet Flowers", "${readiness.bloomedFlowers} / ${readiness.targetFlowers}", readiness.bloomedFlowers >= readiness.targetFlowers)

                OutlinedTextField(
                    value = defenseNotes,
                    onValueChange = { defenseNotes = it },
                    label = { Text("Stage 1 Synthesis Defense") },
                    placeholder = { Text("Summarize your architectural method across precedents, constraints, and tectonics…") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (state.profile.milestoneReviewFeedback.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = state.profile.milestoneReviewFeedback,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close")
                    }
                    Button(
                        onClick = { onSubmitAssessment(defenseNotes) },
                        enabled = !state.isAssessingMilestone,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1.4f)
                            .testTag("submit_level2_assessment_button")
                    ) {
                        if (state.isAssessingMilestone) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(if (readiness.level2Unlocked) "Re-assess" else "Submit")
                    }
                }
            }
        }
    }
}

@Composable
private fun CriteriaRow(label: String, value: String, met: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(
                imageVector = if (met) Icons.Outlined.CheckCircle else Icons.Outlined.Lock,
                contentDescription = null,
                tint = if (met) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (met) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StudioDossierDialog(
    studio: MasterStudio,
    unlocked: Boolean,
    initialDone: Set<Int>,
    initialNotes: String,
    isCompleted: Boolean,
    onDismiss: () -> Unit,
    onSave: (Set<Int>, String, Boolean) -> Unit
) {
    var doneSet by remember { mutableStateOf(initialDone) }
    var notes by remember { mutableStateOf(initialNotes) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("MASTER STUDIO ${studio.id.toString().padStart(2, '0')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("${studio.title} · ${studio.subtitle}", style = MaterialTheme.typography.headlineMedium)
                }
                Text(studio.brief, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("Deliverables", style = MaterialTheme.typography.titleSmall)
                studio.deliverables.forEachIndexed { idx, deliv ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = unlocked) {
                                doneSet = if (idx in doneSet) doneSet - idx else doneSet + idx
                            }
                    ) {
                        Checkbox(
                            checked = idx in doneSet,
                            enabled = unlocked,
                            onCheckedChange = { checked ->
                                doneSet = if (checked) doneSet + idx else doneSet - idx
                            }
                        )
                        Text(deliv, style = MaterialTheme.typography.bodySmall)
                    }
                }

                Text("Jury Focus: ${studio.juryCriteria.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                if (unlocked) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Studio Dossier Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close")
                    }
                    if (unlocked) {
                        Button(
                            onClick = {
                                val allChecked = doneSet.size >= studio.deliverables.size && notes.trim().length >= 15
                                onSave(doneSet, notes, allChecked)
                            },
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(if (isCompleted) "Update" else if (doneSet.size >= studio.deliverables.size) "Complete" else "Save")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpeditionDossierDialog(
    expedition: DesignExpedition,
    unlocked: Boolean,
    initialBrief: Int,
    initialNotes: String,
    isCompleted: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, String, Boolean) -> Unit
) {
    var selectedBrief by remember { mutableIntStateOf(initialBrief.coerceIn(0, expedition.briefs.lastIndex)) }
    var notes by remember { mutableStateOf(initialNotes) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ExpeditionObsidian,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, ExpeditionGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("EXPEDITION ${expedition.romanNumeral} · DAY ${expedition.dayMilestone}", style = MaterialTheme.typography.labelSmall, color = ExpeditionGold)
                Text(expedition.title, style = MaterialTheme.typography.headlineLarge, color = WarmPaperInk)
                Text(expedition.themeSummary, style = MaterialTheme.typography.bodySmall, color = Color(0xFFD6D0C2))

                Text("Select Brief", style = MaterialTheme.typography.labelMedium, color = ExpeditionGoldSoft)
                expedition.briefs.forEachIndexed { idx, brief ->
                    val chosen = selectedBrief == idx
                    Surface(
                        color = if (chosen) ExpeditionGold.copy(alpha = 0.2f) else ExpeditionSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (chosen) ExpeditionGold else ExpeditionGold.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = unlocked) { selectedBrief = idx }
                    ) {
                        Text(
                            text = "${idx + 1}. $brief",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (chosen) ExpeditionGoldSoft else Color(0xFFE5DFD2),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }

                if (unlocked) {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Concept Notes") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Close", color = ExpeditionGoldSoft)
                    }
                    if (unlocked) {
                        Button(
                            onClick = { onSave(selectedBrief, notes, notes.trim().length >= 20) },
                            colors = ButtonDefaults.buttonColors(containerColor = ExpeditionGold, contentColor = ExpeditionObsidian),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(if (isCompleted) "Update" else if (notes.trim().length >= 20) "Complete (+500 XP)" else "Save")
                        }
                    }
                }
            }
        }
    }
}
