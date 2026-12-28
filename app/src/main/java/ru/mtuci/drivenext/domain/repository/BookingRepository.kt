package ru.mtuci.drivenext.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Booking

/** Бронирования пользователя (хранятся локально в Room). */
interface BookingRepository {
    fun observeBookings(): Flow<List<Booking>>
    suspend fun getBooking(id: Long): AppResult<Booking>

    /** Сохраняет бронирование, возвращает его номер (id). */
    suspend fun createBooking(booking: Booking): AppResult<Long>
    suspend fun cancelBooking(id: Long): AppResult<Unit>
}
