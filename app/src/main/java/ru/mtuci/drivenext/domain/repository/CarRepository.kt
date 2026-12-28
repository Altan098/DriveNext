package ru.mtuci.drivenext.domain.repository

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car

interface CarRepository {
    /** Все доступные автомобили. */
    suspend fun getCars(): AppResult<List<Car>>

    /** Поиск по марке или модели. */
    suspend fun searchCars(query: String): AppResult<List<Car>>

    /** Одна машина по id (экраны «Детали» и «Оформление аренды»). */
    suspend fun getCar(id: Long): AppResult<Car>
}
