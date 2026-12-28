package ru.mtuci.drivenext.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.usecase.GetCarUseCase
import ru.mtuci.drivenext.domain.usecase.ObserveIsFavoriteUseCase
import ru.mtuci.drivenext.domain.usecase.ToggleFavoriteUseCase

sealed interface CarDetailsUiState {
    data object Loading : CarDetailsUiState
    data class Success(val car: Car) : CarDetailsUiState
    data object Error : CarDetailsUiState
}

sealed interface CarDetailsEvent {
    data class FavoriteChanged(val added: Boolean) : CarDetailsEvent
    data object FavoriteError : CarDetailsEvent
}

class CarDetailsViewModel(
    savedState: SavedStateHandle,
    private val getCar: GetCarUseCase,
    observeIsFavorite: ObserveIsFavoriteUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    /** id машины приходит из Intent (extras попадают в SavedStateHandle автоматически). */
    private val carId: Long = savedState[KEY_CAR_ID] ?: 0L

    private val _state = MutableStateFlow<CarDetailsUiState>(CarDetailsUiState.Loading)
    val state: StateFlow<CarDetailsUiState> = _state

    /** В избранном ли машина. Берётся из Room и обновляется само после добавления/удаления. */
    val isFavorite: StateFlow<Boolean> = observeIsFavorite(carId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _events = Channel<CarDetailsEvent>(Channel.BUFFERED)
    val events: Flow<CarDetailsEvent> = _events.receiveAsFlow()

    init {
        loadCar()
    }

    fun loadCar() {
        viewModelScope.launch {
            _state.value = CarDetailsUiState.Loading
            _state.value = when (val result = getCar(carId)) {
                is AppResult.Success -> CarDetailsUiState.Success(result.data)
                is AppResult.Error -> CarDetailsUiState.Error
            }
        }
    }

    /** Нажатие на «сердце». */
    fun onFavoriteClicked() {
        val car = (_state.value as? CarDetailsUiState.Success)?.car ?: return
        val wasFavorite = isFavorite.value
        viewModelScope.launch {
            when (toggleFavorite(car, wasFavorite)) {
                is AppResult.Success -> _events.send(CarDetailsEvent.FavoriteChanged(added = !wasFavorite))
                is AppResult.Error -> _events.send(CarDetailsEvent.FavoriteError)
            }
        }
    }

    companion object {
        const val KEY_CAR_ID = "car_id"

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                CarDetailsViewModel(
                    createSavedStateHandle(), c.getCarUseCase, c.observeIsFavoriteUseCase, c.toggleFavoriteUseCase
                )
            }
        }
    }
}
