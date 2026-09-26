package com.phi.nance.data.repository

import com.phi.nance.data.local.dao.TransactionDao
import com.phi.nance.data.local.entity.TransactionEntity
import com.phi.nance.domain.model.Transaction
import com.phi.nance.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TransactionRepositoryImpl(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun getAllTransactions(): Flow<List<Transaction>> =
        dao.getAllTransactions().map { list -> list.map { it.toDomain() } }

    override fun getTransactionsByDateRange(start: Long, end: Long): Flow<List<Transaction>> =
        dao.getTransactionsByDateRange(start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun addTransaction(transaction: Transaction): Long =
        dao.insert(TransactionEntity.fromDomain(transaction))

    override suspend fun deleteTransaction(transaction: Transaction) =
        dao.delete(TransactionEntity.fromDomain(transaction))

    override suspend fun updateTransaction(transaction: Transaction) =
        dao.update(TransactionEntity.fromDomain(transaction))
}
