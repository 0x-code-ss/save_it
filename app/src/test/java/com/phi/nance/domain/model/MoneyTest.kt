package com.phi.nance.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun `adding cents has no floating point error`() {
        val sum = Money.fromDouble(0.1) + Money.fromDouble(0.2)
        assertEquals(Money(30), sum)
        assertEquals(0.3, sum.toDouble(), 0.0)
    }

    @Test
    fun `summing many small amounts stays exact`() {
        val total = List(1000) { 0.10 }.sumOfMoney { Money.fromDouble(it) }
        assertEquals(Money(10_000), total)
    }

    @Test
    fun `rounds half up from the decimal value, not the binary one`() {
        // 2.675 is stored as 2.67499999..., naive Math.round(x * 100) would give 2.67
        assertEquals(268L, Money.fromDouble(2.675).minorUnits)
        assertEquals(25050L, Money.of(BigDecimal("250.50")).minorUnits)
    }

    @Test
    fun `existing stored amounts read back unchanged`() {
        listOf(120.0, 250.5, 0.01, 99.99, 9_999_999.0).forEach { stored ->
            assertEquals(stored, Money.fromDouble(stored).toDouble(), 0.0)
        }
    }

    @Test
    fun `transaction amounts convert through the money property`() {
        val tx = Transaction(amount = 199.99, title = "Shoes", category = "shopping")
        assertEquals(Money(19_999), tx.money)
    }

    @Test
    fun `non finite values become zero instead of crashing`() {
        assertEquals(Money.ZERO, Money.fromDouble(Double.NaN))
        assertEquals(Money.ZERO, Money.fromDouble(Double.POSITIVE_INFINITY))
    }

    @Test
    fun `subtraction and comparison work on minor units`() {
        val a = Money(5_000)
        val b = Money(1_250)
        assertEquals(Money(3_750), a - b)
        assertTrue(a > b)
    }
}
