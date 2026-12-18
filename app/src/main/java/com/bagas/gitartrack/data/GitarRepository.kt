package com.bagas.gitartrack.data

import android.util.Patterns
import com.bagas.gitartrack.logic.PasswordHasher
import kotlinx.coroutines.flow.Flow

data class AuthResult(
    val success: Boolean,
    val message: String = "",
    val userId: Long = -1L
)

class GitarRepository(private val dao: AppDao) {

    suspend fun seedIfNeeded() {
        if (dao.countChords() == 0) dao.insertChords(SeedData.chords)
        if (dao.countSongs() == 0) dao.insertSongs(SeedData.songs)
    }

    // ---------- Autentikasi ----------
    suspend fun register(name: String, email: String, password: String, confirm: String): AuthResult {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isEmpty()) return AuthResult(false, "Nama wajib diisi")
        if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return AuthResult(false, "Format email tidak valid")
        }
        if (password.length < 6) return AuthResult(false, "Password minimal 6 karakter")
        if (password != confirm) return AuthResult(false, "Konfirmasi password tidak sama")
        if (dao.getUserByEmail(cleanEmail) != null) {
            return AuthResult(false, "Email sudah terdaftar")
        }
        return try {
            val id = dao.insertUser(
                User(name = cleanName, email = cleanEmail, passwordHash = PasswordHasher.hash(password))
            )
            AuthResult(true, userId = id)
        } catch (e: Exception) {
            AuthResult(false, "Gagal membuat akun, coba lagi")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty() || password.isEmpty()) {
            return AuthResult(false, "Email dan password wajib diisi")
        }
        val user = dao.getUserByEmail(cleanEmail)
        if (user == null || !PasswordHasher.verify(password, user.passwordHash)) {
            return AuthResult(false, "Email atau password salah")
        }
        return AuthResult(true, userId = user.id)
    }

    fun observeUser(id: Long): Flow<User?> = dao.observeUser(id)

    suspend fun updatePhoto(id: Long, path: String) = dao.updatePhoto(id, path)

    // ---------- Latihan ----------
    fun observeLogs(userId: Long): Flow<List<PracticeLog>> = dao.observeLogs(userId)

    suspend fun addLog(log: PracticeLog) {
        dao.insertLog(log)
    }

    suspend fun deleteLog(logId: Long, userId: Long) = dao.deleteLog(logId, userId)

    // ---------- Chord ----------
    fun observeChords(userId: Long): Flow<List<ChordWithStatus>> = dao.observeChordsWithStatus(userId)

    suspend fun setChordMastered(userId: Long, chordId: Long, mastered: Boolean) {
        dao.upsertUserChord(UserChord(userId = userId, chordId = chordId, isMastered = mastered))
    }

    // ---------- Lagu ----------
    fun observeSongs(userId: Long): Flow<List<SongWithStatus>> = dao.observeSongsWithStatus(userId)

    suspend fun setSongStatus(userId: Long, songId: Long, status: String) {
        dao.upsertUserSong(UserSong(userId = userId, songId = songId, progressStatus = status))
    }
}
