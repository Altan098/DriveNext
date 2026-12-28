package ru.mtuci.drivenext.domain.model

/** Автомобиль из таблицы cars. */
data class Car(
    val id: Long,
    val brand: String,
    val model: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuel: String,
    val seats: Int,
    val imageUrl: String?,
    /** Адрес, где стоит машина (лаба 4). */
    val address: String? = null
)
