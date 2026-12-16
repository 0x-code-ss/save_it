package com.phi.nance.domain.model

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * An amount of money held as a whole number of minor units (paise, cents),
 * so adding and comparing amounts never picks up floating-point error.
 *
 * Transactions are still stored as Double in the database. Convert at the
 * boundary with [fromDouble] and [toDouble] and do the arithmetic in between.
 */
@JvmInline
value class Money(val minorUnits: Long) : Comparable<Money> {

    operator fun plus(other: Money) = Money(minorUnits + other.minorUnits)
    operator fun minus(other: Money) = Money(minorUnits - other.minorUnits)
    override fun compareTo(other: Money) = minorUnits.compareTo(other.minorUnits)

    fun toBigDecimal(): BigDecimal = BigDecimal.valueOf(minorUnits, DECIMALS)
    fun toDouble(): Double = toBigDecimal().toDouble()

    companion object {
        const val DECIMALS = 2
        val ZERO = Money(0)

        /** Rounds half-up to 2 decimal places, so a stored 0.1 + 0.2 comes back as 0.30. */
        fun fromDouble(value: Double): Money =
            if (!value.isFinite()) ZERO
            else of(BigDecimal.valueOf(value))

        /** Rounds half-up to 2 decimal places. */
        fun of(value: BigDecimal): Money =
            Money(value.setScale(DECIMALS, RoundingMode.HALF_UP).unscaledValue().toLong())
    }
}

val Transaction.money: Money get() = Money.fromDouble(amount)

inline fun <T> Iterable<T>.sumOfMoney(selector: (T) -> Money): Money =
    fold(Money.ZERO) { total, item -> total + selector(item) }

/** Sum of the amounts, added up in minor units. */
fun Iterable<Transaction>.totalAmount(): Double = sumOfMoney { it.money }.toDouble()
