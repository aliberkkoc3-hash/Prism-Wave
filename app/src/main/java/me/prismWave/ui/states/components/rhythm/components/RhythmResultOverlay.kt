package me.prismWave.ui.states.components.rhythm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun RhythmResultOverlay(
    trackTitle: String,
    score: Int,
    maxCombo: Int,
    perfectCount: Int,
    goodCount: Int,
    missCount: Int,
    onReplay: () -> Unit,
    onNextTrack: () -> Unit,
    onExit: () -> Unit
) {
    val totalNotes = (perfectCount + goodCount + missCount).coerceAtLeast(1)
    val accuracy = ((perfectCount * 100f + goodCount * 60f) / (totalNotes * 100f) * 100f).toInt().coerceIn(0, 100)

    val (rank, rankColor) = when {
        accuracy >= 92 -> "S" to Color(0xFF00F5D4)
        accuracy >= 80 -> "A" to PrismBlue
        accuracy >= 65 -> "B" to PrismPurple
        else -> "C" to Color(0xFFFF5A79)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070C).copy(alpha = 0.85f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .prismSurface(cornerRadius = 24.dp, isHighlighted = true)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PERFORMANS SONUCU",
                color = PrismBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = trackTitle,
                style = TextStyle(brush = PrismGradient, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Harf Notu Rozeti (S / A / B / C)
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .background(Color(0xFF1A1929), RoundedCornerShape(22.dp))
                    .border(2.dp, rankColor, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rank,
                    color = rankColor,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "TOPLAM SKOR: $score",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "İsabet: %$accuracy  •  Max Kombo: x$maxCombo",
                color = Color(0xFFB8B8D0),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // İstatistik Satırları
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF141420), RoundedCornerShape(14.dp))
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatColumn("MÜKEMMEL", perfectCount.toString(), PrismBlue)
                StatColumn("İYİ", goodCount.toString(), PrismPurple)
                StatColumn("KAÇIRILAN", missCount.toString(), Color(0xFFFF5A79))
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Butonlar: Tekrar Oyna & Sonraki Şarkı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1D1D2B))
                        .border(1.dp, PrismPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .clickable { onReplay() }
                        .padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tekrar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier
                        .weight(1.3f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PrismGradient)
                        .clickable { onNextTrack() }
                        .padding(vertical = 13.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sonraki Şarkı", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Listeye Dön",
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onExit() }
                    .padding(vertical = 6.dp, horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = Color(0xFF9E9EB8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}
