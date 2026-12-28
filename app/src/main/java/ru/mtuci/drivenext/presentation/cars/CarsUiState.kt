package ru.mtuci.drivenext.presentation.cars

import ru.mtuci.drivenext.domain.model.Car

/** Состояние списка машин: загрузка, данные или ошибка. */
sealed interface CarsUiState {
    data object Loading : CarsUiState
    data class Success(val cars: List<Car>) : CarsUiState
    data object Error : CarsUiState
}
