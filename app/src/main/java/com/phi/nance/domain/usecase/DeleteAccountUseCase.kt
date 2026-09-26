package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Account
import com.phi.nance.domain.repository.AccountRepository

class DeleteAccountUseCase(private val repo: AccountRepository) {
    suspend operator fun invoke(account: Account) = repo.delete(account)
}
