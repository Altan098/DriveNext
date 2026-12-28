package ru.mtuci.drivenext.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Таблица bookings: бронирования пользователя.
 * Даты храним как число дней с 1970-01-01 (LocalDate.toEpochDay()) — Room умеет сохранять Long без конвертеров.
 */
@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val userId: String,
    val carId: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val imageUrl: String?,
    val address: String,
    val startDay: Long,
    val endDay: Long,
    val driverName: String,
    val licenseNumber: String,
    val rentCost: Int,
    val insuranceCost: Int,
    val deposit: Int,
    val status: String,
    val createdAt: Long
)
