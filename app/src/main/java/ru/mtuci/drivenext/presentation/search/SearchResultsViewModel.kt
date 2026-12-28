package ru.mtuci.drivenext.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.usecase.SearchCarsUseCase
import ru.mtuci.drivenext.presentation.cars.CarsUiState

class SearchResultsViewModel(
    private val savedState: SavedStateHandle,
    private val searchCars: SearchCarsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<CarsUiState>(CarsUiState.Loading)
    val state: StateFlow<CarsUiState> = _state

    /** Запрос лежит в SavedStateHandle — после пересоздания экрана поиск выполнится заново с ним же. */
    val query: String get() = savedState[KEY_QUERY] ?: ""

    private var searchJob: Job? = null

    init {
        search()
    }

    /** Текст в поле поиска изменился — ищем заново с небольшой задержкой, чтобы не слать запрос на каждую букву. */
    fun onQueryChanged(newQuery: String) {
        if (newQuery.trim() == query.trim()) return
        savedState[KEY_QUERY] = newQuery
        search(delayMs = 500)
    }

    fun onQuerySubmitted(newQuery: String) {
        savedState[KEY_QUERY] = newQuery
        search()
    }

    fun retry() = search()

    private fun search(delayMs: Long = 0) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(delayMs)
            _state.value = CarsUiState.Loading
            _state.value = when (val result = searchCars(query)) {
                is AppResult.Success -> CarsUiState.Success(result.data)
                is AppResult.Error -> CarsUiState.Error
            }
        }
    }

    companion object {
        const val KEY_QUERY = "query"

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                SearchResultsViewModel(createSavedStateHandle(), c.searchCarsUseCase)
            }
        }
    }
}
