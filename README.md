# GitarTrack – Aplikasi Laporan & Pencatatan Progres Bermain Gitar

Aplikasi Android native (Kotlin + Jetpack Compose + Room) sesuai laporan perencanaan.

## Cara menjalankan
1. Buka **Android Studio** (disarankan versi terbaru: Koala / Ladybug / Meerkat atau lebih baru).
2. `File > Open` lalu pilih folder `GitarTrack` ini (folder yang berisi `settings.gradle.kts`).
3. Tunggu **Gradle Sync** selesai (butuh internet untuk mengunduh dependensi pertama kali).
   Android Studio akan mengunduh Gradle 8.7 otomatis. Jika muncul tawaran "Update AGP", pilih **Don't remind / abaikan** (tidak wajib).
4. Pilih emulator / HP Android (API 26+), lalu tekan **Run ▶**.

Persyaratan: JDK 17 atau lebih baru (sudah termasuk di Android Studio), Android SDK Platform 34
(Android Studio akan menawarkan instalasinya otomatis bila belum ada).

## Fitur (sesuai laporan)
| Fitur | Lokasi kode |
|---|---|
| Splash, Login, Register | `ui/AuthScreens.kt` |
| Dashboard (total jam, streak, level, progres chord, grafik 7 hari) | `ui/HomeScreen.kt` |
| Catat Latihan (tanggal, jenis, durasi, rating bintang, catatan) | `ui/LogScreen.kt` |
| Perpustakaan Chord + diagram jari + checklist penguasaan | `ui/ChordScreens.kt` |
| Daftar Lagu (lirik, chord, status belajar 3 tingkat) | `ui/SongScreens.kt` |
| Tuner Gitar (mikrofon, E-A-D-G-B-E, algoritma YIN) | `ui/TunerScreen.kt`, `logic/PitchDetector.kt`, `logic/TunerEngine.kt` |
| Laporan Progres (grafik, total jam bulanan, % chord, riwayat + hapus) | `ui/ReportScreen.kt` |
| Profil (foto dari galeri, level, total latihan, logout) | `ui/ProfileScreen.kt` |

## Arsitektur (layered)
- **Presentation**: `ui/` (Compose) + `viewmodel/MainViewModel.kt`
- **Business Logic**: `logic/` (hash password, hitung statistik/streak/level, deteksi nada)
- **Data**: `data/` (Room: 6 tabel `users, practice_logs, chords, user_chords, songs, user_songs`)

## Catatan
- Streak dihitung dari jumlah **hari** berturut-turut (bukan jumlah entri), persentase chord = chord `is_mastered` / total chord.
- Kolom `chords.diagram_path` berisi kode posisi jari (mis. `x,3,2,0,1,0`) yang digambar langsung dengan Canvas, sehingga tidak butuh file gambar.
- Lagu bawaan memakai lagu domain publik/tradisional agar bebas hak cipta.
- Tuner di emulator: aktifkan *Extended controls > Microphone > Virtual microphone uses host audio input*. Paling akurat dicoba di HP asli.
- Password disimpan sebagai SHA-256 + salt acak (bukan teks asli).
