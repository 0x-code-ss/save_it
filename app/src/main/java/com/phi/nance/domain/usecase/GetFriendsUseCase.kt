package com.phi.nance.domain.usecase

import com.phi.nance.domain.model.Friend
import com.phi.nance.domain.repository.FriendRepository
import kotlinx.coroutines.flow.Flow

class GetFriendsUseCase(private val repository: FriendRepository) {
    operator fun invoke(): Flow<List<Friend>> = repository.getAllFriends()
}
