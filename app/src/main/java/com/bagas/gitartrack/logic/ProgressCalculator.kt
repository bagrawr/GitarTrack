package com.bagas.gitartrack.logic

import com.bagas.gitartrack.data.PracticeLog
import java.time.LocalDate

data class DayMinutes(val label: String, val minutes: Int)

data class ProgressSummary(
    val totalMinutes: Int,
    val totalSessions: Int,
    val streak: Int,
    val level: String,
    val last7Days: List<DayMinutes>,
    val monthMinutes: Int,
    val chordMastered: Int,
    val chordTotal: Int
) {
    val chordPercent: Int
        get() = if (chordTotal == 0) 0 else chordMastered * 100 / chordTotal
}

object ProgressCalculator {

    private val dayLabels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    fun compute(
        logs: List<PracticeLog>,
        chordMastered: Int,
        chordTotal: Int,
        today: LocalDate = LocalDate.now()
    ): ProgressSummary {
        val parsed: List<Pair<LocalDate, PracticeLog>> = logs.mapNotNull { log ->
            val d = try {
                LocalDate.parse(log.practiceDate)
            } catch (e: Exception) {
                null
            }
            if (d == null) null else Pair(d, log)
        }

        val totalMinutes = logs.sumOf { it.durationMinutes }

        // Streak = jumlah HARI berturut-turut (bukan jumlah entri).
        val dates: Set<LocalDate> = parsed.map { it.first }.toSet()
        var cursor = if (dates.contains(today)) today else today.minusDays(1)
        var streak = 0
        while (dates.contains(cursor)) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val last7 = (6 downTo 0).map { offset ->
            val day = today.minusDays(offset.toLong())
            val minutes = parsed.filter { it.first == day }.sumOf { it.second.durationMinutes }
            DayMinutes(dayLabels[day.dayOfWeek.value - 1], minutes)
        }

        val monthMinutes = parsed
            .filter { it.first.year == today.year && it.first.monthValue == today.monthValue }
            .sumOf { it.second.durationMinutes }

        return ProgressSummary(
            totalMinutes = totalMinutes,
            totalSessions = logs.size,
            streak = streak,
            level = levelFor(totalMinutes),
            last7Days = last7,
            monthMinutes = monthMinutes,
            chordMastered = chordMastered,
            chordTotal = chordTotal
        )
    }

    fun levelFor(totalMinutes: Int): String = when {
        totalMinutes < 300 -> "Pemula"
        totalMinutes < 1200 -> "Pemula Lanjut"
        totalMinutes < 3000 -> "Menengah"
        else -> "Mahir"
    }
}

object Formatters {
    private val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun duration(minutes: Int): String {
        return if (minutes < 60) "$minutes mnt"
        else if (minutes % 60 == 0) "${minutes / 60} jam"
        else "${minutes / 60} j ${minutes % 60} mnt"
    }

    fun date(d: LocalDate): String = "${d.dayOfMonth} ${months[d.monthValue - 1]} ${d.year}"

    fun dateFromIso(iso: String): String = try {
        date(LocalDate.parse(iso))
    } catch (e: Exception) {
        iso
    }
}
