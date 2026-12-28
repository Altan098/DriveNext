package ru.mtuci.drivenext.presentation.noconnection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.domain.usecase.CheckInternetUseCase
import ru.mtuci.drivenext.domain.usecase.GetStartDestinationUseCase

sealed interface NoConnectionEvent {
    /** Интернета всё ещё нет — экран остаётся и снова показывает сообщение. */
    data object StillOffline : NoConnectionEvent
    /** Интернет появился — вернуться к прерванному процессу. */
    data object ReturnBack : NoConnectionEvent
    /** Интернет появился во время запуска — перейти на нужный экран. */
    data class Navigate(val destination: StartDestination, val errorMessage: String?) : NoConnectionEvent
}

class NoConnectionViewModel(
    private val checkInternet: CheckInternetUseCase,
    private val getStartDestination: GetStartDestinationUseCase
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _events = Channel<NoConnectionEvent>(Channel.BUFFERED)
    val events: Flow<NoConnectionEvent> = _events.receiveAsFlow()

    fun onRetryClicked(resumeStartFlow: Boolean) {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                delay(RETRY_DELAY_MS) // даём сети время подняться и показываем индикатор загрузки
                val event = when {
                    !checkInternet() -> NoConnectionEvent.StillOffline
                    !resumeStartFlow -> NoConnectionEvent.ReturnBack
                    else -> getStartDestination().let { NoConnectionEvent.Navigate(it.destination, it.errorMessage) }
                }
                _events.send(event)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(NoConnectionEvent.StillOffline)
            } finally {
                _isLoading.value = false
            }
        }
    }

    companion object {
        private const val RETRY_DELAY_MS = 700L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as App
                NoConnectionViewModel(
                    app.container.checkInternetUseCase,
                    app.container.getStartDestinationUseCase
                )
            }
        }
    }
}
