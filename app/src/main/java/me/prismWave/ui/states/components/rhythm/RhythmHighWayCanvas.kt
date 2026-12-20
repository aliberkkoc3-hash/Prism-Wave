package me.prismWave.ui.states.components.rhythm.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.prismSurface
import me.prismWave.ui.states.components.rhythm.model.NoteSplash
import me.prismWave.ui.states.components.rhythm.model.RhythmNote
import me.prismWave.ui.states.components.rhythm.model.RhythmTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun RhythmHighwayCanvas(
    notes: List<RhythmNote>,
    splashes: List<NoteSplash>,
    activeLanes: List<Boolean>,
    feedbackText: String,
    feedbackColor: Color,
    hitSequence: Int,
    bassPulseSequence: Int = 0,
    bassPulseTarget: Float = 1.035f,
    isGlitchMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val entryOffsets = remember { List(4) { Animatable(120f) } }

    LaunchedEffect(Unit) {
        entryOffsets.forEachIndexed { index, anim ->
            delay(index * 75L)
            anim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    var glitchTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isGlitchMode) {
        while (isGlitchMode) {
            glitchTick = System.currentTimeMillis()
            delay(65L)
        }
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(splashes.size) {
        while (splashes.isNotEmpty()) {
            frameTick = System.currentTimeMillis()
            delay(16L)
        }
    }

    val arenaScale = remember { Animatable(1.0f) }
    LaunchedEffect(bassPulseSequence) {
        if (bassPulseSequence > 0) {
            arenaScale.snapTo(bassPulseTarget)
            arenaScale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f)
            )
        }
    }

    val judgeScale = remember { Animatable(0.8f) }
    val judgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(hitSequence) {
        if (hitSequence > 0) {
            judgeScale.snapTo(1.25f)
            judgeAlpha.snapTo(0.88f)
            launch {
                judgeScale.animateTo(1.0f, spring(dampingRatio = 0.5f, stiffness = 800f))
            }
            launch {
                delay(220L)
                judgeAlpha.animateTo(0f, tween(durationMillis = 380))
            }
        }
    }

    val laneScales = (0..3).map { lane ->
        animateFloatAsState(
            targetValue = if (activeLanes.getOrElse(lane) { false }) 1.32f else 1.0f,
            animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f),
            label = "targetScale_$lane"
        ).value
    }
        Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(arenaScale.value)
            .prismSurface(cornerRadius = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val now = if (frameTick > 0L) frameTick else System.currentTimeMillis()
            val rnd = Random(glitchTick / 65L)
            val laneWidth = size.width / 4f
            val hitLineY = size.height * 0.86f

            for (i in 1..3) {
                val x = laneWidth * i
                drawLine(
                    color = Color.White.copy(alpha = 0.08f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val lineJitterY = if (isGlitchMode && rnd.nextFloat() > 0.6f) rnd.nextInt(-5, 6).dp.toPx() else 0f
            drawLine(
                brush = PrismGradient,
                start = Offset(12.dp.toPx(), hitLineY + lineJitterY),
                end = Offset(size.width - 12.dp.toPx(), hitLineY - lineJitterY),
                strokeWidth = 3.dp.toPx()
            )

            for (lane in 0..3) {
                val glitchX = if (isGlitchMode && rnd.nextFloat() > 0.35f) rnd.nextInt(-11, 12).dp.toPx() else 0f
                val glitchY = if (isGlitchMode && rnd.nextFloat() > 0.35f) rnd.nextInt(-14, 15).dp.toPx() else 0f

                val cx = laneWidth * lane + (laneWidth / 2f) + glitchX
                val currentY = hitLineY + entryOffsets[lane].value.dp.toPx() + glitchY
                val color = RhythmTheme.laneColors[lane]
                val isPressed = activeLanes.getOrElse(lane) { false }
                val radius = 22.dp.toPx() * laneScales[lane]

                if (isGlitchMode && rnd.nextFloat() > 0.45f) {
                    drawCircle(
                        color = Color(0xFF0A0A0F),
                        radius = radius * 1.1f,
                        center = Offset(cx + 6.dp.toPx(), currentY - 4.dp.toPx())
                    )
                    drawRect(
                        color = Color(0xFF9D4EDD).copy(alpha = 0.7f),
                        topLeft = Offset(cx - 24.dp.toPx(), currentY - 3.dp.toPx()),
                        size = Size(48.dp.toPx(), 5.dp.toPx())
                    )
                }

                drawCircle(
                    color = color.copy(alpha = if (isPressed) 0.55f else 0.18f),
                    radius = radius,
                    center = Offset(cx, currentY)
                )
                drawCircle(
                    color = if (isPressed) Color.White else color.copy(alpha = 0.65f),
                    radius = radius,
                    center = Offset(cx, currentY),
                    style = Stroke(width = if (isPressed) 3.dp.toPx() else 1.5.dp.toPx())
                )
            }

            splashes.forEach { splash ->
                val elapsed = (now - splash.createdAtMs).coerceAtLeast(0L)
                val t = (elapsed / 340f).coerceIn(0f, 1f)
                if (t < 1f) {
                    val cx = laneWidth * splash.lane + (laneWidth / 2f)
                    val color = RhythmTheme.laneColors[splash.lane]
                    val fade = 1f - t

                    val ringRadius = (24.dp.toPx() + (if (splash.isPerfect) 44.dp.toPx() else 28.dp.toPx()) * t)
                    drawCircle(
                        color = (if (splash.isPerfect) Color.White else color).copy(alpha = fade * 0.75f),
                        radius = ringRadius,
                        center = Offset(cx, hitLineY),
                        style = Stroke(width = (3.5f * fade).dp.toPx())
                    )

                    if (splash.isPerfect) {
                        val particleCount = 8
                        val maxSpread = 52.dp.toPx() * t
                        for (p in 0 until particleCount) {
                            val angle = (2.0 * PI * p / particleCount) + (PI / 8.0)
                            val px = cx + (cos(angle) * maxSpread).toFloat()
                            val py = hitLineY + (sin(angle) * maxSpread).toFloat()
                            val pRadius = (6.5f * fade).dp.toPx()

                            drawCircle(
                                color = color.copy(alpha = fade * 0.9f),
                                radius = pRadius,
                                center = Offset(px, py)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = fade),
                                radius = pRadius * 0.45f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }

            notes.forEach { note ->
                val noteWobble = if (isGlitchMode) {
                    (sin((note.progress * 18f) + note.lane) * 6.dp.toPx())
                } else 0f

                val cx = laneWidth * note.lane + (laneWidth / 2f) + noteWobble
                val cy = hitLineY * note.progress
                val color = RhythmTheme.laneColors[note.lane]

                drawCircle(
                    color = color.copy(alpha = 0.35f),
                    radius = 26.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = color,
                    radius = 18.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 7.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }

        if (judgeAlpha.value > 0.01f) {
            Text(
                text = feedbackText,
                modifier = Modifier
                    .scale(judgeScale.value)
                    .alpha(judgeAlpha.value),
                style = TextStyle(
                    color = feedbackColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    letterSpacing = 1.5.sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        offset = Offset(0f, 4f),
                        blurRadius = 10f
                    )
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
