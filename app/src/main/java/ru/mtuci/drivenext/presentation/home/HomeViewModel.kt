package ru.mtuci.drivenext.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.usecase.GetCarsUseCase
import ru.mtuci.drivenext.domain.usecase.SearchCarsUseCase
import ru.mtuci.drivenext.presentation.cars.CarsUiState

sealed interface HomeEvent {
    data class OpenSearchResults(val query: String) : HomeEvent
    data object SearchError : HomeEvent
}

class HomeViewModel(
    private val getCars: GetCarsUseCase,
    private val searchCars: SearchCarsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CarsUiState>(CarsUiState.Loading)
    val state: StateFlow<CarsUiState> = _state

    /** true, пока выполняется поиск (показываем полупрозрачный индикатор). */
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    init {
        loadCars()
    }

    /** Загрузка всех машин с сервера (при открытии экрана и по кнопке «Повторить»). */
    fun loadCars() {
        viewModelScope.launch {
            _state.value = CarsUiState.Loading
            _state.value = when (val result = getCars()) {
                is AppResult.Success -> CarsUiState.Success(result.data)
                is AppResult.Error -> CarsUiState.Error
            }
        }
    }

    /** Поиск по введённому запросу: если сервер ответил — открываем «Результаты поиска». */
    fun search(query: String) {
        if (query.isBlank() || _isSearching.value) return
        viewModelScope.launch {
            _isSearching.value = true
            when (searchCars(query)) {
                is AppResult.Success -> _events.send(HomeEvent.OpenSearchResults(query.trim()))
                is AppResult.Error -> _events.send(HomeEvent.SearchError)
            }
            _isSearching.value = false
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                HomeViewModel(c.getCarsUseCase, c.searchCarsUseCase)
            }
        }
    }
}
