package me.prismWave.ui.states.components.rhythm.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import me.prismWave.ui.states.components.rhythm.model.RhythmTheme

@Composable
fun RhythmControlPad(
    activeLanes: List<Boolean>,
    onLanePressChange: (lane: Int, isPressed: Boolean) -> Unit,
    onLaneTap: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        for (lane in 0..3) {
            val color = RhythmTheme.laneColors[lane]
            val isPressed = activeLanes.getOrElse(lane) { false }

            val scale by animateFloatAsState(
                targetValue = if (isPressed) 1.13f else 1.0f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
                label = "padScale_$lane"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(70.dp)
                    .scale(scale)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isPressed) color.copy(alpha = 0.35f) else Color(0xFF141420))
                    .border(if (isPressed) 3.dp else 2.dp, if (isPressed) Color.White else color, RoundedCornerShape(16.dp))
                    .pointerInput(lane) {
                        detectTapGestures(
                            onPress = {
                                onLanePressChange(lane, true)
                                onLaneTap(lane)
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    onLanePressChange(lane, false)
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = RhythmTheme.laneIcons[lane],
                    contentDescription = null,
                    tint = if (isPressed) Color.White else color,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
    }
}
