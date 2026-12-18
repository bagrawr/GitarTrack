package com.bagas.gitartrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // ---------- Users ----------
    @Insert
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeUser(id: Long): Flow<User?>

    @Query("UPDATE users SET photo_path = :path WHERE id = :id")
    suspend fun updatePhoto(id: Long, path: String)

    // ---------- Practice logs ----------
    @Insert
    suspend fun insertLog(log: PracticeLog): Long

    @Query("DELETE FROM practice_logs WHERE id = :logId AND user_id = :userId")
    suspend fun deleteLog(logId: Long, userId: Long)

    @Query("SELECT * FROM practice_logs WHERE user_id = :userId ORDER BY practice_date DESC, id DESC")
    fun observeLogs(userId: Long): Flow<List<PracticeLog>>

    // ---------- Chords ----------
    @Query("SELECT COUNT(*) FROM chords")
    suspend fun countChords(): Int

    @Insert
    suspend fun insertChords(chords: List<Chord>)

    @Query(
        "SELECT c.id AS id, c.chord_name AS chordName, c.diagram_path AS diagramPath, " +
            "c.description AS description, COALESCE(uc.is_mastered, 0) AS isMastered " +
            "FROM chords c LEFT JOIN user_chords uc " +
            "ON uc.chord_id = c.id AND uc.user_id = :userId ORDER BY c.id"
    )
    fun observeChordsWithStatus(userId: Long): Flow<List<ChordWithStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserChord(item: UserChord)

    // ---------- Songs ----------
    @Query("SELECT COUNT(*) FROM songs")
    suspend fun countSongs(): Int

    @Insert
    suspend fun insertSongs(songs: List<Song>)

    @Query(
        "SELECT s.id AS id, s.title AS title, s.artist AS artist, s.lyrics AS lyrics, " +
            "s.chord_text AS chordText, COALESCE(us.progress_status, 'BELUM') AS progressStatus " +
            "FROM songs s LEFT JOIN user_songs us " +
            "ON us.song_id = s.id AND us.user_id = :userId ORDER BY s.id"
    )
    fun observeSongsWithStatus(userId: Long): Flow<List<SongWithStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserSong(item: UserSong)
}
