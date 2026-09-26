package com.phi.nance.data.repository

import com.phi.nance.data.local.dao.FriendDao
import com.phi.nance.data.local.entity.FriendEntity
import com.phi.nance.domain.model.Friend
import com.phi.nance.domain.repository.FriendRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FriendRepositoryImpl(private val dao: FriendDao) : FriendRepository {

    override fun getAllFriends(): Flow<List<Friend>> =
        dao.getAllFriends().map { list -> list.map { it.toDomain() } }

    override suspend fun addFriend(friend: Friend): Long =
        dao.insert(FriendEntity.fromDomain(friend))

    override suspend fun updateFriend(friend: Friend) =
        dao.update(FriendEntity.fromDomain(friend))

    override suspend fun deleteFriend(friend: Friend) =
        dao.delete(FriendEntity.fromDomain(friend))

    override suspend fun settleFriend(id: Long) =
        dao.settle(id)
}
