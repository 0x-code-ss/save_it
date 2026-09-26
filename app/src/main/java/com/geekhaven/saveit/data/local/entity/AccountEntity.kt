package com.phi.nance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.phi.nance.domain.model.Account

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorIndex: Int,
    val initialBalance: Double
) {
    fun toDomain() = Account(id, name, colorIndex, initialBalance)

    companion object {
        fun fromDomain(a: Account) = AccountEntity(
            id             = a.id,
            name           = a.name,
            colorIndex     = a.colorIndex,
            initialBalance = a.initialBalance
        )
    }
}
