package com.finflow.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.finflow.utils.CurrencyFormatter

class CurrencyVisualTransformation(
    private val prefix: String = "Rp "
) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        if (digits.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val grouped = CurrencyFormatter.formatDigitsWithDots(digits)
        val formatted = "$prefix$grouped"
        val totalDots = (digits.length - 1).coerceAtLeast(0) / 3

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, digits.length)
                val rightDigits = digits.length - safeOffset
                val dotsRight = if (rightDigits == 0) 0 else (rightDigits - 1) / 3
                val dotsLeft = (totalDots - dotsRight).coerceAtLeast(0)
                return (prefix.length + safeOffset + dotsLeft).coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= prefix.length) return 0
                val localEnd = (offset - prefix.length).coerceIn(0, grouped.length)
                var count = 0
                for (i in 0 until localEnd) {
                    if (grouped[i].isDigit()) count++
                }
                return count.coerceIn(0, digits.length)
            }
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
