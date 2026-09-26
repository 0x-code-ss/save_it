package com.phi.nance.domain.repository

import com.phi.nance.domain.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun getAll(): Flow<List<Account>>
    suspend fun insert(account: Account): Long
    suspend fun delete(account: Account)
}
