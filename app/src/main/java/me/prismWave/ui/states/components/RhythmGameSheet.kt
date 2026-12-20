package me.prismWave.ui.states.components.rhythm

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import me.prismWave.backend.engine.BPMController
import me.prismWave.backend.engine.RhythmEventEngine
import me.prismWave.model.Track
import me.prismWave.service.PlaybackService
import me.prismWave.ui.PrismAmbientBackground
import me.prismWave.ui.PrismBlue
import me.prismWave.ui.PrismPurple
import me.prismWave.ui.states.components.rhythm.components.RhythmControlPad
import me.prismWave.ui.states.components.rhythm.components.RhythmCountdownOverlay
import me.prismWave.ui.states.components.rhythm.components.RhythmHighwayCanvas
import me.prismWave.ui.states.components.rhythm.components.RhythmResultOverlay
import me.prismWave.ui.states.components.rhythm.components.RhythmTopBar
import me.prismWave.ui.states.components.rhythm.engine.AudioBeatEngine
import me.prismWave.ui.states.components.rhythm.model.NoteSplash
import me.prismWave.ui.states.components.rhythm.model.RhythmNote
import kotlin.math.abs

@Composable
fun RhythmGameSheet(
    track: Track,
    isSongFinished: Boolean,
    onReplay: () -> Unit,
    onNextTrack: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var maxCombo by remember { mutableIntStateOf(0) }
    var perfectCount by remember { mutableIntStateOf(0) }
    var goodCount by remember { mutableIntStateOf(0) }
    var missCount by remember { mutableIntStateOf(0) }

    var feedbackText by remember { mutableStateOf("") }
    var feedbackColor by remember { mutableStateOf(PrismBlue) }
    var hitSequence by remember { mutableIntStateOf(0) }

    val eventEngine = remember { RhythmEventEngine() }
    var bassPulseSequence by remember { mutableIntStateOf(0) }
    var bassPulseTarget by remember { mutableFloatStateOf(1.035f) }

    var countdownText by remember { mutableStateOf<String?>("3") }
    var isGameStarted by remember { mutableStateOf(false) }
    var replayTrigger by remember { mutableIntStateOf(0) }

    val bpmController = remember { BPMController() }
    var currentBpm by remember { mutableIntStateOf(120) }

    val notes = remember { mutableStateListOf<RhythmNote>() }
    val splashes = remember { mutableStateListOf<NoteSplash>() }
    var noteIdCounter by remember { mutableLongStateOf(0L) }

    val activeLanes = remember { mutableStateListOf(false, false, false, false) }
    val clickTone = remember {
        try { ToneGenerator(AudioManager.STREAM_MUSIC, 85) } catch (_: Exception) { null }
    }
    DisposableEffect(Unit) { onDispose { clickTone?.release() } }

    var hasAudioPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasAudioPerm = granted }

    LaunchedEffect(Unit) {
        if (!hasAudioPerm) {
            permLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(hasAudioPerm, track.id, isSongFinished) {
        if (isSongFinished) {
            onDispose { }
        } else {
            bpmController.reset()
            currentBpm = 120
            val engine = if (hasAudioPerm) {
                AudioBeatEngine(PlaybackService.currentAudioSessionId) { lane, intensity ->
                    if (lane == 0 || lane == 1) {
                        currentBpm = bpmController.registerBeat()
                    }
                    if (isGameStarted) {
                        val bumpScale = eventEngine.evaluateBeat(lane, intensity)
                        if (bumpScale > 1.0f) {
                            bassPulseTarget = bumpScale
                            bassPulseSequence += 1
                        }
                        noteIdCounter += 1
                        notes.add(RhythmNote(id = noteIdCounter, lane = lane, progress = 0f))
                    }
                }.apply { start() }
            } else null

            onDispose { engine?.release() }
        }
    }

    LaunchedEffect(track.id, replayTrigger) {
        score = 0
        combo = 0
        maxCombo = 0
        perfectCount = 0
        goodCount = 0
        missCount = 0
        isGameStarted = false
        notes.clear()
        splashes.clear()

        val steps = listOf("3", "2", "1", "BAŞLA!")
        for (step in steps) {
            countdownText = step
            val beatDelay = bpmController.beatIntervalMs
            if (step == "BAŞLA!") {
                clickTone?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                isGameStarted = true
                delay((beatDelay * 0.75f).toLong())
            } else {
                clickTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
                delay(beatDelay)
            }
        }
        countdownText = null
    }
        LaunchedEffect(isGameStarted, isSongFinished) {
        while (true) {
            delay(16L)
            if (!isGameStarted || isSongFinished) continue

            val now = System.currentTimeMillis()
            // Süresi dolan NoteSplash efektlerini temizle
            splashes.removeAll { (now - it.createdAtMs) > 360L }

            val currentSpeed = bpmController.dynamicNoteSpeed
            val iterator = notes.listIterator()
            while (iterator.hasNext()) {
                val n = iterator.next()
                val nextProgress = n.progress + currentSpeed
                if (nextProgress > 1.14f) {
                    iterator.remove()
                    combo = 0
                    missCount += 1
                    feedbackText = "KAÇIRDIN :("
                    feedbackColor = Color(0xFFFF5A79)
                    hitSequence += 1
                } else {
                    iterator.set(n.copy(progress = nextProgress))
                }
            }
        }
    }

    fun handleLaneTap(lane: Int) {
        if (!isGameStarted || isSongFinished) return

        val targetNote = notes.filter { it.lane == lane && it.progress in 0.80f..1.12f }
            .minByOrNull { abs(1.0f - it.progress) }

        if (targetNote != null) {
            clickTone?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
            val diff = abs(1.0f - targetNote.progress)
            notes.remove(targetNote)
            combo += 1
            if (combo > maxCombo) maxCombo = combo

            val isPerfect = diff <= 0.07f
            // NoteSplash patlamasını tetikle
            noteIdCounter += 1
            splashes.add(NoteSplash(id = noteIdCounter, lane = lane, isPerfect = isPerfect))

            if (isPerfect) {
                score += 100 + (combo * 5)
                perfectCount += 1
                feedbackText = "MÜKEMMEL!"
                feedbackColor = PrismBlue
            } else {
                score += 50
                goodCount += 1
                feedbackText = "İYİ!"
                feedbackColor = PrismPurple
            }
            hitSequence += 1
        } else {
            combo = 0
            feedbackText = "BOŞ VURUŞ"
            feedbackColor = Color.Gray
            hitSequence += 1
        }
    }

    PrismAmbientBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                RhythmTopBar(
                    trackTitle = track.title,
                    score = score,
                    combo = combo,
                    bpm = currentBpm,
                    onClose = onClose
                )

                Spacer(modifier = Modifier.height(12.dp))

                RhythmHighwayCanvas(
                    notes = notes,
                    splashes = splashes,
                    activeLanes = activeLanes,
                    feedbackText = feedbackText,
                    feedbackColor = feedbackColor,
                    hitSequence = hitSequence,
                    bassPulseSequence = bassPulseSequence,
                    bassPulseTarget = bassPulseTarget,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                RhythmControlPad(
                    activeLanes = activeLanes,
                    onLanePressChange = { lane, pressed -> activeLanes[lane] = pressed },
                    onLaneTap = ::handleLaneTap
                )
            }

            if (!isSongFinished) {
                RhythmCountdownOverlay(countdownText = countdownText)
            }

            if (isSongFinished) {
                RhythmResultOverlay(
                    trackTitle = track.title,
                    score = score,
                    maxCombo = maxCombo,
                    perfectCount = perfectCount,
                    goodCount = goodCount,
                    missCount = missCount,
                    onReplay = {
                        replayTrigger += 1
                        onReplay()
                    },
                    onNextTrack = onNextTrack,
                    onExit = onClose
                )
            }
        }
    }
}
