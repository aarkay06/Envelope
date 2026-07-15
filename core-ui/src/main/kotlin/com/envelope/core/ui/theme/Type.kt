@file:Suppress("MagicNumber", "LongParameterList")

package com.envelope.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.envelope.core.ui.R

// Downloadable Google Fonts configuration
val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val FrauncesFont = GoogleFont("Fraunces")
val InterFont = GoogleFont("Inter")
val IbmPlexMonoFont = GoogleFont("IBM Plex Mono")

val FrauncesFontFamily = FontFamily(
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.Normal), // 400
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.Medium), // 500
    Font(googleFont = FrauncesFont, fontProvider = fontProvider, weight = FontWeight.SemiBold) // 600
)

val InterFontFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = fontProvider, weight = FontWeight.Normal), // 400
    Font(googleFont = InterFont, fontProvider = fontProvider, weight = FontWeight.Medium), // 500
    Font(googleFont = InterFont, fontProvider = fontProvider, weight = FontWeight.SemiBold) // 600
)

val IbmPlexMonoFontFamily = FontFamily(
    Font(googleFont = IbmPlexMonoFont, fontProvider = fontProvider, weight = FontWeight.Normal), // 400
    Font(googleFont = IbmPlexMonoFont, fontProvider = fontProvider, weight = FontWeight.Medium), // 500
    Font(googleFont = IbmPlexMonoFont, fontProvider = fontProvider, weight = FontWeight.SemiBold) // 600
)

@Immutable
class EnvelopeTypography(
    val displayHero: TextStyle,
    val displaySection: TextStyle,
    val heading: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val caption: TextStyle,
    val amountLg: TextStyle,
    val amountRow: TextStyle
)

val DefaultEnvelopeTypography = EnvelopeTypography(
    displayHero = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 44.sp
    ),
    displaySection = TextStyle(
        fontFamily = FrauncesFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp
    ),
    heading = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    body = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp
    ),
    bodyStrong = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    ),
    caption = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    amountLg = TextStyle(
        fontFamily = IbmPlexMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp
    ),
    amountRow = TextStyle(
        fontFamily = IbmPlexMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    )
)

val LocalEnvelopeTypography = staticCompositionLocalOf { DefaultEnvelopeTypography }
