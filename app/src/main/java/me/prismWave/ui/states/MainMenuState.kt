package me.prismWave.ui.states

import android.app.Activity
import android.content.ComponentName
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.prismWave.data.FavoritesStorage
import me.prismWave.data.LocalAudioScanner
import me.prismWave.data.TrackDownloader
import me.prismWave.model.Track
import me.prismWave.service.PlaybackService
import me.prismWave.ui.PrismAmbientBackground
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismGradient
import me.prismWave.ui.PrismPurple
import me.prismWave.ui.prismSurface
import me.prismWave.ui.states.components.mainmenu.ExploreMaintenanceView
import me.prismWave.ui.states.components.mainmenu.MiniPlayerBar
import me.prismWave.ui.states.components.mainmenu.TrackCard
import me.prismWave.ui.states.components.rhythm.RhythmGameSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuState(
    initialTracks: List<Track>,
    initialError: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var player by remember { mutableStateOf<Player?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture.addListener({
            val controller = controllerFuture.get()
            player = controller
            isPlaying = controller.isPlaying
        }, MoreExecutors.directExecutor())

        onDispose {
            MediaController.releaseFuture(controllerFuture)
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var localTracks by remember { mutableStateOf(initialTracks) }

    var currentTrack by remember { mutableStateOf<Track?>(null) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(0L) }
    var isSongFinished by remember { mutableStateOf(false) }
    var isRhythmGameOpen by remember { mutableStateOf(false) }

    // Uygulama açıldığında kayıtlı favorileri kalıcı hafızadan yükle
    val savedTracks = remember {
        mutableStateListOf<Track>().apply {
            addAll(FavoritesStorage.loadFavorites(context))
        }
    }

    fun toggleFavorite(track: Track) {
        if (savedTracks.none { it.id == track.id }) {
            savedTracks.add(track)
        } else {
            savedTracks.removeAll { it.id == track.id }
        }
        FavoritesStorage.saveFavorites(context, savedTracks)
    }

    var pendingDeleteTrack by remember { mutableStateOf<Track?>(null) }
    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            pendingDeleteTrack?.let { deleted ->
                localTracks = localTracks.filterNot { it.id == deleted.id }
                savedTracks.removeAll { it.id == deleted.id }
                FavoritesStorage.saveFavorites(context, savedTracks)
                if (currentTrack?.id == deleted.id) {
                    player?.stop()
                    currentTrack = null
                    isPlaying = false
                }
                Toast.makeText(context, "${deleted.title} silindi", Toast.LENGTH_SHORT).show()
            }
        }
        pendingDeleteTrack = null
    }

    fun requestDeleteLocalTrack(track: Track) {
        val pendingIntent = LocalAudioScanner.createDeleteIntent(context, track)
        if (pendingIntent != null) {
            pendingDeleteTrack = track
            deleteLauncher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
        } else {
            localTracks = localTracks.filterNot { it.id == track.id }
            savedTracks.removeAll { it.id == track.id }
            FavoritesStorage.saveFavorites(context, savedTracks)
            if (currentTrack?.id == track.id) {
                player?.stop()
                currentTrack = null
                isPlaying = false
            }
            Toast.makeText(context, "${track.title} silindi", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isPlaying, currentTrack, player) {
        while (true) {
            player?.let { p ->
                isPlaying = p.isPlaying
                currentPositionMs = p.currentPosition
                totalDurationMs = p.duration.coerceAtLeast(0L)
                isSongFinished = (p.playbackState == Player.STATE_ENDED)
            }
            delay(300)
        }
    }

    fun playTrack(track: Track) {
        currentTrack = track
        isSongFinished = false
        val metadata = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .build()

        val mediaItem = MediaItem.Builder()
            .setUri(track.streamUrl)
            .setMediaMetadata(metadata)
            .build()

        player?.let { p ->
            p.setMediaItem(mediaItem)
            p.prepare()
            p.play()
            isPlaying = true
        }
    }

    if (isRhythmGameOpen && currentTrack != null) {
        RhythmGameSheet(
            track = currentTrack!!,
            isSongFinished = isSongFinished,
            onReplay = {
                isSongFinished = false
                player?.seekTo(0L)
                player?.play()
                isPlaying = true
            },
            onNextTrack = {
                val activeList = if (selectedTab == 2 && savedTracks.isNotEmpty()) savedTracks else localTracks
                if (activeList.isNotEmpty()) {
                    val idx = activeList.indexOfFirst { it.id == currentTrack?.id }
                    val nextTrack = activeList[(idx + 1) % activeList.size]
                    playTrack(nextTrack)
                }
            },
            onClose = { isRhythmGameOpen = false }
        )
        return
    }
        PrismAmbientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Prism Wave",
                            style = TextStyle(brush = PrismGradient, fontWeight = FontWeight.ExtraBold, fontSize = 25.sp)
                        )
                    },
                    actions = {
                        if (selectedTab == 0) {
                            IconButton(
                                onClick = { scope.launch { localTracks = LocalAudioScanner.scanDeviceAudio(context) } },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(38.dp)
                                    .prismSurface(cornerRadius = 12.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Yenile", tint = PrismBlue, modifier = Modifier.size(20.dp))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
                )
            },
            bottomBar = {
                Column(modifier = Modifier.navigationBarsPadding().padding(bottom = 8.dp)) {
                    currentTrack?.let { track ->
                        MiniPlayerBar(
                            track = track,
                            isPlaying = isPlaying,
                            currentPositionMs = currentPositionMs,
                            durationMs = totalDurationMs,
                            onTogglePlay = {
                                player?.let { p ->
                                    if (p.isPlaying) { p.pause(); isPlaying = false }
                                    else { p.play(); isPlaying = true }
                                }
                            },
                            onOpenRhythmGame = { isRhythmGameOpen = true }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .prismSurface(cornerRadius = 16.dp)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navItems = listOf(
                            Triple(0, Icons.Default.PhoneAndroid, "Cihazım (${localTracks.size})"),
                            Triple(1, Icons.Default.Explore, "Keşfet"),
                            Triple(2, Icons.Default.Favorite, "Favoriler (${savedTracks.size})")
                        )
                        navItems.forEach { (index, icon, label) ->
                            val selected = selectedTab == index
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedTab = index
                                        if (index == 0) searchQuery = ""
                                    }
                                    .then(
                                        if (selected) Modifier.prismSurface(cornerRadius = 12.dp, isHighlighted = true)
                                        else Modifier
                                    )
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (selected) PrismBlue else Color.White.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                                if (selected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                if (selectedTab == 0) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .prismSurface(cornerRadius = 14.dp),
                        placeholder = {
                            Text(
                                text = "Cihazdaki şarkılarda ara...",
                                color = Color.White.copy(alpha = 0.55f)
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrismPurple) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Temizle", tint = Color.White.copy(alpha = 0.7f))
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = PrismBlue
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }

                when (selectedTab) {
                    0 -> {
                        val filteredLocal = if (searchQuery.isBlank()) localTracks else localTracks.filter {
                            it.title.contains(searchQuery, ignoreCase = true) ||
                            it.artist.contains(searchQuery, ignoreCase = true)
                        }
                        if (filteredLocal.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(initialError ?: "Cihazda şarkı bulunamadı.", color = Color(0xFFB8B8D0))
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(filteredLocal) { track ->
                                    TrackCard(
                                        track = track,
                                        isLocal = true,
                                        isSaved = savedTracks.any { it.id == track.id },
                                        isCurrentlyPlaying = currentTrack?.id == track.id,
                                        onPlay = { playTrack(track) },
                                        onSave = { toggleFavorite(track) },
                                        onDelete = { requestDeleteLocalTrack(track) }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        ExploreMaintenanceView(onGoToDevice = { selectedTab = 0 })
                    }
                    2 -> {
                        if (savedTracks.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Henüz favori parça eklenmedi.", color = Color(0xFFB8B8D0))
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                items(savedTracks) { track ->
                                    TrackCard(
                                        track = track,
                                        isLocal = track.streamUrl.startsWith("content://"),
                                        isSaved = true,
                                        isCurrentlyPlaying = currentTrack?.id == track.id,
                                        onPlay = { playTrack(track) },
                                        onSave = { toggleFavorite(track) },
                                        onDownload = { TrackDownloader.downloadTrack(context, track) },
                                        onDelete = { requestDeleteLocalTrack(track) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}