package com.phi.nance.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

// ── Shared data types ─────────────────────────────────────────────────────────

enum class DetectedExpenseSource { NOTIFICATION, SMS }

/**
 * A financial transaction detected from a notification or SMS.
 * Consumed by [NavGraph] to present the add-expense bottom sheet.
 */
data class DetectedExpense(
    val amount: Double,
    val merchant: String,
    val currency: String,
    val isExpense: Boolean,
    val rawText: String,
    val source: DetectedExpenseSource = DetectedExpenseSource.NOTIFICATION
)

/** Process-wide event bus. Both the notification listener and SMS receiver post here. */
object NotificationEventBus {
    private val _events = MutableSharedFlow<DetectedExpense>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()
    suspend fun emit(expense: DetectedExpense) = _events.emit(expense)
}

// ── Notification Listener ─────────────────────────────────────────────────────

/**
 * Reads posted notifications from banking and payment apps, parses financial
 * content, and emits to [NotificationEventBus].
 *
 * Requires: user grants notification access via Settings → App notifications.
 * Manifest: android:exported="true" with BIND_NOTIFICATION_LISTENER_SERVICE permission.
 */
class ExpenseNotificationService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // ── Known banking/payment package names ───────────────────────────────────
    private val bankingPackages = setOf(
        // ── UPI / Wallets ──────────────────────────────────────────────────
        "com.google.android.apps.nbu.paisa.user",   // Google Pay
        "net.one97.paytm",                           // Paytm
        "com.phonepe.app",                           // PhonePe
        "in.org.npci.upiapp",                        // BHIM
        "com.amazon.mShop.android.shopping",         // Amazon Pay
        "com.mobikwik_new",                          // MobiKwik
        "com.freecharge.android",                    // Freecharge
        "com.dreamplug.androidapp",                  // CRED
        "com.slice.app",                             // Slice
        "com.jupiter.app",                           // Jupiter Money
        "com.fi.app",                                // Fi Money
        "com.niyo.niyo",                             // Niyo
        "com.razorpay.payments.app",                 // Razorpay
        "com.snapmint.app",                          // Snapmint
        "com.lazyPay.android",                       // Lazy Pay
        "com.simpl.android",                         // Simpl
        // ── Indian Public Sector Banks ─────────────────────────────────────
        "com.sbi.lotusintouch",
        "com.sbi.SBIFreedomPlus",
        "com.onlinesbi.mobile.sbimobilelite",
        "com.pnb.mbanking",
        "com.boi.BankOfIndiaApp",
        "com.canara.bankingsolution",
        "com.unionbank.eChannelRetailBanking",
        "com.IndianBank.mobilebanking",
        "com.centralbankofindia",
        "com.bankofbaroda.mpassbook",
        "com.syndicat.mobile",
        "com.vijayabank.mobile",
        "com.iob.finacle.corp",
        // ── Indian Private Banks ───────────────────────────────────────────
        "com.csam.icici.bank.imobile",
        "com.icici.bank.go",
        "com.axis.mobile",
        "com.axisbank.acemobileapp",
        "com.hdfcbank.hdfcbankmobilebanking",
        "com.rbl.MoBank",
        "com.kotak.mobile.mobilebanking",
        "com.idfc.firstbank.mobilebanking",
        "com.indusind.mobile",
        "com.yesbankltd.yesmobile",
        "com.myairtelapp",          // Airtel Payments Bank
        "com.jiopay",
        "com.fino.bank.android",
        "com.digibank.android",     // DBS / Digibank
        // ── International Banks ────────────────────────────────────────────
        "com.citibank.mobile.in",
        "com.hsbc.hsbcnet",
        "com.sc.mobile",            // Standard Chartered
        "com.dbs.dbsin",
        "com.amex.pushnotifications",
        "com.barclays.bma.android",
        // ── Credit Card specific apps ──────────────────────────────────────
        "com.hdfc.bank.creditcard",
        "com.icicibank.icicicreditcard",
        "com.sbicard.application",
        "com.onecard.app",
    )

    // Messaging apps: only process if content has financial signals
    private val messagingPackages = setOf(
        "com.samsung.android.messaging",
        "com.google.android.apps.messaging",
        "com.android.mms",
        "org.thoughtcrime.securesms",   // Signal
        "com.whatsapp",
    )

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg           = sbn.packageName ?: return
        val isBankingApp  = pkg in bankingPackages
        val isMessagingApp = pkg in messagingPackages
        if (!isBankingApp && !isMessagingApp) return

        val extras  = sbn.notification?.extras ?: return
        val title   = extras.getString("android.title") ?: ""
        val text    = extras.getCharSequence("android.text")?.toString() ?: ""
        val bigText = extras.getCharSequence("android.bigText")?.toString() ?: ""
        val fullText = "$title $text $bigText".trim()
        if (fullText.isBlank()) return

        val result = TransactionParser.parse(fullText) ?: return

        scope.launch {
            NotificationEventBus.emit(
                DetectedExpense(
                    amount    = result.amount,
                    merchant  = result.merchant,
                    currency  = result.currency,
                    isExpense = result.isExpense,
                    rawText   = result.rawText,
                    source    = DetectedExpenseSource.NOTIFICATION
                )
            )
        }
    }
}
