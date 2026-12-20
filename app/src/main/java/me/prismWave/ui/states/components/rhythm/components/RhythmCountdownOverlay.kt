package me.prismWave.ui.states.components.rhythm.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.PrismPurple
import me.prismWave.ui.prismSurface

@Composable
fun RhythmCountdownOverlay(
    countdownText: String?
) {
    if (countdownText == null) return

    val scale by animateFloatAsState(
        targetValue = 1.15f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 700f),
        label = "countdownScale"
    )

    val badgeColor = when (countdownText) {
        "3" -> Color(0xFFFF2A85)
        "2" -> PrismPurple
        "1" -> PrismBlue
        else -> Color(0xFF00F5D4)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070C).copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .prismSurface(cornerRadius = 24.dp, isHighlighted = true)
                .padding(horizontal = 36.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (countdownText == "BAŞLA!") {
                Text(
                    text = countdownText,
                    style = TextStyle(
                        brush = PrismGradient,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        letterSpacing = 2.sp
                    )
                )
            } else {
                Text(
                    text = countdownText,
                    color = badgeColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 56.sp
                )
            }
        }
    }
}
