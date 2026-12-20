package me.prismWave.ui.states.components.mainmenu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.prismWave.model.Track
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.PrismPurple
import me.prismWave.ui.prismSurface

@Composable
fun TrackCard(
    track: Track,
    isLocal: Boolean,
    isSaved: Boolean,
    isCurrentlyPlaying: Boolean = false,
    onPlay: () -> Unit,
    onSave: () -> Unit,
    onDownload: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .prismSurface(cornerRadius = 14.dp, isHighlighted = isCurrentlyPlaying)
            .clickable { onPlay() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(36.dp)
                .background(
                    if (isCurrentlyPlaying) PrismGradient else SolidColor(Color.White.copy(alpha = 0.15f)),
                    RoundedCornerShape(4.dp)
                )
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color(0xFF1D1D2B), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isCurrentlyPlaying -> Icons.Default.Equalizer
                    isLocal -> Icons.Default.MusicNote
                    else -> Icons.Default.GraphicEq
                },
                contentDescription = null,
                tint = if (isCurrentlyPlaying) PrismBlue else PrismPurple
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                fontWeight = if (isCurrentlyPlaying) FontWeight.ExtraBold else FontWeight.SemiBold,
                fontSize = 15.sp,
                color = if (isCurrentlyPlaying) PrismBlue else Color.White,
                maxLines = 1
            )
            Text(
                text = if (isCurrentlyPlaying) "Şu an çalıyor • ${track.artist}" else "${track.artist} • ${track.duration}",
                color = Color(0xFF9E9EB8),
                fontSize = 12.sp,
                maxLines = 1
            )
        }
        if (isLocal) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Cihazdan Sil", tint = Color(0xFFFF5A79))
            }
        } else {
            IconButton(onClick = onDownload) {
                Icon(Icons.Default.Download, contentDescription = "MP3 İndir", tint = PrismBlue)
            }
        }
        IconButton(onClick = onSave) {
            Icon(
                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorilere Ekle",
                tint = if (isSaved) PrismPurple else Color.White.copy(alpha = 0.7f)
            )
        }
    }
}
