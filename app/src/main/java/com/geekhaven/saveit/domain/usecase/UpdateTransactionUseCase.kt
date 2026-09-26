package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.repository.TransactionRepository

class UpdateTransactionUseCase(private val repository: TransactionRepository) {
    suspend operator fun invoke(transaction: Transaction) =
        repository.updateTransaction(transaction)
}
