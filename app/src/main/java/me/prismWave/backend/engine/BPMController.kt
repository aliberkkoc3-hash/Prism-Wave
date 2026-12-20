package me.prismWave.backend.engine

import kotlin.math.roundToInt

class BPMController {
    private val beatTimestamps = ArrayDeque<Long>()
    private val maxHistory = 10

    var currentBpm: Int = 120
        private set

    // Şarkının BPM hızına göre nota düşüş hızını (frame başına ilerleme) otomatik hesaplar
    val dynamicNoteSpeed: Float
        get() = (0.011f + ((currentBpm - 80).coerceIn(0, 100) / 100f) * 0.008f)

    val beatIntervalMs: Long
        get() = (60_000L / currentBpm.coerceIn(70, 180)).coerceIn(330L, 850L)

    fun registerBeat(timestampMs: Long = System.currentTimeMillis()): Int {
        if (beatTimestamps.isNotEmpty()) {
            val delta = timestampMs - beatTimestamps.last()

            // 2 saniyeden uzun sessizlik olduysa tempo sayacını sıfırla
            if (delta > 2000L) {
                beatTimestamps.clear()
            } else if (delta in 300L..1000L) {
                // 300ms (200 BPM) ile 1000ms (60 BPM) arasındaki geçerli vuruş aralıkları
                beatTimestamps.addLast(timestampMs)
                if (beatTimestamps.size > maxHistory) {
                    beatTimestamps.removeFirst()
                }
                recalculateBpm()
            } else {
                beatTimestamps.addLast(timestampMs)
                if (beatTimestamps.size > maxHistory) {
                    beatTimestamps.removeFirst()
                }
            }
        } else {
            beatTimestamps.addLast(timestampMs)
        }
        return currentBpm
    }

    private fun recalculateBpm() {
        if (beatTimestamps.size < 3) return
        val intervals = mutableListOf<Long>()
        val list = beatTimestamps.toList()
        for (i in 1 until list.size) {
            val diff = list[i] - list[i - 1]
            if (diff in 300L..1000L) {
                intervals.add(diff)
            }
        }
        if (intervals.isNotEmpty()) {
            val avgIntervalMs = intervals.average()
            val rawBpm = (60_000.0 / avgIntervalMs).roundToInt()
            // Yumuşak geçiş (ani zıplamaları önler)
            currentBpm = ((currentBpm * 0.65) + (rawBpm.coerceIn(65, 190) * 0.35)).roundToInt()
        }
    }

    fun reset() {
        beatTimestamps.clear()
        currentBpm = 120
    }
}
