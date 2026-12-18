package com.bagas.gitartrack.logic

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive

object TunerEngine {

    private const val SAMPLE_RATE = 44100
    private const val FRAME = 4096

    /**
     * Mengalirkan frekuensi hasil deteksi (-1f bila tidak ada nada).
     * Izin RECORD_AUDIO harus sudah diberikan sebelum collect.
     */
    @SuppressLint("MissingPermission")
    fun frequencies(): Flow<Float> = flow {
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) throw IllegalStateException("Audio tidak didukung")

        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            maxOf(minBuf, FRAME * 4)
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            throw IllegalStateException("Mikrofon gagal diinisialisasi")
        }

        try {
            recorder.startRecording()
            val buffer = ShortArray(FRAME)
            while (currentCoroutineContext().isActive) {
                var read = 0
                while (read < FRAME) {
                    val n = recorder.read(buffer, read, FRAME - read)
                    if (n <= 0) throw IllegalStateException("Gagal membaca audio")
                    read += n
                }
                emit(PitchDetector.detect(buffer, SAMPLE_RATE))
            }
        } finally {
            try {
                recorder.stop()
            } catch (e: IllegalStateException) {
                // abaikan
            }
            recorder.release()
        }
    }.flowOn(Dispatchers.Default)
}
