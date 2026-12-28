package ru.mtuci.drivenext.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Стоимость аренды за период. */
data class BookingPrice(
    val days: Int,
    val rentCost: Int,
    val insuranceCost: Int,
    val deposit: Int
) {
    val total: Int get() = rentCost + insuranceCost

    companion object {
        /** Страховка — 10% от стоимости аренды. */
        const val INSURANCE_PERCENT = 10

        /** Возвращаемый депозит — фиксированный. */
        const val DEPOSIT = 10_000

        /** Число суток аренды: 12.11–15.11 = 3 суток; если начало и конец в один день — 1 сутки. */
        fun daysBetween(start: LocalDate, end: LocalDate): Int =
            maxOf(1, ChronoUnit.DAYS.between(start, end).toInt())

        fun calculate(pricePerDay: Int, start: LocalDate, end: LocalDate): BookingPrice {
            val days = daysBetween(start, end)
            val rent = pricePerDay * days
            val insurance = rent * INSURANCE_PERCENT / 100
            return BookingPrice(days, rent, insurance, DEPOSIT)
        }
    }
}
