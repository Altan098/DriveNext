package ru.mtuci.drivenext.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.usecase.ObserveFavoritesUseCase

class FavoritesViewModel(observeFavorites: ObserveFavoritesUseCase) : ViewModel() {

    /** Избранное из Room; null — ещё читаем. Обновляется само при нажатии на «сердце» в «Деталях». */
    val favorites: StateFlow<List<Car>?> = observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory = viewModelFactory {
            initializer { FavoritesViewModel((this[APPLICATION_KEY] as App).container.observeFavoritesUseCase) }
        }
    }
}
