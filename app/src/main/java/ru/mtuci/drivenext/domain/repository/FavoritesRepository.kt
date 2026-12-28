package ru.mtuci.drivenext.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car

/** Избранные машины (хранятся локально в Room). */
interface FavoritesRepository {
    fun observeFavorites(): Flow<List<Car>>
    fun observeIsFavorite(carId: Long): Flow<Boolean>
    suspend fun addFavorite(car: Car): AppResult<Unit>
    suspend fun removeFavorite(carId: Long): AppResult<Unit>
}
