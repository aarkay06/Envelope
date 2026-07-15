@file:Suppress("FunctionNaming", "MagicNumber", "NoTrailingSpaces")

package com.envelope.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.envelope.core.ui.theme.EnvelopeTheme

@Composable
fun AnimatedBalanceCounter(
    targetAmountPaise: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = EnvelopeTheme.typography.amountLg,
    color: Color = EnvelopeTheme.colors.textPrimary,
    textAlign: TextAlign = TextAlign.End
) {
    val animatedAmountFloat by animateFloatAsState(
        targetValue = targetAmountPaise.toFloat(),
        animationSpec = tween(
            durationMillis = 350,
            easing = FastOutSlowInEasing
        ),
        label = "BalanceCounterAnimation"
    )
    
    AmountText(
        amountPaise = animatedAmountFloat.toLong(),
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign
    )
}

@Composable
fun AnimatedBalanceCounter(
    targetAmount: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = EnvelopeTheme.typography.amountLg,
    color: Color = EnvelopeTheme.colors.textPrimary,
    textAlign: TextAlign = TextAlign.End
) {
    val targetAmountPaise = Math.round(targetAmount * 100.0)
    AnimatedBalanceCounter(
        targetAmountPaise = targetAmountPaise,
        modifier = modifier,
        style = style,
        color = color,
        textAlign = textAlign
    )
}
