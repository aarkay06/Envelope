@file:Suppress("MagicNumber", "LongParameterList")

package com.envelope.core.ui.theme

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Semantic base colors
val LedgerGreen = Color(0xFF1F6F54)
val LedgerGreenTintLight = Color(0xFFE4F0EA)
val LedgerGreenTintDark = Color(0xFF173F32)

val SealAmber = Color(0xFFC99A3D)
val SealAmberTintLight = Color(0xFFF7EDD6)
val SealAmberTintDark = Color(0xFF3A2F16)

val RustRed = Color(0xFFC1503F)
val RustRedTintLight = Color(0xFFF8E5E1)
val RustRedTintDark = Color(0xFF3A1E19)

// Base surface / text colors
val Ink950 = Color(0xFF101014)
val Ink900 = Color(0xFF18181D)
val Ink800 = Color(0xFF212127)
val Ink700 = Color(0xFF2C2C33)

val Paper50 = Color(0xFFF7F4EC)
val Paper0 = Color(0xFFFFFDF8)
val Paper100 = Color(0xFFEFEAE0)

val InkTextDark = Color(0xFFF4F2ED)
val InkTextLight = Color(0xFF1B1B1F)

val InkTextMutedDark = Color(0xFF8D8D96)
val InkTextMutedLight = Color(0xFF8B8A82)

// Category Identity colors
val CatClay = Color(0xFFB8734A)
val CatIndigo = Color(0xFF5468C4)
val CatBerry = Color(0xFFA9528F)
val CatSlate = Color(0xFF3E8291)
val CatViolet = Color(0xFF7A5FB0)
val CatBlue = Color(0xFF4C6FBF)
val CatStone = Color(0xFF8A8578)

@Stable
class EnvelopeColors(
    val isLight: Boolean,
    val ledger: Color,
    val ledgerTint: Color,
    val seal: Color,
    val sealTint: Color,
    val rust: Color,
    val rustTint: Color,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val divider: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val catClay: Color,
    val catIndigo: Color,
    val catBerry: Color,
    val catSlate: Color,
    val catViolet: Color,
    val catBlue: Color,
    val catStone: Color
) {
    fun copy(
        isLight: Boolean = this.isLight,
        ledger: Color = this.ledger,
        ledgerTint: Color = this.ledgerTint,
        seal: Color = this.seal,
        sealTint: Color = this.sealTint,
        rust: Color = this.rust,
        rustTint: Color = this.rustTint,
        background: Color = this.background,
        surface: Color = this.surface,
        surfaceElevated: Color = this.surfaceElevated,
        divider: Color = this.divider,
        textPrimary: Color = this.textPrimary,
        textMuted: Color = this.textMuted,
        catClay: Color = this.catClay,
        catIndigo: Color = this.catIndigo,
        catBerry: Color = this.catBerry,
        catSlate: Color = this.catSlate,
        catViolet: Color = this.catViolet,
        catBlue: Color = this.catBlue,
        catStone: Color = this.catStone
    ): EnvelopeColors = EnvelopeColors(
        isLight = isLight,
        ledger = ledger,
        ledgerTint = ledgerTint,
        seal = seal,
        sealTint = sealTint,
        rust = rust,
        rustTint = rustTint,
        background = background,
        surface = surface,
        surfaceElevated = surfaceElevated,
        divider = divider,
        textPrimary = textPrimary,
        textMuted = textMuted,
        catClay = catClay,
        catIndigo = catIndigo,
        catBerry = catBerry,
        catSlate = catSlate,
        catViolet = catViolet,
        catBlue = catBlue,
        catStone = catStone
    )
}

val LightEnvelopeColors = EnvelopeColors(
    isLight = true,
    ledger = LedgerGreen,
    ledgerTint = LedgerGreenTintLight,
    seal = SealAmber,
    sealTint = SealAmberTintLight,
    rust = RustRed,
    rustTint = RustRedTintLight,
    background = Paper50,
    surface = Paper0,
    surfaceElevated = Paper0,
    divider = Paper100,
    textPrimary = InkTextLight,
    textMuted = InkTextMutedLight,
    catClay = CatClay,
    catIndigo = CatIndigo,
    catBerry = CatBerry,
    catSlate = CatSlate,
    catViolet = CatViolet,
    catBlue = CatBlue,
    catStone = CatStone
)

val DarkEnvelopeColors = EnvelopeColors(
    isLight = false,
    ledger = LedgerGreen,
    ledgerTint = LedgerGreenTintDark,
    seal = SealAmber,
    sealTint = SealAmberTintDark,
    rust = RustRed,
    rustTint = RustRedTintDark,
    background = Ink950,
    surface = Ink900,
    surfaceElevated = Ink800,
    divider = Ink700,
    textPrimary = InkTextDark,
    textMuted = InkTextMutedDark,
    catClay = CatClay,
    catIndigo = CatIndigo,
    catBerry = CatBerry,
    catSlate = CatSlate,
    catViolet = CatViolet,
    catBlue = CatBlue,
    catStone = CatStone
)

val LocalEnvelopeColors = staticCompositionLocalOf { LightEnvelopeColors }
