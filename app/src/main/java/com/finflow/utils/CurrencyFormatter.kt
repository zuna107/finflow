package com.finflow.utils

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {
    fun formatIdr(
        amount: Double,
        showSign: Boolean = false,
        useDotSeparator: Boolean = true
    ): String {
        val rounded = abs(amount).roundToLong()
        val locale = if (useDotSeparator) Locale.forLanguageTag("id-ID") else Locale.US
        val formattedNumber = NumberFormat.getNumberInstance(locale).format(rounded)
        val prefix = when {
            amount < 0 -> "-Rp "
            showSign && amount > 0 -> "+Rp "
            else -> "Rp "
        }
        return "$prefix$formattedNumber"
    }

    fun formatSignedIdr(
        amount: Double,
        isPositivePrefix: Boolean,
        useDotSeparator: Boolean = false
    ): String {
        val rounded = abs(amount).roundToLong()
        val locale = if (useDotSeparator) Locale.forLanguageTag("id-ID") else Locale.US
        val formattedNumber = NumberFormat.getNumberInstance(locale).format(rounded)
        val sign = if (isPositivePrefix) "+" else "-"
        return "${sign}Rp $formattedNumber"
    }

    fun formatCompactIdr(amount: Double): String {
        val absVal = abs(amount)
        return when {
            absVal >= 1_000_000 -> {
                val millions = absVal / 1_000_000.0
                val text = if (millions % 1.0 == 0.0) {
                    String.format(Locale.US, "%.0fM", millions)
                } else {
                    val twoDec = String.format(Locale.US, "%.2f", millions).trimEnd('0').trimEnd('.')
                    "${twoDec}M"
                }
                text
            }
            absVal >= 1_000 -> {
                val thousands = absVal / 1_000.0
                val text = if (thousands % 1.0 == 0.0) {
                    String.format(Locale.US, "%.0f", thousands)
                } else {
                    String.format(Locale.US, "%.1f", thousands).trimEnd('0').trimEnd('.')
                }
                "${text}k"
            }
            else -> absVal.roundToLong().toString()
        }
    }

    fun parseIdrInput(input: String): Double {
        val digitsOnly = input.filter { it.isDigit() }
        return digitsOnly.toDoubleOrNull() ?: 0.0
    }

    fun formatDigitsWithDots(digits: String): String {
        val clean = digits.filter { it.isDigit() }
        if (clean.isEmpty()) return ""
        val sb = StringBuilder(clean.length + clean.length / 3)
        for (i in clean.indices) {
            if (i > 0 && (clean.length - i) % 3 == 0) {
                sb.append('.')
            }
            sb.append(clean[i])
        }
        return sb.toString()
    }

    fun symbolFor(currencyCode: String): String = when (currencyCode.trim().uppercase()) {
        "USD" -> "$"
        "SGD" -> "S$"
        "EUR" -> "€"
        else -> "Rp"
    }
}
