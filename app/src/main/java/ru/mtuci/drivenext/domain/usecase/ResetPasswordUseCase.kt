package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.repository.AuthRepository

class ResetPasswordUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String): AppResult<Unit> = authRepository.sendPasswordReset(email.trim())
}
