package ru.mtuci.drivenext.domain.model

/** Автомобиль, который пользователь сдаёт в аренду (лаба 5). */
data class UserCar(
    val id: String,
    val address: String,
    val year: Int,
    val brand: String,
    val model: String,
    val transmission: String,
    val mileage: Int,
    val description: String
) {
    companion object {
        /** Сколько фотографий можно добавить. */
        const val MAX_PHOTOS = 5
    }
}
