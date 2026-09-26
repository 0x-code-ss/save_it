package com.phi.nance.domain.usecase

import com.phi.nance.domain.repository.AccountRepository

class GetAccountsUseCase(private val repo: AccountRepository) {
    operator fun invoke() = repo.getAll()
}
