package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// CASAREVA Vintage Two-Color Brand System
// Brand Color 1: Vintage Vermilion (energetic burnt terracotta-red for primary actions, streaks, energy)
// Brand Color 2: Vintage Verdigris (rich mid-century pine-teal for XP, completions, botanical growth)
// Paired cleanly with Pure Crisp White in Light Theme and Deep Vintage Ink in Dark Theme.

val VintageVermilion = Color(0xFFD6492A)
val VintageVermilionDark = Color(0xFFF06A4B)
val VintageVermilionSoft = Color(0xFFFCEBE6)

val VintageVerdigris = Color(0xFF1B7A6E)
val VintageVerdigrisDark = Color(0xFF39B5A4)
val VintageVerdigrisSoft = Color(0xFFE3F4F1)

// Light Theme Surfaces (White-first)
val PureWhiteCanvas = Color(0xFFFFFFFF)
val PureWhiteCard = Color(0xFFFFFFFF)
val SoftPaperContainer = Color(0xFFF6F4EF)
val VintageBorderLight = Color(0xFFE2DDD3)
val DeepInk = Color(0xFF1F1C19)
val MutedInk = Color(0xFF6A625A)

// Dark Theme Surfaces (Same two vintage brand colors on deep charcoal-espresso)
val DarkInkCanvas = Color(0xFF141312)
val DarkCardSurface = Color(0xFF1F1D1B)
val DarkElevatedContainer = Color(0xFF292623)
val DarkBorder = Color(0xFF3A3530)
val DarkIvoryText = Color(0xFFF7F4EE)
val DarkMutedText = Color(0xFFA9A197)

// Wordmark & Legacy Semantic Tokens mapped cleanly to our Vintage Two-Color Palette
val BrandCharcoal = DarkInkCanvas
val BrandCharcoalElevated = DarkCardSurface
val BrandWhite = Color(0xFFFDFBF7)
val BrandSoftBlue = VintageVerdigrisDark // 'reva' accent on dark wordmark

val CasarevaCobalt = VintageVermilion
val CasarevaCobaltSoft = VintageVermilionSoft
val CasarevaMagenta = VintageVermilion
val CasarevaMagentaSoft = VintageVermilionSoft
val CasarevaBlue = VintageVerdigris
val CasarevaBlueSoft = VintageVerdigrisSoft
val CasarevaMarigold = VintageVermilion
val CasarevaMarigoldSoft = VintageVermilionSoft

val LimestonePaper = Color(0xFFFAF7F1)
val WarmCardSurface = PureWhiteCard
val WarmParchment = SoftPaperContainer
val SandstoneBorder = VintageBorderLight
val CharcoalInk = DeepInk
val MutedGraphite = MutedInk
val WarmPaperInk = Color(0xFFFFFFFF)

val TerracottaPrimary = VintageVermilion
val SageBotanical = VintageVerdigris
val SageBotanicalSoft = VintageVerdigrisSoft
val WarmOchre = VintageVermilion
val RestingBudTint = Color(0xFF9F968C)
val SoftClay = VintageVermilionSoft

val ObsidianDraft = DarkInkCanvas
val BasaltSurface = DarkCardSurface
val SlateCard = DarkElevatedContainer
val WarmIvoryText = DarkIvoryText
val WarmStoneSubtle = DarkMutedText

// Expeditions use deep vintage ink + warm vermilion/verdigris contrast
val ExpeditionObsidian = Color(0xFF1B1917)
val ExpeditionSurface = Color(0xFF25221F)
val ExpeditionGold = VintageVermilionDark
val ExpeditionGoldSoft = VintageVermilionSoft

// Keep all 7 territories anchored cleanly in our two vintage brand colors
fun territoryAccentColor(deckId: Int): Color = when (deckId % 2) {
    1 -> VintageVermilion
    else -> VintageVerdigris
}
