package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.repository.TransactionRepository

class AddTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction): Long =
        repository.addTransaction(transaction)
}
