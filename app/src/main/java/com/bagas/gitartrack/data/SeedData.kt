package com.bagas.gitartrack.data

/**
 * Data awal: 10 chord dasar dan lagu domain publik / tradisional.
 * Kode diagram = fret untuk senar 6 (E rendah) sampai senar 1 (e tinggi). x = senar tidak dipetik.
 */
object SeedData {

    val chords: List<Chord> = listOf(
        Chord(chordName = "C", diagramPath = "x,3,2,0,1,0",
            description = "C Mayor. Chord pertama yang biasanya dipelajari. Jari 3 di senar 5 fret 3, jari 2 di senar 4 fret 2, jari 1 di senar 2 fret 1. Petik dari senar 5 ke bawah."),
        Chord(chordName = "D", diagramPath = "x,x,0,2,3,2",
            description = "D Mayor. Tiga jari membentuk segitiga kecil di fret 2-3 pada tiga senar tertinggi. Petik dari senar 4 ke bawah."),
        Chord(chordName = "E", diagramPath = "0,2,2,1,0,0",
            description = "E Mayor. Jari 2 dan 3 di fret 2 senar 5 dan 4, jari 1 di senar 3 fret 1. Semua enam senar dipetik."),
        Chord(chordName = "F", diagramPath = "1,3,3,2,1,1",
            description = "F Mayor (barre). Jari telunjuk menekan semua senar di fret 1. Dikenal sulit untuk pemula, latih secara bertahap."),
        Chord(chordName = "G", diagramPath = "3,2,0,0,0,3",
            description = "G Mayor. Jari 2 di senar 6 fret 3, jari 1 di senar 5 fret 2, dan jari 3 atau 4 di senar 1 fret 3."),
        Chord(chordName = "A", diagramPath = "x,0,2,2,2,0",
            description = "A Mayor. Tiga jari berjajar di fret 2 pada senar 4, 3, dan 2. Petik dari senar 5 ke bawah."),
        Chord(chordName = "B", diagramPath = "x,2,4,4,4,2",
            description = "B Mayor (barre). Telunjuk menekan fret 2 senar 5 sampai 1, tiga jari lain di fret 4 senar 4, 3, dan 2."),
        Chord(chordName = "Am", diagramPath = "x,0,2,2,1,0",
            description = "A minor. Mirip bentuk E Mayor yang digeser satu senar ke bawah. Terdengar sendu dan sering dipakai bersama C dan G."),
        Chord(chordName = "Dm", diagramPath = "x,x,0,2,3,1",
            description = "D minor. Jari 1 di senar 1 fret 1, jari 2 di senar 3 fret 2, jari 3 di senar 2 fret 3. Petik dari senar 4 ke bawah."),
        Chord(chordName = "Em", diagramPath = "0,2,2,0,0,0",
            description = "E minor. Chord termudah: hanya dua jari di fret 2 senar 5 dan 4. Semua enam senar dipetik.")
    )

    val songs: List<Song> = listOf(
        Song(
            title = "Twinkle Twinkle Little Star",
            artist = "Lagu Anak Tradisional",
            lyrics = "Twinkle, twinkle, little star\n" +
                "How I wonder what you are\n" +
                "Up above the world so high\n" +
                "Like a diamond in the sky\n" +
                "Twinkle, twinkle, little star\n" +
                "How I wonder what you are",
            chordText = "C    F    C\nF    C    G\nC    F    C\nF    C    G\nC    F    C\nF    C    G    C"
        ),
        Song(
            title = "Happy Birthday",
            artist = "Lagu Tradisional",
            lyrics = "Happy birthday to you\n" +
                "Happy birthday to you\n" +
                "Happy birthday dear friend\n" +
                "Happy birthday to you",
            chordText = "C         G\nG         C\nC         F\nC    G    C"
        ),
        Song(
            title = "Amazing Grace",
            artist = "John Newton (Domain Publik)",
            lyrics = "Amazing grace, how sweet the sound\n" +
                "That saved a wretch like me\n" +
                "I once was lost, but now am found\n" +
                "Was blind, but now I see",
            chordText = "G         C        G\nG         D\nG         C        G\nG         D        G"
        ),
        Song(
            title = "Cublak-Cublak Suweng",
            artist = "Lagu Daerah Jawa",
            lyrics = "Cublak-cublak suweng\n" +
                "Suwenge ting gelenter\n" +
                "Mambu ketundhung gudel\n" +
                "Pak empong lera-lera\n" +
                "Sapa ngguyu ndelikake\n" +
                "Sir, sir pong dhele gosong\n" +
                "Sir, sir pong dhele gosong",
            chordText = "Am        Em\nAm        Em\nAm        Dm\nAm        Em\nAm        Dm\nEm        Am\nEm        Am"
        ),
        Song(
            title = "Ibu Kita Kartini",
            artist = "W.R. Supratman",
            lyrics = "Ibu kita Kartini, putri sejati\n" +
                "Putri Indonesia, harum namanya\n" +
                "Ibu kita Kartini, pendekar bangsa\n" +
                "Pendekar kaumnya untuk merdeka\n" +
                "Wahai ibu kita Kartini\n" +
                "Putri yang mulia\n" +
                "Sungguh besar cita-citanya\n" +
                "Bagi Indonesia",
            chordText = "C         G\nC         G\nC         F\nC    G    C\nF         C\nG         C\nF         C\nG    C"
        ),
        Song(
            title = "Naik-Naik ke Puncak Gunung",
            artist = "Lagu Anak Indonesia",
            lyrics = "Naik-naik ke puncak gunung\n" +
                "Tinggi-tinggi sekali\n" +
                "Kiri kanan kulihat saja\n" +
                "Banyak pohon cemara\n" +
                "Kiri kanan kulihat saja\n" +
                "Banyak pohon cemara",
            chordText = "C         F\nC         G\nC         F\nC    G    C\nC         F\nC    G    C"
        )
    )
}
