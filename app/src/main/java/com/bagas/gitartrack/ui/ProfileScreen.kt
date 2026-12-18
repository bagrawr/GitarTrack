package com.bagas.gitartrack.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.height
import com.bagas.gitartrack.logic.Formatters
import com.bagas.gitartrack.viewmodel.MainViewModel

@Composable
fun ProfileScreen(vm: MainViewModel, onBack: () -> Unit, onLogout: () -> Unit) {
    val user by vm.user.collectAsState()
    val summary by vm.summary.collectAsState()
    val name = user?.name ?: ""

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) vm.updatePhoto(uri)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader("Profil", onBack)

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Avatar(
                path = user?.photoPath,
                name = if (name.isEmpty()) "?" else name,
                size = 110.dp
            )
            TextButton(onClick = { photoPicker.launch("image/*") }) {
                Text("Ganti Foto Profil", color = Orange)
            }
            Text(name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(user?.email ?: "", fontSize = 13.sp, color = MutedText)
            Box(Modifier.size(8.dp))
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
            ) {
                Text(
                    "🏅 ${summary.level}",
                    color = Orange,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Total Latihan", "${summary.totalSessions} sesi", "📝", Modifier.weight(1f))
            StatCard("Total Durasi", Formatters.duration(summary.totalMinutes), "⏱️", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Streak", "${summary.streak} hari", "🔥", Modifier.weight(1f))
            StatCard("Chord Dikuasai", "${summary.chordMastered}/${summary.chordTotal}", "🎸", Modifier.weight(1f))
        }

        Box(Modifier.size(8.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GtRed, contentColor = Color.White)
        ) {
            Text("Keluar (Logout)", fontWeight = FontWeight.Bold)
        }
    }
}
