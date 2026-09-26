package com.phi.nance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.phi.nance.domain.model.Friend

@Entity(tableName = "friends")
data class FriendEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amountOwed: Double,
    val note: String,
    val createdAt: Long,
    val settled: Boolean
) {
    fun toDomain() = Friend(
        id          = id,
        name        = name,
        amountOwed  = amountOwed,
        note        = note,
        createdAt   = createdAt,
        settled     = settled
    )

    companion object {
        fun fromDomain(f: Friend) = FriendEntity(
            id          = f.id,
            name        = f.name,
            amountOwed  = f.amountOwed,
            note        = f.note,
            createdAt   = f.createdAt,
            settled     = f.settled
        )
    }
}
