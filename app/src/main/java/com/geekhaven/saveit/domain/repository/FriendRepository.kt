package com.phi.nance.domain.repository

import com.phi.nance.domain.model.Friend
import kotlinx.coroutines.flow.Flow

interface FriendRepository {
    fun getAllFriends(): Flow<List<Friend>>
    suspend fun addFriend(friend: Friend): Long
    suspend fun updateFriend(friend: Friend)
    suspend fun deleteFriend(friend: Friend)
    suspend fun settleFriend(id: Long)
}
