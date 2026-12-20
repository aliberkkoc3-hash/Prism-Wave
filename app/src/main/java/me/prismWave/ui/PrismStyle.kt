package me.prismWave.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Özgün PrismWave Obsidyen & Akustik Yüzey Modifikatörü
fun Modifier.prismSurface(
    cornerRadius: Dp = 14.dp,
    isHighlighted: Boolean = false
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = if (isHighlighted) Color(0xFF1A1929) else Color(0xFF11111A)
    val borderBrush = if (isHighlighted) {
        PrismGradient
    } else {
        Brush.horizontalGradient(
            listOf(
                PrismPurple.copy(alpha = 0.25f),
                PrismBlue.copy(alpha = 0.15f)
            )
        )
    }

    this
        .clip(shape)
        .background(surfaceColor)
        .border(width = if (isHighlighted) 1.5.dp else 1.dp, brush = borderBrush, shape = shape)
}

// Hareketli Kare Grid + Derin Akustik Arka Plan
@Composable
fun PrismAmbientBackground(content: @Composable BoxScope.() -> Unit) {
    val gridSizeDp = 38.dp
    val infiniteTransition = rememberInfiniteTransition(label = "gridScroll")
    val gridProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gridOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF08080D))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // 1. Üstten süzülen derin prizma ışığı
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PrismPurple.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(size.width * 0.2f, size.height * 0.12f),
                    radius = size.width * 0.7f
                ),
                center = Offset(size.width * 0.2f, size.height * 0.12f),
                radius = size.width * 0.7f
            )

            // 2. Alttan süzülen elektrik mavisi ışığı
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PrismBlue.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.85f),
                    radius = size.width * 0.75f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.85f),
                radius = size.width * 0.75f
            )

            // 3. Hareketli Kare Grid
            val step = gridSizeDp.toPx()
            val shift = step * gridProgress
            val lineColor = Color.White.copy(alpha = 0.05f)

            var x = -step + shift
            while (x < size.width + step) {
                drawLine(
                    color = lineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                x += step
            }

            var y = -step + shift
            while (y < size.height + step) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += step
            }
        }
        content()
    }
}
