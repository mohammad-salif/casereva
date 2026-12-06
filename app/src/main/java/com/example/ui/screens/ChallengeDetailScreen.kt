package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AiReviewResult
import com.example.model.CardProgress
import com.example.model.CardSourceFlag
import com.example.model.CardStatus
import com.example.model.ChallengeCard
import com.example.model.ReviewOutcome
import com.example.ui.theme.CasarevaMarigold
import com.example.ui.theme.SageBotanical
import com.example.ui.theme.WarmOchre
import com.example.ui.theme.territoryAccentColor
import kotlinx.coroutines.delay

private enum class ChallengeFlowStep {
    OVERVIEW,
    WORK_SESSION
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChallengeDetailScreen(
    card: ChallengeCard,
    initialProgress: CardProgress?,
    effectiveStatus: CardStatus,
    isReviewing: Boolean,
    aiReviewPendingUnavailable: Boolean,
    latestAiReview: AiReviewResult?,
    onBack: () -> Unit,
    onSaveDraft: (CardProgress) -> Unit,
    onSubmitForAiReview: (CardProgress, Uri?, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var flowStep by remember(card.id) { mutableStateOf(ChallengeFlowStep.OVERVIEW) }

    BackHandler {
        if (flowStep == ChallengeFlowStep.WORK_SESSION) {
            flowStep = ChallengeFlowStep.OVERVIEW
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val accent = territoryAccentColor(card.deckId)
    val estimatedMinutes = remember(card.id) { parseEstimatedMinutes(card.estimatedTime) }
    val estimatedSeconds = estimatedMinutes * 60
    val halfwaySeconds = (estimatedSeconds / 2).coerceAtLeast(60)

    var elapsedSeconds by remember(card.id) { mutableIntStateOf(0) }
    var halfwayShownOnce by remember(card.id) { mutableStateOf(false) }
    var halfwayBannerVisible by remember(card.id) { mutableStateOf(false) }

    var checkedIndices by remember(card.id, initialProgress?.checklistDone) {
        mutableStateOf(initialProgress?.checklistDone?.toSet() ?: emptySet())
    }
    var draftNotes by remember(card.id, initialProgress?.draftNotes) {
        mutableStateOf(initialProgress?.draftNotes ?: "")
    }
    var competitionBrief by remember(card.id, initialProgress?.competitionBrief) {
        mutableStateOf(
            initialProgress?.competitionBrief?.takeIf { it.isNotBlank() }
                ?: card.defaultCompetitionBrief
                ?: ""
        )
    }
    var selectedSeason by remember(card.id, initialProgress?.selectedSeason) {
        mutableIntStateOf(initialProgress?.selectedSeason ?: 1)
    }
    var attachedUri by remember(card.id) { mutableStateOf<Uri?>(null) }
    var attachedLabel by remember(card.id, initialProgress?.submissionLabel) {
        mutableStateOf(initialProgress?.submissionLabel ?: "")
    }
    var attachmentError by remember { mutableStateOf<String?>(null) }

    // Active session timer runs only in Step B and never blocks early submission
    LaunchedEffect(flowStep, isReviewing) {
        if (flowStep == ChallengeFlowStep.WORK_SESSION) {
            while (true) {
                delay(1000L)
                elapsedSeconds += 1
                if (!halfwayShownOnce && elapsedSeconds >= halfwaySeconds && !isReviewing) {
                    halfwayShownOnce = true
                    halfwayBannerVisible = true
                }
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachedUri = uri
            attachedLabel = "Image attached (${uri.lastPathSegment?.takeLast(24) ?: "study"})"
            attachmentError = null
        }
    }

    val pdfPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: ""
            if (mime.contains("pdf") || mime.startsWith("image/") || mime.startsWith("text/")) {
                attachedUri = uri
                attachedLabel = "File attached (${mime.substringAfter("/")})"
                attachmentError = null
            } else {
                attachmentError = "Select an image, PDF, or text document."
            }
        }
    }

    val isMissingInSource = card.sourceFlag == CardSourceFlag.MISSING_IN_SOURCE
    val isLocked = effectiveStatus == CardStatus.LOCKED
    val canSubmit = !isLocked && !isMissingInSource

    fun buildCurrentProgress(): CardProgress = CardProgress(
        cardId = card.id,
        deckId = card.deckId,
        cardNumber = card.number,
        checklistDone = checkedIndices.sorted(),
        draftNotes = draftNotes,
        competitionBrief = competitionBrief,
        selectedSeason = selectedSeason,
        status = initialProgress?.status ?: effectiveStatus,
        reviewFeedback = initialProgress?.reviewFeedback ?: "",
        missingItems = initialProgress?.missingItems ?: emptyList(),
        submissionLabel = attachedLabel
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (flowStep == ChallengeFlowStep.WORK_SESSION) {
                                flowStep = ChallengeFlowStep.OVERVIEW
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("challenge_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (flowStep == ChallengeFlowStep.OVERVIEW) {
                                "Domain 0${card.deckId} · Card ${card.number.toString().padStart(2, '0')}"
                            } else {
                                "Work Session · Card ${card.number.toString().padStart(2, '0')}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                }
            }

            if (flowStep == ChallengeFlowStep.OVERVIEW) {
                // STEP A — CLEAN OVERVIEW BEFORE WORK BEGINS
                if (isMissingInSource) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Info, contentDescription = null)
                                Text(
                                    text = card.sourceAuditNote ?: card.brief,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                } else if (isLocked) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Complete the prior card in Domain 0${card.deckId} to unlock submission.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Compact 3-column metadata strip
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Reward",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "+${card.xpReward} XP",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = CasarevaMarigold
                                )
                            }
                            VerticalDivider(
                                modifier = Modifier.height(30.dp),
                                color = MaterialTheme.colorScheme.outline
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .padding(start = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Estimate",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = card.estimatedTime,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            VerticalDivider(
                                modifier = Modifier.height(30.dp),
                                color = MaterialTheme.colorScheme.outline
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Complexity",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    repeat(5) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (idx < card.difficultyStars) accent
                                                    else MaterialTheme.colorScheme.outline
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Clean structured Brief & Deliverables card
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Objective", style = MaterialTheme.typography.labelMedium, color = accent)
                                Text(
                                    text = card.objective,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Studio Brief",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(card.brief, style = MaterialTheme.typography.bodyMedium)
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Deliverables",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SageBotanical
                                )
                                Text(card.requiredOutput, style = MaterialTheme.typography.bodyMedium)
                                if (card.checklist.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        card.checklist.forEach { item ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 7.dp)
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(accent)
                                                )
                                                Text(
                                                    text = item,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Refined Skills Tag Strip
                if (card.skills.isNotEmpty()) {
                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            card.skills.forEach { skill ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                                ) {
                                    Text(
                                        text = skill,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (card.sourceAuditNote != null && !isMissingInSource) {
                    item {
                        Text(
                            text = card.sourceAuditNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (canSubmit) {
                    item {
                        Button(
                            onClick = { flowStep = ChallengeFlowStep.WORK_SESSION },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("confirm_begin_challenge_button")
                        ) {
                            Text(
                                text = "Begin Challenge",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            } else {
                // STEP B — DISTRACTION-FREE WORK SESSION
                item {
                    val progressFrac = (elapsedSeconds.toFloat() / estimatedSeconds.toFloat()).coerceIn(0f, 1f)
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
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
                                Column {
                                    Text(
                                        text = "Session Timer",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${formatSessionDuration(elapsedSeconds)} / $estimatedMinutes:00",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = accent
                                    )
                                }
                                TextButton(
                                    onClick = { flowStep = ChallengeFlowStep.OVERVIEW },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("View Brief")
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progressFrac },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = accent,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                // Non-blocking Halfway Encouragement Companion Banner
                item {
                    AnimatedVisibility(
                        visible = halfwayBannerVisible,
                        enter = fadeIn(tween(400)),
                        exit = fadeOut(tween(300))
                    ) {
                        HalfwayEncouragementBanner(
                            onDismiss = { halfwayBannerVisible = false }
                        )
                    }
                }

                if (card.supportsCustomBrief) {
                    item {
                        OutlinedTextField(
                            value = competitionBrief,
                            onValueChange = { competitionBrief = it },
                            label = { Text("Active Brief") },
                            placeholder = { Text("e.g., Micro Living Unit, Timber Ferry Terminal…") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (card.seasonVariations.isNotEmpty()) {
                    item {
                        OutlinedCard(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Constraint Season", style = MaterialTheme.typography.labelMedium, color = accent)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    card.seasonVariations.forEach { season ->
                                        FilterChip(
                                            selected = selectedSeason == season.seasonNumber,
                                            onClick = { selectedSeason = season.seasonNumber },
                                            label = { Text(season.title) }
                                        )
                                    }
                                }
                                card.seasonVariations.firstOrNull { it.seasonNumber == selectedSeason }?.let { activeSeason ->
                                    Text(
                                        text = activeSeason.constraintDetail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Essential Deliverables Checklist
                if (card.checklist.isNotEmpty()) {
                    item {
                        val checklistFraction = checkedIndices.size.toFloat() / card.checklist.size.toFloat()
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
                                    Text("Deliverables", style = MaterialTheme.typography.labelMedium, color = accent)
                                    Text(
                                        text = "${checkedIndices.size} / ${card.checklist.size}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SageBotanical
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { checklistFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                                card.checklist.forEachIndexed { idx, step ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                checkedIndices = if (idx in checkedIndices) checkedIndices - idx else checkedIndices + idx
                                            }
                                            .padding(end = 6.dp)
                                    ) {
                                        Checkbox(
                                            checked = idx in checkedIndices,
                                            onCheckedChange = { checked ->
                                                checkedIndices = if (checked) checkedIndices + idx else checkedIndices - idx
                                            }
                                        )
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Workspace Notes, File Upload & Immediate / Early Submission
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Work & Submission", style = MaterialTheme.typography.labelMedium, color = accent)

                            OutlinedTextField(
                                value = draftNotes,
                                onValueChange = { draftNotes = it },
                                label = { Text("Studio Notes") },
                                placeholder = { Text("Document your spatial decisions and key trade-offs…") },
                                minLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("challenge_notes_input")
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        imagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("attach_image_button")
                                ) {
                                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Drawing")
                                }
                                OutlinedButton(
                                    onClick = { pdfPicker.launch(arrayOf("application/pdf", "image/*")) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("attach_pdf_button")
                                ) {
                                    Icon(Icons.Outlined.AttachFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("PDF")
                                }
                            }

                            if (attachedUri != null) {
                                val mime = context.contentResolver.getType(attachedUri!!) ?: ""
                                if (mime.startsWith("image/")) {
                                    AsyncImage(
                                        model = attachedUri,
                                        contentDescription = "Attached architectural submission preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(170.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text(
                                    text = attachedLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SageBotanical
                                )
                            } else if (attachedLabel.isNotBlank()) {
                                Text(
                                    text = "Last submitted: $attachedLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (attachmentError != null) {
                                Text(
                                    text = attachmentError!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedButton(
                                    onClick = { onSaveDraft(buildCurrentProgress()) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("save_draft_button")
                                ) {
                                    Text(stringResource(R.string.action_save_draft))
                                }
                                Button(
                                    enabled = !isReviewing,
                                    onClick = {
                                        if (attachedUri == null && draftNotes.trim().length < 25) {
                                            attachmentError = context.getString(R.string.error_no_image_selected)
                                        } else {
                                            attachmentError = null
                                            halfwayShownOnce = true
                                            halfwayBannerVisible = false
                                            onSubmitForAiReview(
                                                buildCurrentProgress(),
                                                attachedUri,
                                                attachedLabel.ifBlank { "Written architectural analysis" }
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .heightIn(min = 48.dp)
                                        .testTag("submit_ai_review_button")
                                ) {
                                    if (isReviewing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Reviewing…")
                                    } else {
                                        Text(
                                            if (elapsedSeconds < halfwaySeconds) "Submit Early"
                                            else stringResource(R.string.action_submit_review)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Clear AI Unavailable / Pending State (never fakes approval)
                if (aiReviewPendingUnavailable) {
                    item {
                        Surface(
                            color = WarmOchre.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, WarmOchre.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "AI Review Pending",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = WarmOchre
                                )
                                Text(
                                    text = "Your draft is saved. Retry AI review once your connection is steady.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // AI Studio Feedback Card
            val storedFeedback = initialProgress?.reviewFeedback.orEmpty()
            val storedMissing = initialProgress?.missingItems.orEmpty()
            if (latestAiReview != null || storedFeedback.isNotBlank()) {
                item {
                    val outcome = latestAiReview?.outcome ?: when (effectiveStatus) {
                        CardStatus.APPROVED -> ReviewOutcome.APPROVED
                        CardStatus.NEEDS_IMPROVEMENT -> ReviewOutcome.NEEDS_IMPROVEMENT
                        else -> ReviewOutcome.UNABLE_TO_ASSESS
                    }
                    val containerColor = when (outcome) {
                        ReviewOutcome.APPROVED -> MaterialTheme.colorScheme.secondaryContainer
                        ReviewOutcome.NEEDS_IMPROVEMENT -> MaterialTheme.colorScheme.tertiaryContainer
                        ReviewOutcome.UNABLE_TO_ASSESS -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Surface(
                        color = containerColor,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (outcome == ReviewOutcome.APPROVED) Icons.Outlined.CheckCircle else Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when (outcome) {
                                        ReviewOutcome.APPROVED -> "AI Mentor · Approved"
                                        ReviewOutcome.NEEDS_IMPROVEMENT -> "AI Mentor · Needs Revision"
                                        ReviewOutcome.UNABLE_TO_ASSESS -> "AI Mentor · Unable to Assess"
                                    },
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Text(
                                text = latestAiReview?.summary ?: storedFeedback,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val missing = latestAiReview?.missingElements ?: storedMissing
                            if (missing.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                Text("Missing Elements", style = MaterialTheme.typography.labelLarge)
                                missing.forEach { m ->
                                    Text("• $m", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            latestAiReview?.checklistFeedback?.takeIf { it.isNotEmpty() }?.let { fb ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                                Text("Design Notes", style = MaterialTheme.typography.labelLarge)
                                fb.forEach { line ->
                                    Text("• $line", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            latestAiReview?.nextAction?.takeIf { it.isNotBlank() }?.let { next ->
                                Text(
                                    text = "Next: $next",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun HalfwayEncouragementBanner(onDismiss: () -> Unit) {
    val infinite = rememberInfiniteTransition(label = "halfway_thumb")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "thumb_scale"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ThumbUp,
                    contentDescription = "Halfway encouragement",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .size(20.dp)
                        .scale(pulse)
                )
                Column {
                    Text(
                        text = "Halfway through your session",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Keep developing your spatial hierarchy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.Close, contentDescription = "Dismiss", modifier = Modifier.size(18.dp))
            }
        }
    }
}

private fun parseEstimatedMinutes(raw: String): Int {
    val numbers = Regex("""\d+""").findAll(raw).mapNotNull { it.value.toIntOrNull() }.toList()
    if (numbers.isEmpty()) return 45
    return when {
        raw.contains("hour", ignoreCase = true) || raw.contains("hr", ignoreCase = true) -> {
            (numbers.average().toInt() * 60).coerceIn(30, 180)
        }
        numbers.size >= 2 -> ((numbers[0] + numbers[1]) / 2).coerceIn(15, 180)
        else -> numbers[0].coerceIn(15, 180)
    }
}

private fun formatSessionDuration(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%02d:%02d".format(mins, secs)
}
