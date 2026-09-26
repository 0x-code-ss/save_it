package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Category
import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.model.TransactionType

/**
 * Parses quick-entry strings into a Transaction.
 * Tokens can appear in any order:
 *   amount  — one or more digits, optional decimal, optional leading minus
 *   #tag    — word prefixed with # maps to a Category
 *   name    — everything else, joined with spaces
 *
 * Examples:
 *   "120 pizza #food"     → expense ₹120  "pizza"   FOOD
 *   "pizza 120 #food"     → expense ₹120  "pizza"   FOOD
 *   "#food pizza 120"     → expense ₹120  "pizza"   FOOD
 *   "salary 5000 #income" → income  ₹5000 "salary"  OTHER  (type=INCOME, #income is not a category)
 *   "-500 refund"         → income  ₹500  "refund"  OTHER
 *   "120"                 → expense ₹120  "Expense" OTHER
 */
class ParseQuickEntryUseCase {

    private val numberPattern = Regex("""^-?\d+(?:\.\d+)?$""")

    data class ParseResult(val transaction: Transaction, val error: String? = null)

    operator fun invoke(input: String): ParseResult? {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return null

        var amountRaw: String? = null
        var categorySlug: String? = null
        val nameParts = mutableListOf<String>()

        for (token in trimmed.split(Regex("""\s+"""))) {
            when {
                token.startsWith("#") -> {
                    // Last #tag wins if user types more than one
                    val slug = token.removePrefix("#")
                    if (slug.isNotBlank()) categorySlug = slug
                }
                token.matches(numberPattern) -> {
                    // First number is the amount; subsequent numbers become part of name
                    if (amountRaw == null) amountRaw = token else nameParts += token
                }
                else -> nameParts += token
            }
        }

        val amount = amountRaw?.toDoubleOrNull() ?: return ParseResult(
            transaction = Transaction(amount = 0.0, title = trimmed, category = Category.OTHER.name.lowercase()),
            error = "Add an amount — e.g. coffee 120 #food"
        )

        val absAmount = Math.abs(amount)
        val isIncomeSlug = categorySlug?.lowercase() == "income"
        val category = when {
            categorySlug.isNullOrBlank() || isIncomeSlug -> Category.OTHER
            else -> Category.fromSlug(categorySlug)
        }
        val type = if (isIncomeSlug || amount < 0) TransactionType.INCOME else TransactionType.EXPENSE
        val title = nameParts.joinToString(" ").ifBlank { if (type == TransactionType.INCOME) "Income" else "Expense" }

        return ParseResult(
            transaction = Transaction(
                amount   = absAmount,
                title    = title,
                category = category.name.lowercase(),
                type     = type
            )
        )
    }
}
