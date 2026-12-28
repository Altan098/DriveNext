package ru.mtuci.drivenext.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.mtuci.drivenext.data.local.db.BookingDao
import ru.mtuci.drivenext.data.local.db.BookingEntity
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Booking
import ru.mtuci.drivenext.domain.repository.AuthRepository
import ru.mtuci.drivenext.domain.repository.BookingRepository
import java.time.LocalDate

/** Бронирования в таблице bookings (Room). */
class BookingRepositoryImpl(
    private val dao: BookingDao,
    private val authRepository: AuthRepository
) : BookingRepository {

    private fun userId(): String = authRepository.getSession()?.userId.orEmpty()

    override fun observeBookings(): Flow<List<Booking>> =
        dao.observeAll(userId()).map { list -> list.map { it.toBooking() } }

    override suspend fun getBooking(id: Long): AppResult<Booking> = try {
        val entity = dao.getById(userId(), id)
        if (entity != null) AppResult.Success(entity.toBooking())
        else AppResult.Error("Бронирование не найдено.")
    } catch (e: Exception) {
        AppResult.Error("Не удалось загрузить данные. Попробуйте снова.")
    }

    override suspend fun createBooking(booking: Booking): AppResult<Long> = try {
        AppResult.Success(dao.insert(booking.toEntity(userId())))
    } catch (e: Exception) {
        AppResult.Error("Не удалось оформить бронирование. Попробуйте снова.")
    }

    override suspend fun cancelBooking(id: Long): AppResult<Unit> = try {
        dao.delete(userId(), id)
        AppResult.Success(Unit)
    } catch (e: Exception) {
        AppResult.Error("Не удалось отменить бронирование. Попробуйте снова.")
    }

    private fun BookingEntity.toBooking() = Booking(
        id = id, carId = carId, brand = brand, model = model, pricePerDay = pricePerDay,
        imageUrl = imageUrl, address = address,
        startDate = LocalDate.ofEpochDay(startDay), endDate = LocalDate.ofEpochDay(endDay),
        driverName = driverName, licenseNumber = licenseNumber,
        rentCost = rentCost, insuranceCost = insuranceCost, deposit = deposit, status = status
    )

    private fun Booking.toEntity(userId: String) = BookingEntity(
        userId = userId, carId = carId, brand = brand, model = model, pricePerDay = pricePerDay,
        imageUrl = imageUrl, address = address,
        startDay = startDate.toEpochDay(), endDay = endDate.toEpochDay(),
        driverName = driverName, licenseNumber = licenseNumber,
        rentCost = rentCost, insuranceCost = insuranceCost, deposit = deposit, status = status,
        createdAt = System.currentTimeMillis()
    )
}
