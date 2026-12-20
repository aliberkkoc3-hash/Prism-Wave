package me.prismWave.backend.engine

import me.prismWave.model.Track

class RhythmEventEngine {
    private var lastBassBumpTime = 0L

    // Şarkı isminde veya sanatçısında Pibby / Apocalypse / Glitch geçip geçmediğini akıllıca kontrol eder
    fun isGlitchTrack(track: Track): Boolean {
        val combined = "${track.title} ${track.artist}".lowercase()
        return combined.contains("pibby") ||
               combined.contains("apocalypse") ||
               combined.contains("corrupt") ||
               combined.contains("glitch") ||
               combined.contains("suffering") ||
               combined.contains("siblings") ||
               combined.contains("forgotten world")
    }

    // Bas şeritlerinde (0 veya 1) şiddetli bir vuruş geldiğinde kamera zıplaması tetikler
    fun evaluateBeat(lane: Int, intensity: Float, nowMs: Long = System.currentTimeMillis()): Float {
        val isBassLane = (lane == 0 || lane == 1)
        if (isBassLane && intensity >= 0.65f && (nowMs - lastBassBumpTime) >= 320L) {
            lastBassBumpTime = nowMs
            return (1.028f + (intensity - 0.65f) * 0.048f).coerceIn(1.028f, 1.045f)
        }
        return 1.0f
    }
}
