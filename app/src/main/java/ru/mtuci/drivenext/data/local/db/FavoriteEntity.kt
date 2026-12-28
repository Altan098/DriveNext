package ru.mtuci.drivenext.data.local.db

import androidx.room.Entity

/**
 * Таблица favorites: избранные машины.
 * Храним копию данных машины, чтобы экран «Избранное» показывался без запроса к серверу.
 * Первичный ключ составной (userId + carId): у каждого пользователя своё избранное.
 */
@Entity(tableName = "favorites", primaryKeys = ["userId", "carId"])
data class FavoriteEntity(
    val userId: String,
    val carId: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val seats: Int,
    val imageUrl: String?,
    val address: String?,
    /** Когда добавили (для сортировки: новые сверху). */
    val addedAt: Long
)
