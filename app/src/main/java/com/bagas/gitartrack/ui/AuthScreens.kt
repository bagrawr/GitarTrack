package com.bagas.gitartrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bagas.gitartrack.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1500)
        onFinished()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🎸", fontSize = 80.sp)
            Box(Modifier.size(12.dp))
            Text("GitarTrack", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Orange)
            Box(Modifier.size(6.dp))
            Text("Catat latihan. Pantau progres.", fontSize = 14.sp, color = MutedText)
        }
    }
}

@Composable
fun LoginScreen(vm: MainViewModel, onLoggedIn: () -> Unit, onGoRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(40.dp))
        Text("🎸", fontSize = 56.sp)
        Text("Selamat Datang", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Masuk untuk melanjutkan latihanmu", fontSize = 14.sp, color = MutedText)
        Box(Modifier.size(8.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        val err = error
        if (err != null) {
            Text(err, color = GtRed, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        PrimaryButton(
            text = if (loading) "Memproses..." else "Masuk",
            enabled = !loading,
            onClick = {
                loading = true
                error = null
                vm.login(email, password) { result ->
                    loading = false
                    if (result.success) {
                        onLoggedIn()
                    } else {
                        error = result.message
                    }
                }
            }
        )
        TextButton(onClick = onGoRegister) {
            Text("Belum punya akun? Daftar", color = Orange)
        }
    }
}

@Composable
fun RegisterScreen(vm: MainViewModel, onRegistered: () -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Buat Akun", onBack)
        Text("Daftar untuk mulai mencatat progres bermain gitarmu.", fontSize = 14.sp, color = MutedText)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (min. 6 karakter)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = confirm,
            onValueChange = { confirm = it },
            label = { Text("Konfirmasi Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        val err = error
        if (err != null) {
            Text(err, color = GtRed, fontSize = 13.sp)
        }
        PrimaryButton(
            text = if (loading) "Memproses..." else "Daftar",
            enabled = !loading,
            onClick = {
                loading = true
                error = null
                vm.register(name, email, password, confirm) { result ->
                    loading = false
                    if (result.success) {
                        onRegistered()
                    } else {
                        error = result.message
                    }
                }
            }
        )
    }
}
