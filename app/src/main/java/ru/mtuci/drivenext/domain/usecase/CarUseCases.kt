package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.repository.CarRepository

class GetCarsUseCase(private val repository: CarRepository) {
    suspend operator fun invoke(): AppResult<List<Car>> = repository.getCars()
}

class GetCarUseCase(private val repository: CarRepository) {
    suspend operator fun invoke(id: Long): AppResult<Car> = repository.getCar(id)
}

class SearchCarsUseCase(private val repository: CarRepository) {
    suspend operator fun invoke(query: String): AppResult<List<Car>> = repository.searchCars(query.trim())
}
