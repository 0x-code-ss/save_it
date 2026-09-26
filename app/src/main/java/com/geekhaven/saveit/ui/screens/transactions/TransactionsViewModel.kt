package com.geekhaven.saveit.ui.screens.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geekhaven.saveit.data.datastore.PreferencesDataStore
import com.geekhaven.saveit.data.datastore.UserPreferences
import com.geekhaven.saveit.domain.model.Transaction
import com.geekhaven.saveit.domain.usecase.DeleteTransactionUseCase
import com.geekhaven.saveit.domain.usecase.GetTransactionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TransactionsTab { LIST, CALENDAR }

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val groupedByDate: Map<String, List<Transaction>> = emptyMap(),
    val selectedTab: TransactionsTab = TransactionsTab.LIST,
    val selectedCalendarYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedCalendarMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val selectedDay: Int? = null,
    val dayTransactions: List<Transaction> = emptyList(),
    val currency: String = "USD"
)

class TransactionsViewModel(
    private val getTransactions: GetTransactionsUseCase,
    private val deleteTransaction: DeleteTransactionUseCase,
    private val preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(TransactionsTab.LIST)
    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val _selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH))
    private val _selectedDay = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<TransactionsUiState> = combine(
        getTransactions(),
        preferencesDataStore.userPreferences,
        _selectedTab,
        _selectedYear,
        _selectedMonth,
        _selectedDay
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val transactions = args[0] as List<Transaction>
        val prefs = args[1] as UserPreferences
        val tab = args[2] as TransactionsTab
        val year = args[3] as Int
        val month = args[4] as Int
        val day = args[5] as Int?

        val dateFormat = SimpleDateFormat("EEEE, d MMM yyyy", Locale.getDefault())
        val grouped = transactions.groupBy { tx ->
            dateFormat.format(Date(tx.timestamp))
        }

        val dayTx = if (day != null) {
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = cal.timeInMillis
            cal.add(Calendar.DAY_OF_MONTH, 1)
            val end = cal.timeInMillis
            transactions.filter { it.timestamp in start until end }
        } else emptyList()

        TransactionsUiState(
            transactions = transactions,
            groupedByDate = grouped,
            selectedTab = tab,
            selectedCalendarYear = year,
            selectedCalendarMonth = month,
            selectedDay = day,
            dayTransactions = dayTx,
            currency = prefs.currency
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    fun selectTab(tab: TransactionsTab) { _selectedTab.value = tab }

    fun previousMonth() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            add(Calendar.MONTH, -1)
        }
        _selectedYear.value = cal.get(Calendar.YEAR)
        _selectedMonth.value = cal.get(Calendar.MONTH)
        _selectedDay.value = null
    }

    fun nextMonth() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _selectedYear.value)
            set(Calendar.MONTH, _selectedMonth.value)
            add(Calendar.MONTH, 1)
        }
        _selectedYear.value = cal.get(Calendar.YEAR)
        _selectedMonth.value = cal.get(Calendar.MONTH)
        _selectedDay.value = null
    }

    fun selectDay(day: Int) {
        _selectedDay.value = if (_selectedDay.value == day) null else day
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch { deleteTransaction.invoke(transaction) }
    }

    fun getDaysWithTransactions(year: Int, month: Int, transactions: List<Transaction>): Set<Int> {
        val cal = Calendar.getInstance()
        return transactions.filter { tx ->
            cal.timeInMillis = tx.timestamp
            cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month
        }.map { tx ->
            cal.timeInMillis = tx.timestamp
            cal.get(Calendar.DAY_OF_MONTH)
        }.toSet()
    }

    fun getHourlyBreakdown(transactions: List<Transaction>): Map<Int, List<Transaction>> {
        val cal = Calendar.getInstance()
        return transactions.groupBy { tx ->
            cal.timeInMillis = tx.timestamp
            cal.get(Calendar.HOUR_OF_DAY)
        }
    }
}
