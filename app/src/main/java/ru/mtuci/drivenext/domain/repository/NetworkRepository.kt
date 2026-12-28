package ru.mtuci.drivenext.domain.repository

import kotlinx.coroutines.flow.Flow

interface NetworkRepository {
    /** Есть ли сейчас подключение к интернету. */
    fun isInternetAvailable(): Boolean

    /** Поток состояния подключения: true — интернет есть, false — нет. */
    fun observeConnectivity(): Flow<Boolean>
}
