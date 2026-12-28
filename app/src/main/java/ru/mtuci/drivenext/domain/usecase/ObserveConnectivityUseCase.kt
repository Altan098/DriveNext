package ru.mtuci.drivenext.domain.usecase

import kotlinx.coroutines.flow.Flow
import ru.mtuci.drivenext.domain.repository.NetworkRepository

class ObserveConnectivityUseCase(private val networkRepository: NetworkRepository) {
    operator fun invoke(): Flow<Boolean> = networkRepository.observeConnectivity()
}
