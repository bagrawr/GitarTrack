package com.bagas.gitartrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.data.SongStatus
import com.bagas.gitartrack.viewmodel.MainViewModel

fun statusColor(status: String): Color = when (status) {
    SongStatus.SEDANG -> Orange
    SongStatus.SUDAH -> GtGreen
    else -> MutedText
}

@Composable
fun SongsScreen(vm: MainViewModel, onOpenSong: (Long) -> Unit) {
    val songs by vm.songs.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        ScreenHeader("Daftar Lagu")
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            items(songs) { song ->
                GTCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenSong(song.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(song.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(song.artist, fontSize = 12.sp, color = MutedText)
                        }
                        Text("🎵", fontSize = 22.sp)
                    }
                    Box(Modifier.size(8.dp))
                    Text(
                        "● ${SongStatus.label(song.progressStatus)}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = statusColor(song.progressStatus)
                    )
                }
            }
        }
    }
}

@Composable
fun SongDetailScreen(vm: MainViewModel, songId: Long, onBack: () -> Unit) {
    val songs by vm.songs.collectAsState()
    val song = songs.firstOrNull { it.id == songId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader("Detail Lagu", onBack)

        if (song == null) {
            Text("Lagu tidak ditemukan.", color = MutedText)
        } else {
            Column {
                Text(song.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(song.artist, fontSize = 13.sp, color = MutedText)
            }

            GTCard(Modifier.fillMaxWidth()) {
                Text("Status Belajar", fontWeight = FontWeight.Bold)
                Box(Modifier.size(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(SongStatus.BELUM, SongStatus.SEDANG, SongStatus.SUDAH).forEach { st ->
                        Pill(
                            text = SongStatus.label(st),
                            selected = song.progressStatus == st,
                            onClick = { vm.setSongStatus(song.id, st) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            GTCard(Modifier.fillMaxWidth()) {
                Text("Lirik & Chord", fontWeight = FontWeight.Bold)
                Box(Modifier.size(10.dp))
                val lyricLines = song.lyrics.split("\n")
                val chordLines = song.chordText.split("\n")
                lyricLines.forEachIndexed { i, line ->
                    val chordLine = chordLines.getOrElse(i) { "" }
                    if (chordLine.isNotBlank()) {
                        Text(
                            chordLine,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Orange,
                            fontSize = 13.sp
                        )
                    }
                    Text(line, fontSize = 15.sp)
                    Box(Modifier.size(8.dp))
                }
            }
        }
    }
}
