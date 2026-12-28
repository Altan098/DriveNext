package ru.mtuci.drivenext.domain.repository

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.UserCar

interface UserCarRepository {
    /** Сохранить данные автомобиля. Повторный вызов с тем же id обновляет запись. */
    suspend fun saveCar(car: UserCar): AppResult<Unit>

    /** Загрузить фотографии и привязать их к автомобилю. */
    suspend fun savePhotos(car: UserCar, photoUris: List<String>): AppResult<Unit>
}
