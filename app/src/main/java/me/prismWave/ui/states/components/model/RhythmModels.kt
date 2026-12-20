package me.prismWave.ui.states.components.rhythm.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismPurple

data class RhythmNote(
    val id: Long,
    val lane: Int,       // 0: Sol, 1: Aşağı, 2: Yukarı, 3: Sağ
    val progress: Float  // 0f (Üst) -> 1f (Hedef çizgisi)
)

data class NoteSplash(
    val id: Long,
    val lane: Int,
    val isPerfect: Boolean,
    val createdAtMs: Long = System.currentTimeMillis()
)

object RhythmTheme {
    val laneColors = listOf(
        Color(0xFFFF2A85), // Sol: Neon Pembe
        PrismBlue,         // Aşağı: Elektrik Mavisi
        PrismPurple,       // Yukarı: Neon Mor
        Color(0xFF00F5D4)  // Sağ: Turkuaz Neon
    )

    val laneIcons: List<ImageVector> = listOf(
        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
        Icons.Default.KeyboardArrowDown,
        Icons.Default.KeyboardArrowUp,
        Icons.AutoMirrored.Filled.KeyboardArrowRight
    )
}
