package ru.mtuci.drivenext.presentation.splash

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.domain.model.StartResult
import ru.mtuci.drivenext.domain.usecase.GetStartDestinationUseCase

sealed interface SplashUiState {
    data object Loading : SplashUiState
    data class Navigate(val destination: StartDestination) : SplashUiState
    data class ShowError(val message: String, val destination: StartDestination) : SplashUiState
}

class SplashViewModel(
    private val getStartDestination: GetStartDestinationUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val startedAt = SystemClock.elapsedRealtime()

            val result = try {
                getStartDestination()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Любая непредвиденная ошибка не должна «ронять» приложение
                StartResult(StartDestination.LOGIN, e.localizedMessage ?: "Неизвестная ошибка")
            }

            // Экран загрузки показывается не меньше 2 секунд
            val elapsed = SystemClock.elapsedRealtime() - startedAt
            if (elapsed < MIN_SPLASH_DURATION_MS) delay(MIN_SPLASH_DURATION_MS - elapsed)

            _state.value = result.errorMessage
                ?.let { SplashUiState.ShowError(it, result.destination) }
                ?: SplashUiState.Navigate(result.destination)
        }
    }

    companion object {
        private const val MIN_SPLASH_DURATION_MS = 2_000L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as App
                SplashViewModel(app.container.getStartDestinationUseCase)
            }
        }
    }
}
