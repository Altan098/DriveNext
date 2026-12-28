package ru.mtuci.drivenext.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    /** Все избранные машины пользователя, новые сверху. Flow сам присылает новый список при изменении таблицы. */
    @Query("SELECT * FROM favorites WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeAll(userId: String): Flow<List<FavoriteEntity>>

    /** Есть ли машина в избранном (true/false), тоже как Flow — иконка сердца обновляется сама. */
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE userId = :userId AND carId = :carId)")
    fun observeIsFavorite(userId: String, carId: Long): Flow<Boolean>

    /** Добавить в избранное; если уже есть — заменить. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND carId = :carId")
    suspend fun delete(userId: String, carId: Long)
}
