package me.prismWave.ui.states.components.rhythm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.prismSurface

@Composable
fun RhythmTopBar(
    trackTitle: String,
    score: Int,
    combo: Int,
    bpm: Int,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .prismSurface(cornerRadius = 16.dp, isHighlighted = true)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = trackTitle,
                style = TextStyle(brush = PrismGradient, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
                maxLines = 1
            )
            Text(
                text = "SKOR: $score  •  KOMBO: x$combo",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }

        // Canlı BPM Rozeti
        Box(
            modifier = Modifier
                .padding(end = 8.dp)
                .background(Color(0xFF1D1D2B), RoundedCornerShape(8.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp)
        ) {
            Text(
                text = "$bpm BPM",
                color = PrismBlue,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(36.dp)
                .background(Color(0xFF1D1D2B), CircleShape)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Oyundan Çık", tint = Color.White)
        }
    }
}
