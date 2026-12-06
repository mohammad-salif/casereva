package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesignDeck
import com.example.ui.theme.BrandCharcoal
import com.example.ui.theme.BrandWhite
import com.example.ui.theme.FredokaDisplayFamily
import com.example.ui.theme.VintageVerdigrisDark
import com.example.ui.theme.VintageVermilionDark
import com.example.ui.theme.territoryAccentColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CasarevaWordmark(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 34.sp,
    casaAlpha: Float = 1f,
    revaAlpha: Float = 1f,
    letterSpacing: TextUnit = (-0.4).sp
) {
    val wordmark = remember(casaAlpha, revaAlpha) {
        buildAnnotatedString {
            withStyle(
                SpanStyle(
                    color = VintageVermilionDark.copy(alpha = casaAlpha.coerceIn(0f, 1f)),
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("casa")
            }
            withStyle(
                SpanStyle(
                    color = VintageVerdigrisDark.copy(alpha = revaAlpha.coerceIn(0f, 1f)),
                    fontWeight = FontWeight.Bold
                )
            ) {
                append("reva")
            }
        }
    }

    Text(
        text = wordmark,
        style = TextStyle(
            fontFamily = FredokaDisplayFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            letterSpacing = letterSpacing,
            textAlign = TextAlign.Center
        ),
        maxLines = 1,
        softWrap = false,
        modifier = modifier.semantics { contentDescription = "CASAREVA" }
    )
}

@Composable
fun CasarevaDarkWordmarkBlock(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    cornerRadius: Dp = if (compact) 12.dp else 16.dp
) {
    Surface(
        color = BrandCharcoal,
        shape = RoundedCornerShape(cornerRadius),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 24.dp,
                vertical = if (compact) 7.dp else 16.dp
            )
        ) {
            CasarevaWordmark(
                fontSize = if (compact) 12.sp else 32.sp,
                letterSpacing = if (compact) (-0.2).sp else (-0.5).sp
            )
        }
    }
}

@Composable
fun CasarevaIntroOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val casaAlpha = remember { Animatable(0f) }
    val revaAlpha = remember { Animatable(0f) }
    val wordmarkScale = remember { Animatable(0.96f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        delay(140)
        launch {
            wordmarkScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
        }
        casaAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        delay(90)
        revaAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
        delay(550)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(BrandCharcoal)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("casareva_intro_overlay")
    ) {
        CasarevaWordmark(
            fontSize = 46.sp,
            casaAlpha = casaAlpha.value,
            revaAlpha = revaAlpha.value,
            letterSpacing = (-0.8).sp,
            modifier = Modifier.graphicsLayer {
                scaleX = wordmarkScale.value
                scaleY = wordmarkScale.value
            }
        )
    }
}

@Composable
fun TerritoryTransitionOverlay(
    deck: DesignDeck,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = territoryAccentColor(deck.id)
    val contentAlpha = remember(deck.id) { Animatable(0f) }
    val lineProgress = remember(deck.id) { Animatable(0f) }
    val exitAlpha = remember(deck.id) { Animatable(1f) }

    LaunchedEffect(deck.id) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        }
        lineProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
        )
        exitAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(BrandCharcoal)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("territory_transition_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val p = lineProgress.value
            val datumAlpha = 0.25f * contentAlpha.value
            val span = (w * 0.68f) * (0.25f + 0.75f * p)
            drawLine(
                color = accent.copy(alpha = datumAlpha),
                start = Offset((w - span) / 2f, h * 0.36f),
                end = Offset((w + span) / 2f, h * 0.36f),
                strokeWidth = 2f
            )
            drawLine(
                color = accent.copy(alpha = datumAlpha),
                start = Offset((w - span) / 2f, h * 0.64f),
                end = Offset((w + span) / 2f, h * 0.64f),
                strokeWidth = 2f
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .graphicsLayer { alpha = contentAlpha.value }
        ) {
            Text(
                text = "Deck 0${deck.id}",
                style = MaterialTheme.typography.labelMedium,
                color = accent
            )
            Text(
                text = deck.title,
                style = MaterialTheme.typography.displayMedium,
                color = BrandWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = deck.territoryName,
                style = MaterialTheme.typography.bodyMedium,
                color = VintageVerdigrisDark,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(136.dp)
                    .height(6.dp)
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(lineProgress.value.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(accent, RoundedCornerShape(4.dp))
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap to jump right in",
                style = MaterialTheme.typography.labelSmall,
                color = BrandWhite.copy(alpha = 0.55f)
            )
        }
    }
}
