package ru.mtuci.drivenext.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.repository.FavoritesRepository

class ObserveFavoritesUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<List<Car>> = repository.observeFavorites()
}

class ObserveIsFavoriteUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(carId: Long): Flow<Boolean> = repository.observeIsFavorite(carId)
}

/** Нажатие на «сердце»: было в избранном — убрать, не было — добавить. */
class ToggleFavoriteUseCase(private val repository: FavoritesRepository) {
    suspend operator fun invoke(car: Car, isFavorite: Boolean): AppResult<Unit> =
        if (isFavorite) repository.removeFavorite(car.id) else repository.addFavorite(car)
}
