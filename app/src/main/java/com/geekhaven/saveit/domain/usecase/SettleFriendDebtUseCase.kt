package com.phi.nance.domain.usecase

import com.phi.nance.domain.repository.FriendRepository

class SettleFriendDebtUseCase(private val repository: FriendRepository) {
    suspend operator fun invoke(friendId: Long) = repository.settleFriend(friendId)
}
