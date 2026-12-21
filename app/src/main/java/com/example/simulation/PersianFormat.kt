package com.example.simulation

import java.util.Locale

object PersianFormat {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun digits(value: String, usePersian: Boolean = true): String {
        if (!usePersian) return value
        val sb = StringBuilder(value.length)
        for (ch in value) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun int(value: Int, usePersian: Boolean = true): String = digits(value.toString(), usePersian)

    fun float(value: Float, decimals: Int = 1, usePersian: Boolean = true): String {
        val formatted = String.format(Locale.US, "%.${decimals}f", value)
        return digits(formatted, usePersian)
    }

    fun percent(fraction: Float, usePersian: Boolean = true): String {
        val pct = (fraction.coerceIn(0f, 1f) * 100f).toInt()
        return "${int(pct, usePersian)}٪"
    }
}
