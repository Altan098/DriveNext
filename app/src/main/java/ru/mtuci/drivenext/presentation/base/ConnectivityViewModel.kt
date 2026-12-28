package ru.mtuci.drivenext.presentation.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.usecase.ObserveConnectivityUseCase

class ConnectivityViewModel(observeConnectivity: ObserveConnectivityUseCase) : ViewModel() {

    val isConnected: StateFlow<Boolean> = observeConnectivity()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue = true)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as App
                ConnectivityViewModel(app.container.observeConnectivityUseCase)
            }
        }
    }
}
