package com.phi.nance.domain.model

data class Friend(
    val id: Long        = 0,
    val name: String,
    val amountOwed: Double = 0.0,     // positive = they owe you, negative = you owe them
    val note: String    = "",
    val createdAt: Long = System.currentTimeMillis(),
    val settled: Boolean = false
)
