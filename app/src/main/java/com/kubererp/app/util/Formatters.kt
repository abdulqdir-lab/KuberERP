package com.kubererp.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object Formatters {
    // Indian currency format: ₹1,23,456.00
    fun formatIndianCurrency(amount: Double): String {
        val absAmount = kotlin.math.abs(amount)
        val isNegative = amount < 0

        if (absAmount < 1000) {
            val formatted = String.format(Locale.US, "%.2f", absAmount)
            return if (isNegative) "-₹$formatted" else "₹$formatted"
        }

        val intPart = absAmount.toLong()
        val decPart = String.format(Locale.US, "%.2f", absAmount - intPart).substring(1) // .xx

        val lastThree = (intPart % 1000).toString()
        var remaining = intPart / 1000
        val parts = mutableListOf<String>()
        while (remaining > 0) {
            parts.add(0, (remaining % 100).toString().let { if (parts.isNotEmpty() || remaining / 100 > 0) it.padStart(2, '0') else it })
            remaining /= 100
        }
        // Fix: handle the parts properly
        val result = buildString {
            if (parts.isNotEmpty()) {
                append(parts.joinToString(","))
                append(",")
            }
            append(lastThree.padStart(3, '0'))
            append(decPart)
        }
        // Remove leading zeros
        val trimmed = result.trimStart('0').let { if (it.startsWith(",")) it.substring(1) else it }
            .let { if (it.startsWith(".")) "0$it" else it }

        return if (isNegative) "-₹$trimmed" else "₹$trimmed"
    }

    // Simple format without symbol
    fun formatAmount(amount: Double): String {
        return String.format(Locale.US, "%.2f", amount)
    }

    // Balance display: ₹X Dr (Rose) or ₹X Cr (Emerald)
    fun formatBalance(amount: Double): Pair<String, Boolean> {
        return if (amount >= 0) {
            Pair("₹${formatAmount(amount)} Dr", true) // isDr = true (Rose)
        } else {
            Pair("₹${formatAmount(kotlin.math.abs(amount))} Cr", false) // isDr = false (Emerald)
        }
    }

    fun roundOff(exactTotal: Double): Double {
        return kotlin.math.round(exactTotal) - exactTotal
    }
}
