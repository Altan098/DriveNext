package ru.mtuci.drivenext.presentation.booking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.BookingPrice
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.model.UserProfile
import ru.mtuci.drivenext.domain.usecase.CreateBookingUseCase
import ru.mtuci.drivenext.domain.usecase.GetCarUseCase
import ru.mtuci.drivenext.domain.usecase.GetProfileUseCase
import java.time.LocalDate

data class BookingUiState(
    val isLoading: Boolean = true,
    val isError: Boolean = false,
    val isSaving: Boolean = false,
    val car: Car? = null,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate = LocalDate.now().plusDays(1),
    val price: BookingPrice? = null
)

sealed interface BookingEvent {
    data object BookingCreated : BookingEvent
    data class ShowError(val message: String) : BookingEvent
}

class BookingViewModel(
    private val savedState: SavedStateHandle,
    private val getCar: GetCarUseCase,
    private val getProfile: GetProfileUseCase,
    private val createBooking: CreateBookingUseCase
) : ViewModel() {

    private val carId: Long = savedState[KEY_CAR_ID] ?: 0L

    /** Данные водителя (ФИО, номер ВУ) — сохраняются в бронировании. */
    private var driver: UserProfile? = null

    private val _state = MutableStateFlow(
        BookingUiState(
            // выбранные даты переживают пересоздание экрана (храним как число дней)
            startDate = savedState.get<Long>(KEY_START)?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now(),
            endDate = savedState.get<Long>(KEY_END)?.let { LocalDate.ofEpochDay(it) } ?: LocalDate.now().plusDays(1)
        )
    )
    val state: StateFlow<BookingUiState> = _state

    private val _events = Channel<BookingEvent>(Channel.BUFFERED)
    val events: Flow<BookingEvent> = _events.receiveAsFlow()

    init {
        load()
    }

    /** Грузим машину и профиль параллельно (async). Без профиля бронирование всё равно можно оформить. */
    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, isError = false)
            val carResult = async { getCar(carId) }
            val profileResult = async { getProfile() }

            driver = (profileResult.await() as? AppResult.Success)?.data
            when (val result = carResult.await()) {
                is AppResult.Success -> {
                    _state.value = _state.value.copy(isLoading = false, car = result.data)
                    recalculate()
                }
                is AppResult.Error -> _state.value = _state.value.copy(isLoading = false, isError = true)
            }
        }
    }

    fun onDatesPicked(start: LocalDate, end: LocalDate) {
        savedState[KEY_START] = start.toEpochDay()
        savedState[KEY_END] = end.toEpochDay()
        _state.value = _state.value.copy(startDate = start, endDate = end)
        recalculate()
    }

    /** Пересчёт стоимости при загрузке машины и при смене дат. */
    private fun recalculate() {
        val s = _state.value
        val car = s.car ?: return
        _state.value = s.copy(price = BookingPrice.calculate(car.pricePerDay, s.startDate, s.endDate))
    }

    fun onContinueClicked() {
        val s = _state.value
        val car = s.car ?: return
        if (s.isSaving) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isSaving = true)
            when (val result = createBooking(car, s.startDate, s.endDate, driver)) {
                is AppResult.Success -> _events.send(BookingEvent.BookingCreated)
                is AppResult.Error -> _events.send(BookingEvent.ShowError(result.message))
            }
            _state.value = _state.value.copy(isSaving = false)
        }
    }

    companion object {
        const val KEY_CAR_ID = "car_id"
        private const val KEY_START = "start_day"
        private const val KEY_END = "end_day"

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                BookingViewModel(createSavedStateHandle(), c.getCarUseCase, c.getProfileUseCase, c.createBookingUseCase)
            }
        }
    }
}
