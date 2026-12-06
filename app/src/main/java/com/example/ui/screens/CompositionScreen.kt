package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.OpenWith
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.model.CompositionStudy
import com.example.ui.components.FlowerBudSymbol
import com.example.ui.components.MasterArtworkStudyCanvas
import com.example.ui.theme.CharcoalInk
import com.example.ui.theme.LimestonePaper
import com.example.ui.theme.SageBotanical
import com.example.ui.theme.TerracottaPrimary
import com.example.ui.theme.WarmOchre
import com.example.viewmodel.AtelierUiState
import kotlinx.coroutines.delay

private enum class DrawingTool(
    val label: String,
    val baseWidth: Float,
    val defaultAlpha: Float,
    val roundCap: Boolean = true,
    val isTexturePass: Boolean = false,
    val isEraser: Boolean = false
) {
    PENCIL_2H("2H", 2.4f, 0.58f),
    PENCIL_HB("HB", 4.5f, 0.82f),
    PENCIL_4B("4B", 7.8f, 0.95f),
    FINELINER("Pen", 3.0f, 1.0f, roundCap = false),
    CHARCOAL("Charcoal", 15f, 0.45f, isTexturePass = true),
    SOFT_BRUSH("Soft", 14f, 0.48f),
    HARD_BRUSH("Hard", 11f, 0.96f, roundCap = false),
    WATERCOLOR("Wash", 24f, 0.22f),
    ERASER("Eraser", 18f, 1.0f, isEraser = true)
}

private data class SketchStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float,
    val tool: DrawingTool
)

@Composable
fun CompositionScreen(
    state: AtelierUiState,
    onSubmitComposition: (study: CompositionStudy, durationSeconds: Int, notes: String, sourceMode: String) -> Unit,
    onDismissCelebration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val artistWeek = state.activeArtistWeek
    val artist = artistWeek.artist
    val artwork = artistWeek.artwork
    val study = state.todayStudy

    var remainingSeconds by remember(study.id) { mutableIntStateOf(900) }
    var isTimerRunning by remember(study.id) { mutableStateOf(false) }

    LaunchedEffect(isTimerRunning, remainingSeconds) {
        if (isTimerRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            isTimerRunning = false
        }
    }

    var useSketchPad by remember { mutableStateOf(true) }
    var activeTool by remember { mutableStateOf(DrawingTool.PENCIL_HB) }
    var brushMultiplier by remember { mutableFloatStateOf(1f) }
    var activeColor by remember { mutableStateOf(CharcoalInk) }
    var zoomPanMode by remember { mutableStateOf(false) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val strokes = remember { mutableStateListOf<SketchStroke>() }
    val redoStack = remember { mutableStateListOf<SketchStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    var uploadedImageUri by remember { mutableStateOf<Uri?>(null) }
    var reflectionNotes by remember { mutableStateOf("") }
    var validationMessage by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            uploadedImageUri = uri
            validationMessage = null
        }
    }

    val paletteColors = remember {
        listOf(
            CharcoalInk to "Charcoal",
            Color(0xFF5D4638) to "Sepia",
            TerracottaPrimary to "Clay",
            SageBotanical to "Sage",
            Color(0xFF4F6270) to "Slate",
            WarmOchre to "Ochre",
            LimestonePaper to "Chalk"
        )
    }

    fun strokeColorFor(tool: DrawingTool, pigment: Color): Color {
        return if (tool.isEraser) LimestonePaper else pigment.copy(alpha = tool.defaultAlpha)
    }

    fun strokeWidthFor(tool: DrawingTool): Float = (tool.baseWidth * brushMultiplier).coerceIn(1.5f, 52f)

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
            // 1. Unified Daily Ritual & 15-Minute Studio Timer Card
            item {
                val mins = remainingSeconds / 60
                val secs = remainingSeconds % 60
                val formatted = "%02d:%02d".format(mins, secs)

                OutlinedCard(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowerBudSymbol(
                                bloomProgress = if (state.todayCompositionDone) 1f else 0.16f,
                                size = 56.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Daily Composition · 15 Min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (state.todayCompositionDone) {
                                        "Flower Opened · ${state.profile.currentStreak}d Streak"
                                    } else {
                                        "A Quiet Bud Awaits"
                                    },
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                if (state.restingBudCount > 0) {
                                    Text(
                                        text = "${state.restingBudCount} resting ${if (state.restingBudCount == 1) "bud" else "buds"} ready to open.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Studio Timer",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatted,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        isTimerRunning = false
                                        remainingSeconds = 900
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Outlined.Refresh, contentDescription = "Reset timer")
                                }
                                Button(
                                    onClick = { isTimerRunning = !isTimerRunning },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("composition_timer_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (isTimerRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isTimerRunning) "Pause" else "Start 15:00")
                                }
                            }
                        }
                    }
                }
            }

            // 2. Weekly Rotating Master Artist Reference Card
            item {
                OutlinedCard(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "Week ${artistWeek.weekNumber} · Day ${artistWeek.dayInWeek} of 7",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(artist.name, style = MaterialTheme.typography.headlineLarge)
                            Text(
                                text = "${artwork.title} (${artwork.yearAndMedium})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        MasterArtworkStudyCanvas(
                            archetypeKey = artwork.archetypeKey,
                            artistName = artist.name,
                            artworkTitle = artwork.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Spatial Principle · ${artist.spatialPrinciple}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SageBotanical
                                )
                                Text(artwork.compositionFocus, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Text(
                            text = "Prompt: ${artwork.studyPrompt}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Segmented Studio Canvas vs Paper Upload Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        CompositionModeSegment(
                            label = "Studio Canvas",
                            selected = useSketchPad,
                            onClick = { useSketchPad = true },
                            modifier = Modifier.weight(1f)
                        )
                        CompositionModeSegment(
                            label = "Upload Paper",
                            selected = !useSketchPad,
                            onClick = { useSketchPad = false },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (useSketchPad) {
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Top Action Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CompactModeToggle(
                                        selected = !zoomPanMode,
                                        onClick = { zoomPanMode = false },
                                        icon = Icons.Outlined.Edit,
                                        label = "Draw"
                                    )
                                    CompactModeToggle(
                                        selected = zoomPanMode,
                                        onClick = { zoomPanMode = true },
                                        icon = Icons.Outlined.OpenWith,
                                        label = "${"%.1f".format(zoomScale)}x"
                                    )
                                    if (zoomScale > 1.02f || panOffset != Offset.Zero) {
                                        IconButton(
                                            onClick = {
                                                zoomScale = 1f
                                                panOffset = Offset.Zero
                                            },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Outlined.CenterFocusWeak, contentDescription = "Reset zoom")
                                        }
                                    }
                                }
                                Row {
                                    IconButton(
                                        enabled = strokes.isNotEmpty(),
                                        onClick = {
                                            if (strokes.isNotEmpty()) {
                                                val popped = strokes.removeAt(strokes.lastIndex)
                                                redoStack.add(popped)
                                            }
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "Undo")
                                    }
                                    IconButton(
                                        enabled = redoStack.isNotEmpty(),
                                        onClick = {
                                            if (redoStack.isNotEmpty()) {
                                                val restored = redoStack.removeAt(redoStack.lastIndex)
                                                strokes.add(restored)
                                            }
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = "Redo")
                                    }
                                    IconButton(
                                        onClick = {
                                            strokes.clear()
                                            redoStack.clear()
                                        },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear canvas")
                                    }
                                }
                            }

                            // Scrollable Tool Presets Strip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DrawingTool.entries.forEach { tool ->
                                    val selected = activeTool == tool
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier
                                            .heightIn(min = 38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                activeTool = tool
                                                zoomPanMode = false
                                            }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = tool.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // Muted Pigment Swatches + Size Slider
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                paletteColors.forEach { (col, name) ->
                                    val isSelected = activeColor == col && !activeTool.isEraser
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                activeColor = col
                                                if (activeTool.isEraser) activeTool = DrawingTool.PENCIL_HB
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(col)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Size",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Slider(
                                    value = brushMultiplier,
                                    onValueChange = { brushMultiplier = it },
                                    valueRange = 0.5f..2.4f,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${strokeWidthFor(activeTool).toInt()}px",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Interactive Zoomable / Pannable Studio Canvas
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(290.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LimestonePaper)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                    .onSizeChanged { canvasSize = it }
                                    .pointerInput(zoomPanMode, activeTool, activeColor, brushMultiplier) {
                                        if (zoomPanMode) {
                                            detectTransformGestures { _, pan, zoom, _ ->
                                                val nextScale = (zoomScale * zoom).coerceIn(1f, 3.5f)
                                                zoomScale = nextScale
                                                val maxPanX = (canvasSize.width * (nextScale - 1f)) / 2f
                                                val maxPanY = (canvasSize.height * (nextScale - 1f)) / 2f
                                                panOffset = Offset(
                                                    x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                                    y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                                )
                                            }
                                        } else {
                                            detectDragGestures(
                                                onDragStart = { screenPt ->
                                                    val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                                    val canvasPt = center + (screenPt - center - panOffset) / zoomScale
                                                    activePoints = listOf(canvasPt)
                                                    validationMessage = null
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    val center = Offset(canvasSize.width / 2f, canvasSize.height / 2f)
                                                    val canvasPt = center + (change.position - center - panOffset) / zoomScale
                                                    activePoints = activePoints + canvasPt
                                                },
                                                onDragEnd = {
                                                    if (activePoints.size > 1) {
                                                        val col = strokeColorFor(activeTool, activeColor)
                                                        val w = strokeWidthFor(activeTool)
                                                        strokes.add(SketchStroke(activePoints, col, w, activeTool))
                                                        redoStack.clear()
                                                    }
                                                    activePoints = emptyList()
                                                },
                                                onDragCancel = { activePoints = emptyList() }
                                            )
                                        }
                                    }
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            scaleX = zoomScale
                                            scaleY = zoomScale
                                            translationX = panOffset.x
                                            translationY = panOffset.y
                                            transformOrigin = TransformOrigin.Center
                                        }
                                ) {
                                    drawLine(
                                        color = Color(0x1E2B2B28),
                                        start = Offset(0f, size.height * 0.618f),
                                        end = Offset(size.width, size.height * 0.618f),
                                        strokeWidth = 1f
                                    )
                                    drawLine(
                                        color = Color(0x1E2B2B28),
                                        start = Offset(size.width * 0.382f, 0f),
                                        end = Offset(size.width * 0.382f, size.height),
                                        strokeWidth = 1f
                                    )

                                    val liveStroke = if (activePoints.size > 1) {
                                        SketchStroke(
                                            points = activePoints,
                                            color = strokeColorFor(activeTool, activeColor),
                                            width = strokeWidthFor(activeTool),
                                            tool = activeTool
                                        )
                                    } else null

                                    (strokes + listOfNotNull(liveStroke)).forEach { stroke ->
                                        val path = Path().apply {
                                            stroke.points.forEachIndexed { idx, pt ->
                                                if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                            }
                                        }
                                        val cap = if (stroke.tool.roundCap) StrokeCap.Round else StrokeCap.Square
                                        val join = if (stroke.tool.roundCap) StrokeJoin.Round else StrokeJoin.Bevel
                                        drawPath(
                                            path = path,
                                            color = stroke.color,
                                            style = Stroke(width = stroke.width, cap = cap, join = join)
                                        )
                                        if (stroke.tool.isTexturePass) {
                                            drawPath(
                                                path = path,
                                                color = stroke.color.copy(alpha = stroke.color.alpha * 0.55f),
                                                style = Stroke(width = stroke.width * 1.45f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    OutlinedCard(
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(
                                onClick = {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Select Sketchbook Photo")
                            }
                            if (uploadedImageUri != null) {
                                AsyncImage(
                                    model = uploadedImageUri,
                                    contentDescription = "Uploaded daily composition sketch",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                        }
                    }
                }
            }

            // 4. Observation Note & Submit
            item {
                OutlinedTextField(
                    value = reflectionNotes,
                    onValueChange = { reflectionNotes = it },
                    label = { Text("Spatial observation (optional)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (validationMessage != null) {
                item {
                    Text(
                        text = validationMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                val buttonText = if (state.todayCompositionDone && state.restingBudCount > 0) {
                    "Submit & Open a Resting Bud"
                } else {
                    stringResource(R.string.action_submit_composition)
                }
                Button(
                    onClick = {
                        val hasArtifact = if (useSketchPad) strokes.isNotEmpty() else uploadedImageUri != null
                        if (!hasArtifact) {
                            validationMessage = if (useSketchPad) {
                                "Sketch a few observation lines on the studio canvas before submitting."
                            } else {
                                "Select a photograph of your paper sketch before submitting."
                            }
                        } else {
                            validationMessage = null
                            val elapsed = (900 - remainingSeconds).coerceAtLeast(60)
                            onSubmitComposition(
                                study,
                                elapsed,
                                reflectionNotes,
                                if (useSketchPad) "SKETCH" else "UPLOAD"
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("submit_composition_button")
                ) {
                    Text(buttonText, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (state.justBloomedCelebration) {
        Dialog(onDismissRequest = onDismissCelebration) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowerBudSymbol(bloomProgress = 1f, size = 104.dp, breatheWhenWaiting = false)
                    Text("A Flower Opened", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = state.statusBannerMessage ?: "Your bouquet grows quietly with every 15-minute practice.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onDismissCelebration,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Return to Studio")
                    }
                }
            }
        }
    }
}

@Composable
private fun CompositionModeSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompactModeToggle(
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
        ),
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
