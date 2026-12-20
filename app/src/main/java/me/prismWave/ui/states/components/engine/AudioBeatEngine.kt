package me.prismWave.ui.states.components.rhythm.engine

import android.media.audiofx.Visualizer
import kotlin.math.hypot

class AudioBeatEngine(
    private val audioSessionId: Int,
    private val onBeatDetected: (lane: Int, intensity: Float) -> Unit
) {
    private var visualizer: Visualizer? = null

    // Her şerit (frekans bandı) için ayrı dinamik eşik ve bekleme süresi
    private val bandAvg = FloatArray(4) { 10f }
    private val lastLaneHit = LongArray(4) { 0L }
    private var globalLastHit = 0L

    fun start() {
        if (audioSessionId == 0) return
        try {
            visualizer = Visualizer(audioSessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[0] // 128 byte hızlı FFT
                setDataCaptureListener(
                    object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            vis: Visualizer?,
                            waveform: ByteArray?,
                            samplingRate: Int
                        ) { }

                        override fun onFftDataCapture(
                            vis: Visualizer?,
                            fft: ByteArray?,
                            samplingRate: Int
                        ) {
                            fft ?: return
                            analyzeSmartSpectrum(fft)
                        }
                    },
                    Visualizer.getMaxCaptureRate(),
                    false,
                    true // Sadece akıllı FFT spektrum analizi aktif
                )
                enabled = true
            }
        } catch (_: Exception) { }
    }

    private fun analyzeSmartSpectrum(fft: ByteArray) {
        if (fft.size < 32) return

        // FFT verisinden gerçek genlik (magnitude) hesapla ve 4 müzik bandına ayır:
        // Band 0: Sub-Bass (Sol Ok)
        // Band 1: Kick & Bas (Aşağı Ok)
        // Band 2: Vokal & Melodi (Yukarı Ok)
        // Band 3: Tiz & Zil (Sağ Ok)
        val bands = floatArrayOf(
            magnitude(fft, 2, 4),
            magnitude(fft, 6, 10),
            magnitude(fft, 12, 20),
            magnitude(fft, 22, 30)
        )

        val now = System.currentTimeMillis()
        // İki nota arasında minimum 170ms olsun ki parmakla yakalanabilsin
        if (now - globalLastHit < 170L) return

        var strongestBand = -1
        var highestRatio = 1.25f // Ortalamanın en az %25 üzerine çıkan ani ses patlaması

        for (i in 0..3) {
            val currentEnergy = bands[i]
            // Dinamik hareketli ortalama (şarkının ses seviyesine otomatik uyum sağlar)
            bandAvg[i] = bandAvg[i] * 0.88f + currentEnergy * 0.12f

            // Sessizlik filtresi: Ses çok kısıkken nota üretme
            if (currentEnergy > 12f && (now - lastLaneHit[i]) > 260L) {
                val ratio = currentEnergy / bandAvg[i].coerceAtLeast(1f)
                if (ratio > highestRatio) {
                    highestRatio = ratio
                    strongestBand = i
                }
            }
        }

        if (strongestBand != -1) {
            globalLastHit = now
            lastLaneHit[strongestBand] = now
            val intensity = ((highestRatio - 1f) / 1.5f).coerceIn(0.4f, 1f)
            onBeatDetected(strongestBand, intensity)
        }
    }

    private fun magnitude(fft: ByteArray, startBin: Int, endBin: Int): Float {
        var sum = 0f
        var count = 0
        var i = startBin
        while (i + 1 <= endBin && i + 1 < fft.size) {
            val real = fft[i].toFloat()
            val imag = fft[i + 1].toFloat()
            sum += hypot(real, imag)
            count++
            i += 2
        }
        return if (count > 0) sum / count else 0f
    }

    fun release() {
        try {
            visualizer?.enabled = false
            visualizer?.release()
        } catch (_: Exception) { }
        visualizer = null
    }
}
