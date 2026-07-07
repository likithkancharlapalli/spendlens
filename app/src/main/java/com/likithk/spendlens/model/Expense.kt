package com.likithk.spendlens.model

import java.time.LocalDate

/**
 * Money is stored as integer cents. Doubles are never used for amounts:
 * floating-point money drifts, and a spend-management tool that is off by a
 * cent is a spend-management tool nobody trusts.
 */
@JvmInline
value class Cents(val value: Long) {
    init {
        require(value >= 0) { "Amounts are non-negative; refunds are modeled separately." }
    }

    operator fun plus(other: Cents) = Cents(value + other.value)

    /** Formats as dollars, e.g. 123456 -> "$1,234.56". */
    fun format(): String {
        val dollars = value / 100
        val cents = value % 100
        return "$%,d.%02d".format(dollars, cents)
    }

    companion object {
        val ZERO = Cents(0)

        /**
         * Parses user input like "12.50", "12", or "$1,204.99" into cents.
         * Returns null for anything ambiguous rather than guessing — bad
         * money input should be rejected, not rounded.
         */
        fun parse(input: String): Cents? {
            val cleaned = input.trim().removePrefix("$").replace(",", "")
            if (cleaned.isEmpty()) return null
            val parts = cleaned.split(".")
            if (parts.size > 2) return null
            val dollars = parts[0].toLongOrNull() ?: return null
            if (dollars < 0) return null
            val centsPart = when {
                parts.size == 1 -> 0L
                parts[1].length == 1 -> (parts[1].toLongOrNull() ?: return null) * 10
                parts[1].length == 2 -> parts[1].toLongOrNull() ?: return null
                else -> return null
            }
            if (centsPart < 0) return null
            return Cents(dollars * 100 + centsPart)
        }
    }
}

enum class Category(val label: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    SOFTWARE("Software"),
    TRAVEL("Travel"),
    OFFICE("Office"),
    OTHER("Other"),
}

data class Expense(
    val id: Long,
    val merchant: String,
    val amount: Cents,
    val category: Category,
    val date: LocalDate,
)
