package com.zikir.app.data.engine

import com.zikir.app.data.model.AppLanguage

object NumberFormatter {
    private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun localizeDigits(input: String, language: AppLanguage): String {
        if (language == AppLanguage.ENGLISH) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(BANGLA_DIGITS[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatCountdown(totalSeconds: Long, language: AppLanguage): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val hours = safeSeconds / 3600
        val minutes = (safeSeconds % 3600) / 60
        val seconds = safeSeconds % 60
        val raw = String.format("%02d:%02d:%02d", hours, minutes, seconds)
        return localizeDigits(raw, language)
    }
}
