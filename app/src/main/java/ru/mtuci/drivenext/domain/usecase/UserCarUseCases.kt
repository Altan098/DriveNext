package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.UserCar
import ru.mtuci.drivenext.domain.repository.UserCarRepository

/** Отправка данных автомобиля (кнопка «Отправить» на шаге 2). */
class SaveUserCarUseCase(private val repository: UserCarRepository) {
    suspend operator fun invoke(car: UserCar): AppResult<Unit> = repository.saveCar(car)
}

/** Отправка фотографий автомобиля (кнопка «Далее» на экране фотографий). */
class SaveCarPhotosUseCase(private val repository: UserCarRepository) {
    suspend operator fun invoke(car: UserCar, photoUris: List<String>): AppResult<Unit> {
        if (photoUris.isEmpty()) return AppResult.Error("Добавьте хотя бы одну фотографию.")
        return repository.savePhotos(car, photoUris.take(UserCar.MAX_PHOTOS))
    }
}
