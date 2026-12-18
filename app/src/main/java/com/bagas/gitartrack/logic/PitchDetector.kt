package com.bagas.gitartrack.logic

/** Deteksi frekuensi dasar dengan algoritma YIN. Mengembalikan -1f bila tidak ada nada jelas. */
object PitchDetector {

    private const val THRESHOLD = 0.15f
    private const val MIN_RMS = 0.01f
    private const val MIN_FREQ = 60f
    private const val MAX_FREQ = 450f

    fun detect(samples: ShortArray, sampleRate: Int): Float {
        val half = samples.size / 2
        if (half < 64) return -1f

        val buf = FloatArray(samples.size) { samples[it] / 32768f }

        // Abaikan bila terlalu sunyi.
        var energy = 0f
        for (i in 0 until half) energy += buf[i] * buf[i]
        val rms = Math.sqrt((energy / half).toDouble()).toFloat()
        if (rms < MIN_RMS) return -1f

        val tauMax = half
        val tauMin = (sampleRate / MAX_FREQ).toInt().coerceAtLeast(2)
        if (tauMin + 2 >= tauMax) return -1f

        val yin = FloatArray(tauMax)

        // Difference function
        for (tau in 1 until tauMax) {
            var sum = 0f
            for (j in 0 until half) {
                val d = buf[j] - buf[j + tau]
                sum += d * d
            }
            yin[tau] = sum
        }

        // Cumulative mean normalized difference
        yin[0] = 1f
        var running = 0f
        for (tau in 1 until tauMax) {
            running += yin[tau]
            yin[tau] = if (running == 0f) 1f else yin[tau] * tau / running
        }

        // Absolute threshold
        var tauEstimate = -1
        var tau = tauMin
        while (tau < tauMax - 1) {
            if (yin[tau] < THRESHOLD) {
                while (tau + 1 < tauMax - 1 && yin[tau + 1] < yin[tau]) tau++
                tauEstimate = tau
                break
            }
            tau++
        }
        if (tauEstimate < 1 || tauEstimate >= tauMax - 1) return -1f

        // Parabolic interpolation
        val s0 = yin[tauEstimate - 1]
        val s1 = yin[tauEstimate]
        val s2 = yin[tauEstimate + 1]
        val denom = 2f * (2f * s1 - s2 - s0)
        val shift = if (denom == 0f) 0f else (s2 - s0) / denom
        val betterTau = tauEstimate + shift
        if (betterTau <= 0f) return -1f

        val freq = sampleRate / betterTau
        return if (freq < MIN_FREQ || freq > MAX_FREQ) -1f else freq
    }
}
