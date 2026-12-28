package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.repository.NetworkRepository

class CheckInternetUseCase(private val networkRepository: NetworkRepository) {
    operator fun invoke(): Boolean = networkRepository.isInternetAvailable()
}
