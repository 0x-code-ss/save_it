package com.phi.nance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.phi.nance.data.local.entity.FriendEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {

    @Query("SELECT * FROM friends ORDER BY settled ASC, createdAt DESC")
    fun getAllFriends(): Flow<List<FriendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FriendEntity): Long

    @Update
    suspend fun update(entity: FriendEntity)

    @Delete
    suspend fun delete(entity: FriendEntity)

    @Query("UPDATE friends SET settled = 1 WHERE id = :id")
    suspend fun settle(id: Long)

    @Query("SELECT * FROM friends WHERE id = :id")
    suspend fun getById(id: Long): FriendEntity?
}
