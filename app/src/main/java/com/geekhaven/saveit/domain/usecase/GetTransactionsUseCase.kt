package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow

class GetTransactionsUseCase(private val repository: TransactionRepository) {
    operator fun invoke(): Flow<List<Transaction>> = repository.getAllTransactions()

    fun byDateRange(start: Long, end: Long): Flow<List<Transaction>> =
        repository.getTransactionsByDateRange(start, end)
}
