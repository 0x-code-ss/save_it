package com.phi.nance.data.repository

import com.phi.nance.data.local.dao.AccountDao
import com.phi.nance.data.local.entity.AccountEntity
import com.phi.nance.domain.model.Account
import com.phi.nance.domain.repository.AccountRepository
import kotlinx.coroutines.flow.map

class AccountRepositoryImpl(private val dao: AccountDao) : AccountRepository {
    override fun getAll() = dao.getAll().map { list -> list.map { it.toDomain() } }
    override suspend fun insert(account: Account) = dao.insert(AccountEntity.fromDomain(account))
    override suspend fun delete(account: Account) = dao.delete(AccountEntity.fromDomain(account))
}
