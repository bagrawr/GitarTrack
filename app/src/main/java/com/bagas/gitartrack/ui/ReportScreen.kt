package com.bagas.gitartrack.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.data.PracticeLog
import com.bagas.gitartrack.logic.Formatters
import com.bagas.gitartrack.viewmodel.MainViewModel

@Composable
fun ReportScreen(vm: MainViewModel) {
    val logs by vm.logs.collectAsState()
    val summary by vm.summary.collectAsState()
    var toDelete by remember { mutableStateOf<PracticeLog?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Box(Modifier.size(8.dp))
                ScreenHeader("Laporan Progres")
            }
        }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    label = "Latihan Bulan Ini",
                    value = Formatters.duration(summary.monthMinutes),
                    emoji = "📆",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Total Sesi",
                    value = "${summary.totalSessions} sesi",
                    emoji = "📝",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            GTCard(Modifier.fillMaxWidth()) {
                Text("Grafik Latihan Mingguan", fontWeight = FontWeight.Bold)
                Text("Menit per hari, 7 hari terakhir", fontSize = 12.sp, color = MutedText)
                Box(Modifier.size(12.dp))
                BarChart(
                    values = summary.last7Days.map { it.minutes },
                    labels = summary.last7Days.map { it.label }
                )
            }
        }

        item {
            GTCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Chord Dikuasai", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("${summary.chordPercent}%", color = Orange, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.size(8.dp))
                ProgressBar(summary.chordPercent / 100f)
                Box(Modifier.size(6.dp))
                Text(
                    "${summary.chordMastered} dari ${summary.chordTotal} chord dasar",
                    fontSize = 12.sp,
                    color = MutedText
                )
            }
        }

        item {
            Text("Riwayat Latihan", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (logs.isEmpty()) {
            item {
                GTCard(Modifier.fillMaxWidth()) {
                    Text("Belum ada catatan latihan. Mulai catat dari menu Beranda.", color = MutedText)
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                GTCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${log.practiceType}  •  ${Formatters.duration(log.durationMinutes)}",
                                fontWeight = FontWeight.Bold
                            )
                            Text(Formatters.dateFromIso(log.practiceDate), fontSize = 12.sp, color = MutedText)
                        }
                        Text(
                            "🗑",
                            fontSize = 20.sp,
                            modifier = Modifier
                                .clickable { toDelete = log }
                                .padding(8.dp)
                        )
                    }
                    Box(Modifier.size(4.dp))
                    StarRating(rating = log.rating, onChange = null, size = 18)
                    if (log.notes.isNotBlank()) {
                        Box(Modifier.size(6.dp))
                        Text(log.notes, fontSize = 13.sp, color = MutedText)
                    }
                }
            }
        }

        item { Box(Modifier.size(12.dp)) }
    }

    val target = toDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus catatan?") },
            text = { Text("Catatan latihan ini akan dihapus dan statistik akan dihitung ulang.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteLog(target.id)
                    toDelete = null
                }) { Text("Hapus", color = GtRed) }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Batal") }
            }
        )
    }
}
