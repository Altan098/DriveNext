package ru.mtuci.drivenext.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.domain.model.BookingPrice
import ru.mtuci.drivenext.domain.model.Car
import ru.mtuci.drivenext.domain.model.UserProfile
import ru.mtuci.drivenext.domain.repository.BookingRepository
import java.time.LocalDate

/** Оформление аренды: считает стоимость, собирает данные водителя и сохраняет бронирование. */
class CreateBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(
        car: Car,
        start: LocalDate,
        end: LocalDate,
        driver: UserProfile?
    ): AppResult<Long> {
        if (end.isBefore(start)) return AppResult.Error("Дата окончания не может быть раньше даты начала.")
        val price = BookingPrice.calculate(car.pricePerDay, start, end)
        val booking = Booking(
            id = 0,
            carId = car.id,
            brand = car.brand,
            model = car.model,
            pricePerDay = car.pricePerDay,
            imageUrl = car.imageUrl,
            address = car.address ?: "Адрес уточняется",
            startDate = start,
            endDate = end,
            driverName = driver?.let { listOfNotNull(it.lastName, it.firstName, it.middleName).joinToString(" ") } ?: "—",
            licenseNumber = driver?.licenseNumber ?: "—",
            rentCost = price.rentCost,
            insuranceCost = price.insuranceCost,
            deposit = price.deposit,
            status = Booking.STATUS_APPROVED
        )
        return repository.createBooking(booking)
    }
}

class ObserveBookingsUseCase(private val repository: BookingRepository) {
    operator fun invoke(): Flow<List<Booking>> = repository.observeBookings()
}

class GetBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(id: Long): AppResult<Booking> = repository.getBooking(id)
}

class CancelBookingUseCase(private val repository: BookingRepository) {
    suspend operator fun invoke(id: Long): AppResult<Unit> = repository.cancelBooking(id)
}
