package com.olive.app.ui.shared

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal object OliveLight {
// Core Olive brand and surface palette used across covers and the private Safe App.
    val OliveGreen = Color(0xFF354E2C)
    val Ink = Color(0xFF253322)
    val Cream = Color(0xFFFAF9F5)
    val Muted = Color(0xFF39492D)
    val Paper = Color.White
    val PaleOlive = Color(0xFFE3EEDB)
    val WarmWhite = Color(0xFFEEF2E8)
    val LightSage = Color(0xFFDBE8D4)
    val SageGreen = Color(0xFFCDE0C3)
    val SoftGray = Color(0xFFD6D9CD)
    val OliveOutline = Color(0xFF5D6952)
    val OliveDivider = Color(0xFF68745F)
    val OliveDarkDivider = Color(0xFF869A7D)
    val OliveError = Color(0xFF7A221E)
    val OliveErrorContainer = Color(0xFFFFE8E5)
    val DarkOlive = Color(0xFF314B28)
    val DarkSageSurface = Color(0xFF40563A)
    val MossGreen = Color(0xFF55622C)
    val OliveBrown = Color(0xFF7A5326)

// Scrollbar track and thumb colors for scrollable lists and grids.
    val ScrollTrack = Color(0x24354E2C)
    val ScrollThumb = Color(0xB3354E2C)

// Olive Fitness cover and nutrition/activity chart palette.
    val FitnessBackground = Cream
    val FitnessSurface = Paper
    val FitnessAccent = OliveGreen
    val FitnessText = Ink
    val FitnessSubtle = Muted
    val FitnessHeroEnd = Color(0xFF425A36)
    val FitnessWarmCard = Color(0xFFF1F3E9)
    val FitnessDarkCard = Color(0xFF263722)
    val FitnessStopRed = Color(0xFF8A453E)
    val DistanceGreen = Color(0xFF426230)
    val BurnedOrange = Color(0xFF8B421B)
    val EatenBrown = Color(0xFF6B5134)
    val ProteinGreen = Color(0xFF45613C)
    val ProteinLime = Color(0xFFA7CA65)
    val CarbohydrateGold = Color(0xFF745611)
    val CarbohydrateBlue = Color(0xFF53BBD8)
    val FatPlum = Color(0xFF784F69)
    val FatPlumLight = Color(0xFFDDA8C9)

// Messaging, friend list, and voice call screen palette.
    val ChatPageBackground = Color(0xFFF8F7F1)
    val ChatIncomingBubble = Color(0xFFF0F2E8)
    val ChatSentBubble = Color(0xFF354E2C)
    val ChatBorder = OliveDivider
    val ChatDangerRed = Color(0xFF92362F)
    val OnlineIndicatorGreen = Color(0xFF5FD68E)
    val SoftCardSurface = Color(0xFFF3F6F0)
    val WarmBannerYellow = Color(0xFFFFF7E1)
    val CallBackground = Color(0xFF172219)
    val CallControlBackground = Color(0xFF2B382D)
    val CallGreen = Color(0xFF4C7B40)
    val CallRed = Color(0xFFA6322E)
    val CameraControlScrim = CallBackground.copy(alpha = .88f)

// Dashboard cards, badges, and private note surfaces.
    val CardTintEnabled = Color(0xFFE7EEE0)
    val CardSoftMint = Color(0xFFF0F4EC)
    val IconBadgeEnabled = Color(0xFFDDE7D6)
    val NotePaperCream = Color(0xFFFFFDF4)
    val IncidentPaper = Color(0xFFF8E7CE)
    val IncidentAccent = Color(0xFF68451F)
    val NoteTagMint = Color(0xFFE7EDE2)
    val NoteMutedSurface = Color(0xFFF5F3EC)

}

internal val LocalOliveDark = staticCompositionLocalOf { false }

internal val OliveGreen = OliveLight.OliveGreen
internal val Ink: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFECEDEE) else OliveLight.Ink
internal val Cream: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.Cream
internal val Muted: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFCDD0D4) else OliveLight.Muted
internal val Paper = OliveLight.Paper
internal val ElevatedPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.Paper
internal val RaisedPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.Paper
internal val PaleOlive: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.PaleOlive
internal val WarmWhite: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.WarmWhite
internal val LightSage: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF303338) else OliveLight.LightSage
internal val SageGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF363A40) else OliveLight.SageGreen
internal val SoftGray: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF4A4E55) else OliveLight.SoftGray
internal val OliveOutline: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFADB1B8) else OliveLight.OliveOutline
internal val OliveDivider: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFA0A5AE) else OliveLight.OliveDivider
internal val OliveDarkDivider = OliveLight.OliveDarkDivider
internal val OliveError: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB4AB) else OliveLight.OliveError
// Used as foreground on camera/call/sent-message dark surfaces. Material errorContainer has its own dark role.
internal val OliveErrorContainer = OliveLight.OliveErrorContainer
internal val DarkOlive: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.DarkOlive
internal val DarkSageSurface = OliveLight.DarkSageSurface
internal val MossGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB0C876) else OliveLight.MossGreen
internal val OliveBrown: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFDCB88F) else OliveLight.OliveBrown
internal val ScrollTrack: Color
    @Composable get() = if (LocalOliveDark.current) Color(0x28EDF1EB) else OliveLight.ScrollTrack
internal val ScrollThumb: Color
    @Composable get() = if (LocalOliveDark.current) Color(0x99ADD499) else OliveLight.ScrollThumb
internal val FitnessBackground: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.FitnessBackground
internal val FitnessSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.FitnessSurface
internal val FitnessAccent: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.FitnessAccent
internal val FitnessText: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFECEDEE) else OliveLight.FitnessText
internal val FitnessSubtle: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFCDD0D4) else OliveLight.FitnessSubtle
internal val FitnessHeroEnd = OliveLight.FitnessHeroEnd
internal val FitnessWarmCard: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.FitnessWarmCard
internal val FitnessDarkCard = OliveLight.FitnessDarkCard
internal val FitnessStopRed = OliveLight.FitnessStopRed
internal val DistanceGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.DistanceGreen
internal val BurnedOrange: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB585) else OliveLight.BurnedOrange
internal val EatenBrown: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF93D5E8) else OliveLight.EatenBrown
internal val ProteinGreen: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFB4D5A1) else OliveLight.ProteinGreen
internal val ProteinLime = OliveLight.ProteinLime
internal val CarbohydrateGold: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFEED88F) else OliveLight.CarbohydrateGold
internal val CarbohydrateBlue = OliveLight.CarbohydrateBlue
internal val FatPlum: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFF0C0DC) else OliveLight.FatPlum
internal val FatPlumLight = OliveLight.FatPlumLight
internal val ChatPageBackground: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF17181A) else OliveLight.ChatPageBackground
internal val ChatIncomingBubble: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.ChatIncomingBubble
internal val ChatSentBubble = OliveLight.ChatSentBubble
internal val ChatBorder: Color
    @Composable get() = OliveDivider
internal val ChatDangerRed: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFFFB4AB) else OliveLight.ChatDangerRed
internal val OnlineIndicatorGreen = OliveLight.OnlineIndicatorGreen
internal val SoftCardSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.SoftCardSurface
internal val WarmBannerYellow: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF2B2D30) else OliveLight.WarmBannerYellow
internal val CallBackground = OliveLight.CallBackground
internal val CallControlBackground = OliveLight.CallControlBackground
internal val CallGreen = OliveLight.CallGreen
internal val CallRed = OliveLight.CallRed
internal val CameraControlScrim = OliveLight.CameraControlScrim
internal val CardTintEnabled: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.CardTintEnabled
internal val CardSoftMint: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF202225) else OliveLight.CardSoftMint
internal val IconBadgeEnabled: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF363A40) else OliveLight.IconBadgeEnabled
internal val NotePaperCream: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF1A2219) else OliveLight.NotePaperCream
internal val IncidentPaper: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF2B2D30) else OliveLight.IncidentPaper
internal val IncidentAccent: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFFF2CA93) else OliveLight.IncidentAccent
internal val NoteTagMint: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.NoteTagMint
internal val NoteMutedSurface: Color
    @Composable get() = if (LocalOliveDark.current) Color(0xFF272A2E) else OliveLight.NoteMutedSurface
