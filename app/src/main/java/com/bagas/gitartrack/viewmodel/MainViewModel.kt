package com.bagas.gitartrack.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bagas.gitartrack.GitarTrackApp
import com.bagas.gitartrack.data.AuthResult
import com.bagas.gitartrack.data.ChordWithStatus
import com.bagas.gitartrack.data.PracticeLog
import com.bagas.gitartrack.data.SongWithStatus
import com.bagas.gitartrack.data.User
import com.bagas.gitartrack.logic.ProgressCalculator
import com.bagas.gitartrack.logic.ProgressSummary
import com.bagas.gitartrack.logic.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as GitarTrackApp).repository
    private val session = SessionManager(application)
    private val userIdFlow = MutableStateFlow(session.getUserId())

    val isLoggedIn: Boolean
        get() = userIdFlow.value > 0

    val user: StateFlow<User?> = userIdFlow
        .flatMapLatest { id -> if (id > 0) repo.observeUser(id) else flowOf<User?>(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val logs: StateFlow<List<PracticeLog>> = userIdFlow
        .flatMapLatest { id ->
            if (id > 0) repo.observeLogs(id) else flowOf<List<PracticeLog>>(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<PracticeLog>())

    val chords: StateFlow<List<ChordWithStatus>> = userIdFlow
        .flatMapLatest { id ->
            if (id > 0) repo.observeChords(id) else flowOf<List<ChordWithStatus>>(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<ChordWithStatus>())

    val songs: StateFlow<List<SongWithStatus>> = userIdFlow
        .flatMapLatest { id ->
            if (id > 0) repo.observeSongs(id) else flowOf<List<SongWithStatus>>(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<SongWithStatus>())

    val summary: StateFlow<ProgressSummary> = combine(logs, chords) { l, c ->
        ProgressCalculator.compute(l, c.count { it.isMastered }, c.size)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ProgressCalculator.compute(emptyList(), 0, 0)
    )

    // ---------- Autentikasi ----------
    fun login(email: String, password: String, onResult: (AuthResult) -> Unit) {
        viewModelScope.launch {
            val result = repo.login(email, password)
            if (result.success) {
                session.setUserId(result.userId)
                userIdFlow.value = result.userId
            }
            onResult(result)
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        confirm: String,
        onResult: (AuthResult) -> Unit
    ) {
        viewModelScope.launch {
            val result = repo.register(name, email, password, confirm)
            if (result.success) {
                session.setUserId(result.userId)
                userIdFlow.value = result.userId
            }
            onResult(result)
        }
    }

    fun logout() {
        session.clear()
        userIdFlow.value = -1L
    }

    // ---------- Latihan ----------
    fun addLog(
        date: LocalDate,
        type: String,
        minutes: Int,
        rating: Int,
        notes: String,
        onDone: () -> Unit
    ) {
        val uid = userIdFlow.value
        if (uid <= 0) return
        viewModelScope.launch {
            repo.addLog(
                PracticeLog(
                    userId = uid,
                    practiceDate = date.toString(),
                    practiceType = type,
                    durationMinutes = minutes,
                    rating = rating,
                    notes = notes.trim()
                )
            )
            onDone()
        }
    }

    fun deleteLog(logId: Long) {
        val uid = userIdFlow.value
        if (uid <= 0) return
        viewModelScope.launch { repo.deleteLog(logId, uid) }
    }

    // ---------- Chord & Lagu ----------
    fun setChordMastered(chordId: Long, mastered: Boolean) {
        val uid = userIdFlow.value
        if (uid <= 0) return
        viewModelScope.launch { repo.setChordMastered(uid, chordId, mastered) }
    }

    fun setSongStatus(songId: Long, status: String) {
        val uid = userIdFlow.value
        if (uid <= 0) return
        viewModelScope.launch { repo.setSongStatus(uid, songId, status) }
    }

    // ---------- Profil ----------
    fun updatePhoto(uri: Uri) {
        val uid = userIdFlow.value
        if (uid <= 0) return
        val oldPath = user.value?.photoPath
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ctx = getApplication<Application>()
                val file = File(ctx.filesDir, "profile_${uid}_${System.currentTimeMillis()}.jpg")
                val input = ctx.contentResolver.openInputStream(uri) ?: return@launch
                input.use { ins ->
                    file.outputStream().use { out -> ins.copyTo(out) }
                }
                repo.updatePhoto(uid, file.absolutePath)
                if (oldPath != null) File(oldPath).delete()
            } catch (e: Exception) {
                // gagal menyalin foto: abaikan, foto lama tetap dipakai
            }
        }
    }
}
