package ru.mtuci.drivenext.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {

    /** Все бронирования пользователя: ближайшие по дате начала сверху. */
    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY startDay DESC")
    fun observeAll(userId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id AND userId = :userId")
    suspend fun getById(userId: String, id: Long): BookingEntity?

    /** Вставка; возвращает id новой строки (он же номер бронирования). */
    @Insert
    suspend fun insert(booking: BookingEntity): Long

    @Query("DELETE FROM bookings WHERE id = :id AND userId = :userId")
    suspend fun delete(userId: String, id: Long)
}
