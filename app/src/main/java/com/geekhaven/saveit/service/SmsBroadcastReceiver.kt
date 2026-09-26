package com.phi.nance.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives incoming SMS broadcasts and parses banking messages into expense events.
 *
 * Works without READ_SMS permission: the SMS_RECEIVED ordered broadcast delivers
 * the full PDU payload directly, so fresh messages can be read without accessing
 * the SMS content provider.
 *
 * Requires RECEIVE_SMS permission (declared in AndroidManifest).
 */
class SmsBroadcastReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Known 6-char alpha sender IDs from Indian banks/payment services.
    // These appear as the "originatingAddress" for SMS sent via the short-code route.
    // Prefixes like "VM-", "BZ-", "AD-" are stripped before matching.
    private val knownBankCodes = setOf(
        // SBI
        "SBIINB", "SBIXXX", "SBIRWD", "SBIPSG",
        // HDFC
        "HDFCBK", "HDFCBN", "HDFCCC",
        // ICICI
        "ICICIB", "ICICCI",
        // Axis
        "AXISBK", "AXISBANKB",
        // Kotak
        "KOTAKB", "KOTAKM",
        // PNB
        "PNBSMS", "PNBANK",
        // BOI / BOB / Canara / Union
        "BOIIND", "BOBIMP", "CANBNK", "UNIONB",
        // IndusInd / Yes / RBL / IDFC
        "INDUSB", "YESBK", "RBLBNK", "IDFCFB",
        // Central / Indian / IOB
        "CNTBNK", "INDBNK", "IOBSMS",
        // Payments & UPI
        "PAYTMB", "PHNEPE", "GOOGPE", "AMZPAY",
        "CREDBN", "JUPBNK", "FIBANK", "AIRBNK",
        "JIOPAY", "MOBIKW", "FREECHARGE",
        // International
        "CITIBK", "HSBCIN", "SCBINB", "DBSBNK",
        "AMEXIN", "BARCLY",
    )

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return

        // Multi-part SMS: group message parts by sender, reconstruct full body
        val grouped = messages.groupBy { it.originatingAddress }

        grouped.forEach { (sender, parts) ->
            if (!isLikelyBankSender(sender)) return@forEach

            val body = parts.joinToString("") { it.messageBody ?: "" }.trim()
            if (body.isBlank()) return@forEach

            val result = TransactionParser.parse(body) ?: return@forEach

            scope.launch {
                NotificationEventBus.emit(
                    DetectedExpense(
                        amount    = result.amount,
                        merchant  = result.merchant,
                        currency  = result.currency,
                        isExpense = result.isExpense,
                        rawText   = result.rawText,
                        source    = DetectedExpenseSource.SMS
                    )
                )
            }
        }
    }

    /**
     * Returns true if the sender address looks like a banking short code.
     *
     * Strategy:
     * 1. Strip VM-/BZ-/AD- operator prefixes, then check against [knownBankCodes].
     * 2. Accept any alpha sender between 4–11 chars (not a full 10-digit mobile
     *    number) — catches smaller banks not in the static list.
     */
    private fun isLikelyBankSender(sender: String?): Boolean {
        if (sender == null) return false
        val stripped = sender.uppercase().replace(Regex("""^[A-Z]{2}-"""), "")
        if (stripped in knownBankCodes) return true
        // Any short alphanumeric sender that is NOT a pure digit phone number
        if (sender.length in 4..11 && !sender.all { it.isDigit() }) return true
        return false
    }
}
