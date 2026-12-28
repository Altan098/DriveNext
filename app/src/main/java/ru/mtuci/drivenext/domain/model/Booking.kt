package ru.mtuci.drivenext.domain.model

import java.time.LocalDate

/** Бронирование автомобиля. */
data class Booking(
    val id: Long,
    val carId: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val imageUrl: String?,
    val address: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val driverName: String,
    val licenseNumber: String,
    val rentCost: Int,
    val insuranceCost: Int,
    val deposit: Int,
    val status: String
) {
    val total: Int get() = rentCost + insuranceCost

    /** Активное — аренда ещё не закончилась (дата окончания сегодня или позже). */
    fun isActive(today: LocalDate = LocalDate.now()): Boolean = !endDate.isBefore(today)

    companion object {
        /** Время, с которого начинается аренда в первый день (показывается в списке бронирований). */
        const val PICKUP_TIME = "10:00"
        const val STATUS_APPROVED = "Одобрено"
    }
}
