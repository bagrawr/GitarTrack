package com.bagas.gitartrack.ui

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.logic.Formatters
import com.bagas.gitartrack.viewmodel.MainViewModel

@Composable
fun HomeScreen(vm: MainViewModel, onAddLog: () -> Unit, onProfile: () -> Unit) {
    val user by vm.user.collectAsState()
    val summary by vm.summary.collectAsState()
    val displayName = user?.name ?: ""

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Selamat datang,", fontSize = 13.sp, color = MutedText)
                Text("$displayName 👋", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Avatar(
                path = user?.photoPath,
                name = if (displayName.isEmpty()) "?" else displayName,
                size = 46.dp,
                modifier = Modifier.clickable(onClick = onProfile)
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "Total Latihan",
                value = Formatters.duration(summary.totalMinutes),
                emoji = "⏱️",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "Streak Harian",
                value = "${summary.streak} hari",
                emoji = "🔥",
                modifier = Modifier.weight(1f)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                label = "Level Kemampuan",
                value = summary.level,
                emoji = "🏅",
                modifier = Modifier.weight(1f)
            )
            StatCard(
                label = "Chord Dikuasai",
                value = "${summary.chordMastered}/${summary.chordTotal}",
                emoji = "🎸",
                modifier = Modifier.weight(1f)
            )
        }

        GTCard(Modifier.fillMaxWidth()) {
            Text("Progres Chord", fontWeight = FontWeight.Bold)
            Box(Modifier.size(8.dp))
            ProgressBar(summary.chordPercent / 100f)
            Box(Modifier.size(6.dp))
            Text("${summary.chordPercent}% chord dasar sudah dikuasai", fontSize = 12.sp, color = MutedText)
        }

        GTCard(Modifier.fillMaxWidth()) {
            Text("Latihan 7 Hari Terakhir", fontWeight = FontWeight.Bold)
            Text("Durasi dalam menit", fontSize = 12.sp, color = MutedText)
            Box(Modifier.size(12.dp))
            BarChart(
                values = summary.last7Days.map { it.minutes },
                labels = summary.last7Days.map { it.label }
            )
        }

        PrimaryButton(text = "+ Catat Latihan", onClick = onAddLog)
    }
}
