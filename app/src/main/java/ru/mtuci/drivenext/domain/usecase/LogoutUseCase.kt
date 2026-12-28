package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.repository.AuthRepository

class LogoutUseCase(private val authRepository: AuthRepository) {
    operator fun invoke() = authRepository.clearSession()
}
