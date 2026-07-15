@file:Suppress("FunctionNaming", "MagicNumber", "NoTrailingSpaces")

package com.envelope.core.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import com.envelope.core.ui.theme.EnvelopeTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun AmountText(
    amountPaise: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = EnvelopeTheme.typography.amountRow,
    color: Color = EnvelopeTheme.colors.textPrimary,
    textAlign: TextAlign = TextAlign.End
) {
    val (integerPart, decimalPart) = formatPaise(amountPaise)
    val baseSize = style.fontSize
    
    val annotatedString = buildAnnotatedString {
        append(integerPart)
        withStyle(style = SpanStyle(fontSize = baseSize * 0.65f)) {
            append(decimalPart)
        }
    }
    
    Text(
        text = annotatedString,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign
    )
}

@Composable
fun AmountText(
    amount: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = EnvelopeTheme.typography.amountRow,
    color: Color = EnvelopeTheme.colors.textPrimary,
    textAlign: TextAlign = TextAlign.End
) {
    // Round to nearest paise to prevent floating-point precision issues
    val amountPaise = Math.round(amount * 100.0)
    AmountText(
        amountPaise = amountPaise,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign
    )
}

private fun formatPaise(paise: Long): Pair<String, String> {
    val isNegative = paise < 0
    val absolutePaise = Math.abs(paise)
    val rupees = absolutePaise / 100
    val cents = absolutePaise % 100
    
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ','
    }
    // Indian formatting pattern (lakhs, crores)
    val formatter = DecimalFormat("#,##,##0", symbols)
    val formattedRupees = formatter.format(rupees)
    
    val prefix = if (isNegative) "-₹" else "₹"
    val integerPart = "$prefix$formattedRupees."
    val decimalPart = String.format(Locale.US, "%02d", cents)
    return Pair(integerPart, decimalPart)
}
