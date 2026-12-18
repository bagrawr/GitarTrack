package com.bagas.gitartrack.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "photo_path") val photoPath: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "practice_logs",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["user_id"])]
)
data class PracticeLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    /** Format ISO yyyy-MM-dd */
    @ColumnInfo(name = "practice_date") val practiceDate: String,
    /** Chord, Strumming, atau Lagu */
    @ColumnInfo(name = "practice_type") val practiceType: String,
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int,
    /** 1 - 5 */
    val rating: Int,
    val notes: String = ""
)

@Entity(tableName = "chords")
data class Chord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "chord_name") val chordName: String,
    /** Kode posisi jari senar 6..1, contoh "x,3,2,0,1,0" (x = tidak dipetik, 0 = senar kosong). */
    @ColumnInfo(name = "diagram_path") val diagramPath: String,
    val description: String
)

@Entity(
    tableName = "user_chords",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Chord::class,
            parentColumns = ["id"],
            childColumns = ["chord_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id", "chord_id"], unique = true),
        Index(value = ["chord_id"])
    ]
)
data class UserChord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "chord_id") val chordId: Long,
    @ColumnInfo(name = "is_mastered") val isMastered: Boolean,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val lyrics: String,
    /** Satu baris chord untuk setiap baris lirik (dipisah newline). */
    @ColumnInfo(name = "chord_text") val chordText: String
)

@Entity(
    tableName = "user_songs",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Song::class,
            parentColumns = ["id"],
            childColumns = ["song_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["user_id", "song_id"], unique = true),
        Index(value = ["song_id"])
    ]
)
data class UserSong(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "song_id") val songId: Long,
    /** BELUM, SEDANG, atau SUDAH */
    @ColumnInfo(name = "progress_status") val progressStatus: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

/** Hasil gabungan chord + status penguasaan milik pengguna. */
data class ChordWithStatus(
    val id: Long,
    val chordName: String,
    val diagramPath: String,
    val description: String,
    val isMastered: Boolean
)

/** Hasil gabungan lagu + status belajar milik pengguna. */
data class SongWithStatus(
    val id: Long,
    val title: String,
    val artist: String,
    val lyrics: String,
    val chordText: String,
    val progressStatus: String
)

object SongStatus {
    const val BELUM = "BELUM"
    const val SEDANG = "SEDANG"
    const val SUDAH = "SUDAH"

    fun label(status: String): String = when (status) {
        SEDANG -> "Sedang Dipelajari"
        SUDAH -> "Sudah Dikuasai"
        else -> "Belum Dipelajari"
    }
}
