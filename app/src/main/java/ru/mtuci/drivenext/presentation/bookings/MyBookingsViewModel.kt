package ru.mtuci.drivenext.presentation.bookings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.domain.usecase.ObserveBookingsUseCase

/** Элемент списка: заголовок раздела или бронирование. */
sealed interface BookingListItem {
    data class Header(val active: Boolean) : BookingListItem
    data class Item(val booking: Booking, val active: Boolean) : BookingListItem
}

class MyBookingsViewModel(observeBookings: ObserveBookingsUseCase) : ViewModel() {

    /**
     * Список из Room. Flow сам присылает новые данные, когда бронирование добавили или отменили,
     * поэтому после отмены список обновляется без ручной перезагрузки.
     */
    val items: StateFlow<List<BookingListItem>?> = observeBookings()
        .map { bookings -> buildList(bookings) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Делим на «Активные» (ближайшие сверху) и «Завершённые» (последние сверху). */
    private fun buildList(bookings: List<Booking>): List<BookingListItem> {
        val (active, completed) = bookings.partition { it.isActive() }
        val result = mutableListOf<BookingListItem>()
        if (active.isNotEmpty()) {
            result.add(BookingListItem.Header(active = true))
            active.sortedBy { it.startDate }.forEach { result.add(BookingListItem.Item(it, active = true)) }
        }
        if (completed.isNotEmpty()) {
            result.add(BookingListItem.Header(active = false))
            completed.sortedByDescending { it.endDate }.forEach { result.add(BookingListItem.Item(it, active = false)) }
        }
        return result
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { MyBookingsViewModel((this[APPLICATION_KEY] as App).container.observeBookingsUseCase) }
        }
    }
}
