package com.bagas.gitartrack.ui

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.logic.Formatters
import com.bagas.gitartrack.viewmodel.MainViewModel
import java.time.LocalDate

@Composable
fun StarRating(rating: Int, onChange: ((Int) -> Unit)?, size: Int = 30) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (i in 1..5) {
            val m = if (onChange != null) Modifier.clickable { onChange(i) } else Modifier
            Text(
                text = "★",
                fontSize = size.sp,
                color = if (i <= rating) Orange else Surface2,
                modifier = m
            )
        }
    }
}

@Composable
fun LogScreen(vm: MainViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    var date by remember { mutableStateOf(LocalDate.now()) }
    var type by remember { mutableStateOf("Chord") }
    var duration by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(3) }
    var notes by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    fun showDatePicker() {
        val dialog = DatePickerDialog(
            context,
            { _, y, m, d -> date = LocalDate.of(y, m + 1, d) },
            date.year,
            date.monthValue - 1,
            date.dayOfMonth
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    fun save() {
        val minutes = duration.toIntOrNull()
        if (minutes == null || minutes < 1 || minutes > 600) {
            error = "Durasi harus berupa angka 1 - 600 menit"
            return
        }
        error = null
        saving = true
        vm.addLog(date, type, minutes, rating, notes) {
            Toast.makeText(context, "Latihan tersimpan", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Catat Latihan", onBack)

        Text("Tanggal", color = MutedText, fontSize = 13.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1)
                .clickable { showDatePicker() }
                .padding(16.dp)
        ) {
            Text("📅  ${Formatters.date(date)}", fontSize = 16.sp)
        }

        Text("Jenis Latihan", color = MutedText, fontSize = 13.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Chord", "Strumming", "Lagu").forEach { t ->
                Pill(text = t, selected = type == t, onClick = { type = t })
            }
        }

        OutlinedTextField(
            value = duration,
            onValueChange = { v -> if (v.all { it.isDigit() } && v.length <= 3) duration = v },
            label = { Text("Durasi (menit)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Rating Kelancaran", color = MutedText, fontSize = 13.sp)
        StarRating(rating = rating, onChange = { rating = it })

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Catatan (opsional)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        val err = error
        if (err != null) Text(err, color = GtRed, fontSize = 13.sp)

        Box(Modifier.size(4.dp))
        PrimaryButton(
            text = if (saving) "Menyimpan..." else "Simpan Latihan",
            enabled = !saving,
            onClick = { save() }
        )
    }
}
