package me.prismWave.ui.states

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.prismWave.data.LocalAudioScanner
import me.prismWave.model.Track
import me.prismWave.ui.PrismAmbientBackground
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.PrismPurple
import me.prismWave.ui.prismSurface
import me.prismWave.ui.states.components.loading.PrismPulseLogo

@Composable
fun LoadingState(
    onFinished: (initialTracks: List<Track>, error: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var statusText by remember { mutableStateOf("Prism Wave başlatılıyor...") }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    fun startScanning() {
        scope.launch {
            statusText = "Cihazdaki müzikler taranıyor..."
            val tracks = LocalAudioScanner.scanDeviceAudio(context)
            statusText = "${tracks.size} parça hazır!"
            delay(500)
            val error = if (tracks.isEmpty()) "Cihazda MP3/M4A dosyası bulunamadı." else null
            onFinished(tracks, error)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) startScanning()
        else onFinished(emptyList(), "Depolama izni verilmedi. Keşfet sekmesini kullanabilirsin.")
    }

    LaunchedEffect(Unit) {
        delay(400)
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            audioPermission
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) startScanning()
        else {
            statusText = "Depolama izni bekleniyor..."
            permissionLauncher.launch(audioPermission)
        }
    }

    PrismAmbientBackground {
        // Merkezdeki Obsidyen Yükleme Paneli
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .prismSurface(cornerRadius = 20.dp, isHighlighted = true)
                .padding(horizontal = 36.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PrismPulseLogo()

            Spacer(modifier = Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Prism Wave",
                    style = TextStyle(
                        brush = PrismGradient,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(Color(0xFF1D1D2B), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "v1.0.0",
                        color = PrismBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = statusText,
                color = Color(0xFFB8B8D0),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(170.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = PrismPurple,
                trackColor = Color(0xFF252536)
            )
        }

        // En Altta Stüdyo İmzası
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "⚠ Powered By Prism Crew ✅",
                style = TextStyle(
                    brush = PrismGradient,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = 0.8.sp
                )
            )
        }
    }
}
