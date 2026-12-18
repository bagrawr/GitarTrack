package com.bagas.gitartrack.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.bagas.gitartrack.logic.GuitarTuning
import com.bagas.gitartrack.logic.TunerEngine
import kotlinx.coroutines.flow.catch

@Composable
fun TunerScreen() {
    val context = LocalContext.current
    var listening by remember { mutableStateOf(false) }
    var freq by remember { mutableFloatStateOf(0f) }
    var error by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            error = null
            listening = true
        } else {
            error = "Izin mikrofon ditolak. Aktifkan izin mikrofon di pengaturan aplikasi."
        }
    }

    fun startListening() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            error = null
            listening = true
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Matikan mikrofon saat layar ditinggalkan.
    DisposableEffect(Unit) {
        onDispose { listening = false }
    }

    LaunchedEffect(listening) {
        if (!listening) return@LaunchedEffect
        val recent = mutableListOf<Float>()
        var silent = 0
        TunerEngine.frequencies()
            .catch {
                error = "Mikrofon tidak dapat digunakan di perangkat ini."
                listening = false
            }
            .collect { f ->
                if (f > 0f) {
                    silent = 0
                    recent.add(f)
                    if (recent.size > 5) recent.removeAt(0)
                    freq = recent.sorted()[recent.size / 2]
                } else {
                    silent++
                    if (silent > 8) {
                        recent.clear()
                        freq = 0f
                    }
                }
            }
    }

    val hasSignal = listening && freq > 0f
    val target = if (hasSignal) GuitarTuning.nearestString(freq) else null
    val cents: Float = if (target != null) GuitarTuning.centsOff(freq, target.hz).toFloat() else 0f
    val inTune = hasSignal && Math.abs(cents) <= 5f
    val meterColor = when {
        !hasSignal -> MutedText
        Math.abs(cents) <= 5f -> GtGreen
        Math.abs(cents) <= 15f -> Orange
        else -> GtRed
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader("Tuner Gitar")

        GTCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (target != null) target.name else "–",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.Bold,
                    color = meterColor
                )
                Text(
                    text = if (target != null) "Senar ${target.number}  •  ${"%.1f".format(freq)} Hz" else "Belum ada nada terdeteksi",
                    fontSize = 14.sp,
                    color = MutedText
                )
                Box(Modifier.size(16.dp))

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    val w = size.width
                    val midY = size.height / 2f
                    drawLine(Color(0xFF555555), Offset(0f, midY), Offset(w, midY), 4f)
                    val ticks = listOf(-50f, -25f, 0f, 25f, 50f)
                    for (t in ticks) {
                        val x = (t + 50f) / 100f * w
                        val half = if (t == 0f) size.height * 0.45f else size.height * 0.25f
                        drawLine(
                            color = if (t == 0f) GtGreen else Color(0xFF777777),
                            start = Offset(x, midY - half),
                            end = Offset(x, midY + half),
                            strokeWidth = if (t == 0f) 5f else 3f
                        )
                    }
                    if (hasSignal) {
                        val x = (cents.coerceIn(-50f, 50f) + 50f) / 100f * w
                        drawCircle(color = meterColor, radius = 16f, center = Offset(x, midY))
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("♭ rendah", fontSize = 11.sp, color = MutedText)
                    Text("pas", fontSize = 11.sp, color = MutedText)
                    Text("tinggi ♯", fontSize = 11.sp, color = MutedText)
                }
                Box(Modifier.size(12.dp))

                val statusText = when {
                    !listening -> "Tekan tombol di bawah, lalu petik satu senar."
                    !hasSignal -> "Mendengarkan… petik satu senar."
                    inTune -> "✓ Senar sudah pas!"
                    cents < 0f -> "Terlalu rendah — kencangkan senar"
                    else -> "Terlalu tinggi — kendurkan senar"
                }
                Text(
                    statusText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (inTune) GtGreen else Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        GTCard(Modifier.fillMaxWidth()) {
            Text("Senar Standar (E-A-D-G-B-E)", fontWeight = FontWeight.Bold)
            Box(Modifier.size(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuitarTuning.strings.forEach { s ->
                    Pill(
                        text = "${s.name}${s.number}",
                        selected = target != null && target.number == s.number,
                        onClick = {},
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Box(Modifier.size(6.dp))
            Text(
                "Angka = nomor senar (6 paling tebal, 1 paling tipis).",
                fontSize = 11.sp,
                color = MutedText
            )
        }

        val err = error
        if (err != null) Text(err, color = GtRed, fontSize = 13.sp)

        if (listening) {
            PrimaryButton(text = "Berhenti", onClick = { listening = false })
        } else {
            PrimaryButton(text = "🎤  Mulai Menyetem", onClick = { startListening() })
        }
    }
}
