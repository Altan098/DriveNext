package ru.mtuci.drivenext.presentation.bookings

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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.domain.usecase.CancelBookingUseCase
import ru.mtuci.drivenext.domain.usecase.GetBookingUseCase

sealed interface BookingDetailsUiState {
    data object Loading : BookingDetailsUiState
    data class Success(val booking: Booking) : BookingDetailsUiState
    data object Error : BookingDetailsUiState
}

sealed interface BookingDetailsEvent {
    data object Cancelled : BookingDetailsEvent
    data class ShowError(val message: String) : BookingDetailsEvent
}

class BookingDetailsViewModel(
    savedState: SavedStateHandle,
    private val getBooking: GetBookingUseCase,
    private val cancelBooking: CancelBookingUseCase
) : ViewModel() {

    private val bookingId: Long = savedState[KEY_BOOKING_ID] ?: 0L

    private val _state = MutableStateFlow<BookingDetailsUiState>(BookingDetailsUiState.Loading)
    val state: StateFlow<BookingDetailsUiState> = _state

    private val _isCancelling = MutableStateFlow(false)
    val isCancelling: StateFlow<Boolean> = _isCancelling

    private val _events = Channel<BookingDetailsEvent>(Channel.BUFFERED)
    val events: Flow<BookingDetailsEvent> = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = BookingDetailsUiState.Loading
            _state.value = when (val result = getBooking(bookingId)) {
                is AppResult.Success -> BookingDetailsUiState.Success(result.data)
                is AppResult.Error -> BookingDetailsUiState.Error
            }
        }
    }

    /** Вызывается после подтверждения в диалоге. */
    fun onCancelConfirmed() {
        viewModelScope.launch {
            _isCancelling.value = true
            when (val result = cancelBooking(bookingId)) {
                is AppResult.Success -> _events.send(BookingDetailsEvent.Cancelled)
                is AppResult.Error -> _events.send(BookingDetailsEvent.ShowError(result.message))
            }
            _isCancelling.value = false
        }
    }

    companion object {
        const val KEY_BOOKING_ID = "booking_id"

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                BookingDetailsViewModel(createSavedStateHandle(), c.getBookingUseCase, c.cancelBookingUseCase)
            }
        }
    }
}
