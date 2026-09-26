package com.phi.nance.service

/**
 * Shared transaction parsing logic used by both [ExpenseNotificationService]
 * (notification-based) and [SmsBroadcastReceiver] (SMS-based).
 *
 * Handles Indian banking patterns: UPI, NEFT, IMPS, RTGS, ATM, POS.
 * Also handles USD, EUR, GBP for international apps.
 */
object TransactionParser {

    data class ParseResult(
        val amount: Double,
        val merchant: String,
        val currency: String,
        val isExpense: Boolean,
        val rawText: String
    )

    // ── Skip filters ─────────────────────────────────────────────────────────
    private val skipPatterns = listOf(
        Regex("""\bOTP\b"""),
        Regex("""\b(?:PIN|MPIN|IPIN|TPIN)\b"""),
        Regex("""\bpassword\b""", RegexOption.IGNORE_CASE),
        Regex("""account.*(?:opened|created|activated)""", RegexOption.IGNORE_CASE),
        Regex("""\bKYC\b"""),
        Regex("""loan\s+(?:offer|emi|interest|due)""", RegexOption.IGNORE_CASE),
        Regex("""statement\s+(?:for|of|is)""", RegexOption.IGNORE_CASE),
        Regex("""balance\s+(?:is|:)\s*(?:INR|Rs\.?|₹)?\s*[\d,]+""", RegexOption.IGNORE_CASE),
    )

    // ── Credit vs debit ───────────────────────────────────────────────────────
    private val creditKeywords = listOf(
        "credited", "credit", "received", "refund", "cashback",
        "reward", "reversal", "reversed", "deposited", "added"
    )

    // Message must contain at least one of these to be considered financial
    private val financialSignals = listOf(
        "debited", "debit", "spent", "charged", "paid", "payment", "purchase",
        "withdrawn", "transfer", "credited", "credit", "received", "refund",
        "cashback", "₹", "inr", "rs.", "rs ", "upi", "neft", "imps", "rtgs",
        "\$", "€", "£", "usd", "eur", "gbp", "transaction", "pos ", "atm "
    )

    // ── Amount patterns (ordered: most specific → most general) ───────────────
    private val amountPatterns = listOf(
        // ₹1,234.50  |  INR 1,234  |  Rs. 500  |  Rs 1,000.00
        Regex("""(?:INR|Rs\.?|₹)\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "debited by Rs 500" / "charged INR 1,200.00" / "spent ₹250"
        Regex("""(?:debited?|charged?|spent|paid)\s+(?:by\s+)?(?:INR|Rs\.?|₹)\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "debited by 500" (no currency symbol, but keyword present)
        Regex("""(?:debited?|charged?)\s+by\s+([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "amount of INR 2500" / "amount Rs 500" / "amount of 300"
        Regex("""amount\s+of\s+(?:INR|Rs\.?|₹)?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "payment of Rs 1000" / "transfer of INR 500"
        Regex("""(?:payment|transfer)\s+of\s+(?:INR|Rs\.?|₹)?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "A/c XX1234 debited INR 500" / "a/c debited by Rs 200"
        Regex("""a/?c\b.*?(?:debited?|debit)\s+(?:by\s+)?(?:INR|Rs\.?|₹)?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // "Your account has been debited with 500"
        Regex("""debited\s+with\s+(?:INR|Rs\.?|₹)?\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // International: "$45.00"  /  "USD 1,234"  / "€ 99.99"
        Regex("""[$€£¥]\s*([\d,]+(?:\.\d{1,2})?)"""),
        Regex("""(?:USD|EUR|GBP|AUD|CAD|SGD)\s*([\d,]+(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
        // Fallback: debit keyword followed by any number within 25 chars
        Regex("""(?:debit|spent|charged)\D{0,25}([\d,]{2,}(?:\.\d{1,2})?)""", RegexOption.IGNORE_CASE),
    )

    // ── Merchant patterns (ordered: most reliable → fallback) ─────────────────
    private val merchantPatterns = listOf(
        // "at Swiggy" / "at HDFC ATM" / "to Zomato"
        Regex("""(?:\bat\b|\bto\b|@)\s+([A-Za-z][A-Za-z0-9 &'.@\-]{2,40})"""),
        // "UPI-user@bank" / "UPI: merchant"
        Regex("""UPI[:\s\-]+([A-Za-z0-9@._\-]{3,40})""", RegexOption.IGNORE_CASE),
        // "VPA: user@upi"
        Regex("""VPA[:\s]+([A-Za-z0-9@._\-]{3,40})""", RegexOption.IGNORE_CASE),
        // "Merchant: NAME"
        Regex("""(?:merchant|store)[:\s]+([A-Za-z][A-Za-z0-9 &'.\-]{2,40})""", RegexOption.IGNORE_CASE),
        // "trf to NAME" / "paid to NAME"
        Regex("""(?:trf|paid)\s+to\s+([A-Za-z][A-Za-z0-9 &'.\-]{2,30})""", RegexOption.IGNORE_CASE),
        // "towards NAME"
        Regex("""towards\s+([A-Za-z][A-Za-z0-9 &'.\-]{2,30})""", RegexOption.IGNORE_CASE),
        // "Info: NAME" — common in ICICI and Axis alerts
        Regex("""Info[:\s]+([A-Za-z][A-Za-z0-9 &'.\-@]{2,40})""", RegexOption.IGNORE_CASE),
    )

    // ─────────────────────────────────────────────────────────────────────────

    fun parse(text: String): ParseResult? {
        if (skipPatterns.any { it.containsMatchIn(text) }) return null
        val lower = text.lowercase()
        if (financialSignals.none { lower.contains(it) }) return null

        val amount = extractAmount(text) ?: return null
        val isExpense = creditKeywords.none { text.contains(it, ignoreCase = true) }
        val merchant = extractMerchant(text)
        val currency = detectCurrency(text)

        return ParseResult(
            amount    = amount,
            merchant  = merchant,
            currency  = currency,
            isExpense = isExpense,
            rawText   = text.take(260)
        )
    }

    private fun extractAmount(text: String): Double? {
        for (pattern in amountPatterns) {
            val raw = pattern.find(text)?.groupValues?.getOrNull(1)?.replace(",", "") ?: continue
            val value = raw.toDoubleOrNull() ?: continue
            if (value in 1.0..9_999_999.0) return value
        }
        return null
    }

    private fun extractMerchant(text: String): String {
        for (pattern in merchantPatterns) {
            val candidate = pattern.find(text)?.groupValues?.getOrNull(1)?.trim() ?: continue
            if (candidate.length < 3) continue
            if (candidate.lowercase().matches(Regex("""(?:your|the|a|an|this|my|our|bank)"""))) continue
            // Title-case the result
            return candidate.split(" ").joinToString(" ") { it.lowercase().replaceFirstChar(Char::uppercase) }
        }
        return "Transaction"
    }

    fun detectCurrency(text: String): String = when {
        text.contains("₹") ||
            text.contains("INR", ignoreCase = true) ||
            Regex("""Rs\.?\s*\d""", RegexOption.IGNORE_CASE).containsMatchIn(text) -> "₹"
        text.contains("$") || text.contains("USD", ignoreCase = true) -> "$"
        text.contains("€") || text.contains("EUR", ignoreCase = true) -> "€"
        text.contains("£") || text.contains("GBP", ignoreCase = true) -> "£"
        else -> "₹"
    }
}
