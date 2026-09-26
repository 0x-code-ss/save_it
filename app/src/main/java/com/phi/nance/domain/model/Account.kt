package com.phi.nance.domain.model

data class Account(
    val id: Long = 0,
    val name: String,
    val colorIndex: Int = 0,
    val initialBalance: Double = 0.0
)
