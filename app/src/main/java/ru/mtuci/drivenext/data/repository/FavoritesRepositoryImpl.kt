package ru.mtuci.drivenext.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.mtuci.drivenext.data.local.db.FavoriteDao
import ru.mtuci.drivenext.data.local.db.FavoriteEntity
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.repository.AuthRepository
import ru.mtuci.drivenext.domain.repository.FavoritesRepository

/** Избранное в таблице favorites (Room). userId берём из сохранённой сессии. */
class FavoritesRepositoryImpl(
    private val dao: FavoriteDao,
    private val authRepository: AuthRepository
) : FavoritesRepository {

    private fun userId(): String = authRepository.getSession()?.userId.orEmpty()

    override fun observeFavorites(): Flow<List<Car>> =
        dao.observeAll(userId()).map { list -> list.map { it.toCar() } }

    override fun observeIsFavorite(carId: Long): Flow<Boolean> = dao.observeIsFavorite(userId(), carId)

    override suspend fun addFavorite(car: Car): AppResult<Unit> = try {
        dao.insert(car.toEntity(userId()))
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error("Не удалось добавить в избранное. Попробуйте снова.")
    }

    override suspend fun removeFavorite(carId: Long): AppResult<Unit> = try {
        dao.delete(userId(), carId)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error("Не удалось удалить из избранного. Попробуйте снова.")
    }

    private fun FavoriteEntity.toCar() = Car(
        id = carId, brand = brand, model = model, pricePerDay = pricePerDay,
        transmission = transmission, fuel = fuel, seats = seats, imageUrl = imageUrl, address = address
    )

    private fun Car.toEntity(userId: String) = FavoriteEntity(
        userId = userId, carId = id, brand = brand, model = model, pricePerDay = pricePerDay,
        transmission = transmission, fuel = fuel, seats = seats, imageUrl = imageUrl, address = address,
        addedAt = System.currentTimeMillis()
    )
}
