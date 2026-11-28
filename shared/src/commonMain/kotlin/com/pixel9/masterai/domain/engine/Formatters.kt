package com.pixel9.masterai.domain.engine

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Multiplatform numeric formatting helpers without JVM-only dependencies.
 */
object Formatters {
    fun formatDecimal(value: Double, decimals: Int = 2): String {
        val factor = when (decimals) {
            0 -> 1.0
            1 -> 10.0
            2 -> 100.0
            else -> 1000.0
        }
        val rounded = (value * factor).roundToInt() / factor
        val sign = if (rounded < 0) "-" else ""
        val absVal = abs(rounded)
        val whole = absVal.toLong()
        if (decimals == 0) return "$sign${withThousands(whole)}"
        val frac = ((absVal - whole) * factor).roundToInt().toString().padStart(decimals, '0')
        return "$sign${withThousands(whole)}.$frac"
    }

    fun formatUsd(value: Double): String = "$" + formatDecimal(value, if (abs(value) >= 1000) 0 else 2)

    private fun withThousands(number: Long): String {
        val raw = number.toString()
        if (raw.length <= 3) return raw
        val sb = StringBuilder()
        var count = 0
        for (i in raw.length - 1 downTo 0) {
            sb.append(raw[i])
            count++
            if (count % 3 == 0 && i != 0) sb.append(',')
        }
        return sb.reverse().toString()
    }
}
