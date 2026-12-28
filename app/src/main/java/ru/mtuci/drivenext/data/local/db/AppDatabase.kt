package ru.mtuci.drivenext.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Локальная база данных приложения (файл drivenext_db на устройстве). */
@Database(entities = [FavoriteEntity::class, BookingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun favoriteDao(): FavoriteDao
    abstract fun bookingDao(): BookingDao

    companion object {
        // @Volatile — изменения переменной сразу видны всем потокам
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Единственный экземпляр базы (singleton). synchronized — чтобы два потока не создали базу одновременно. */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "drivenext_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
