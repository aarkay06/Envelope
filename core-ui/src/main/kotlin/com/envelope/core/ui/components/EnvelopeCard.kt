@file:Suppress(
    "FunctionNaming",
    "MagicNumber",
    "LongParameterList",
    "LongMethod",
    "NoTrailingSpaces",
    "MatchingDeclarationName"
)

package com.envelope.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.envelope.core.ui.theme.EnvelopeTheme

class EnvelopeCardShape(private val cutSize: Dp = 8.dp) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val cutPx = with(density) { cutSize.toPx() }
        val path = Path().apply {
            moveTo(cutPx, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            lineTo(0f, cutPx)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun EnvelopeCard(
    categoryName: String,
    categoryColor: Color,
    spentPaise: Long,
    limitPaise: Long,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Category,
    onClick: (() -> Unit)? = null
) {
    val colors = EnvelopeTheme.colors
    val isLight = colors.isLight
    
    val remainingPaise = limitPaise - spentPaise
    val isOverspent = remainingPaise < 0
    val spentRatio = if (limitPaise > 0) spentPaise.toFloat() / limitPaise.toFloat() else 0f
    
    // Choose fill color based on rules
    val fillColor = when {
        isOverspent -> colors.rust
        spentRatio > 0.85f -> colors.seal
        else -> categoryColor
    }
    
    val flapColor = if (isLight) Color(0xFFE5DFD3) else colors.divider
    val cutSize = 8.dp
    val shape = EnvelopeCardShape(cutSize)

    val cardModifier = modifier
        .clip(shape)
        .background(colors.surface)
        .border(1.dp, colors.divider, shape)
        .then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        )

    Box(modifier = cardModifier) {
        // Draw the visual folded flap at the top-left corner
        Canvas(modifier = Modifier.size(cutSize)) {
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, size.height)
                lineTo(size.width, 0f)
                close()
            }
            drawPath(path, color = flapColor)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row: Category name + Avatar Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = categoryName,
                    style = EnvelopeTheme.typography.heading,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                
                // Icon Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(categoryColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "$categoryName category icon",
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Liquid level flat progress bar
            val progressVal = if (isOverspent) 1f else spentRatio.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(categoryColor.copy(alpha = 0.15f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressVal)
                        .height(8.dp)
                        .background(fillColor)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer Row: remaining balance (monospace AmountText) + info
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (isOverspent) {
                        Text(
                            text = "Overspent",
                            style = EnvelopeTheme.typography.caption,
                            color = colors.rust
                        )
                        AmountText(
                            amountPaise = -remainingPaise,
                            style = EnvelopeTheme.typography.amountLg,
                            color = colors.rust,
                            textAlign = TextAlign.Start
                        )
                    } else {
                        Text(
                            text = "Remaining balance",
                            style = EnvelopeTheme.typography.caption,
                            color = colors.textMuted
                        )
                        AmountText(
                            amountPaise = remainingPaise,
                            style = EnvelopeTheme.typography.amountLg,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Start
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Limit",
                        style = EnvelopeTheme.typography.caption,
                        color = colors.textMuted
                    )
                    AmountText(
                        amountPaise = limitPaise,
                        style = EnvelopeTheme.typography.amountRow,
                        color = colors.textMuted,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
