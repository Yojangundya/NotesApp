package com.example.capacenotes.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun TexturedBackground(
    modifier: Modifier = Modifier,
    baseColor: Color = MaterialTheme.colorScheme.background,
    showAmbientGlow: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    val tertiaryGlow = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.05f)
    val dotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (showAmbientGlow) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.06f),
                        radius = size.width * 0.85f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(tertiaryGlow, Color.Transparent),
                        center = Offset(size.width * 0.08f, size.height * 0.88f),
                        radius = size.width * 0.75f
                    )
                )
            }

            val spacingPx = 22.dp.toPx()
            val radiusPx = 1.05.dp.toPx()
            var y = spacingPx * 0.6f
            while (y < size.height) {
                var x = spacingPx * 0.6f
                while (x < size.width) {
                    drawCircle(
                        color = dotColor,
                        radius = radiusPx,
                        center = Offset(x, y)
                    )
                    x += spacingPx
                }
                y += spacingPx
            }
        }
        content()
    }
}
