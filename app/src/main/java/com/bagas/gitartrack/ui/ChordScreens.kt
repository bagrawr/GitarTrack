package com.bagas.gitartrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.viewmodel.MainViewModel

@Composable
fun ChordsScreen(vm: MainViewModel, onOpenChord: (Long) -> Unit) {
    val chords by vm.chords.collectAsState()
    val summary by vm.summary.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        ScreenHeader("Perpustakaan Chord")
        GTCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Penguasaan Chord", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(
                    "${summary.chordMastered}/${summary.chordTotal}  (${summary.chordPercent}%)",
                    color = Orange,
                    fontWeight = FontWeight.Bold
                )
            }
            Box(Modifier.size(8.dp))
            ProgressBar(summary.chordPercent / 100f)
        }
        Box(Modifier.size(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(chords) { chord ->
                GTCard(onClick = { onOpenChord(chord.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            chord.chordName,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Orange,
                            modifier = Modifier.weight(1f)
                        )
                        if (chord.isMastered) Text("✅", fontSize = 18.sp)
                    }
                    Box(Modifier.size(6.dp))
                    ChordDiagram(
                        code = chord.diagramPath,
                        modifier = Modifier
                            .width(100.dp)
                            .height(110.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
fun ChordDetailScreen(vm: MainViewModel, chordId: Long, onBack: () -> Unit) {
    val chords by vm.chords.collectAsState()
    val chord = chords.firstOrNull { it.id == chordId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(if (chord != null) "Chord ${chord.chordName}" else "Chord", onBack)

        if (chord == null) {
            Text("Chord tidak ditemukan.", color = MutedText)
        } else {
            GTCard(Modifier.fillMaxWidth()) {
                ChordDiagram(
                    code = chord.diagramPath,
                    modifier = Modifier
                        .width(220.dp)
                        .height(250.dp)
                        .align(Alignment.CenterHorizontally)
                )
                Box(Modifier.size(8.dp))
                Text(
                    "Senar 6 (E) → senar 1 (e). ✕ = tidak dipetik, ○ = senar kosong.",
                    fontSize = 11.sp,
                    color = MutedText
                )
            }

            GTCard(Modifier.fillMaxWidth()) {
                Text("Cara Memainkan", fontWeight = FontWeight.Bold)
                Box(Modifier.size(6.dp))
                Text(chord.description, fontSize = 14.sp, color = Color(0xFFD4D4D4), lineHeight = 21.sp)
            }

            GTCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sudah dikuasai", fontWeight = FontWeight.Bold)
                        Text(
                            if (chord.isMastered) "Chord ini sudah kamu kuasai" else "Tandai bila sudah lancar",
                            fontSize = 12.sp,
                            color = MutedText
                        )
                    }
                    Switch(
                        checked = chord.isMastered,
                        onCheckedChange = { vm.setChordMastered(chord.id, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = Orange
                        )
                    )
                }
            }
        }
    }
}
