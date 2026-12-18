package com.bagas.gitartrack.logic

data class GuitarString(val number: Int, val name: String, val hz: Double)

object GuitarTuning {

    /** Senar standar E-A-D-G-B-E (senar 6 sampai 1). */
    val strings = listOf(
        GuitarString(6, "E", 82.41),
        GuitarString(5, "A", 110.00),
        GuitarString(4, "D", 146.83),
        GuitarString(3, "G", 196.00),
        GuitarString(2, "B", 246.94),
        GuitarString(1, "E", 329.63)
    )

    fun nearestString(freq: Float): GuitarString =
        strings.minByOrNull { Math.abs(centsOff(freq, it.hz)) } ?: strings[0]

    fun centsOff(freq: Float, target: Double): Double =
        1200.0 * Math.log(freq.toDouble() / target) / Math.log(2.0)
}
