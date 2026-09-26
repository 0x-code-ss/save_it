package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Friend
import com.phi.nance.domain.repository.FriendRepository

class AddFriendUseCase(private val repository: FriendRepository) {
    suspend operator fun invoke(friend: Friend): Long = repository.addFriend(friend)
}
