package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.repository.AuthRepository

/** Вход по почте и паролю; при успехе сессия сохраняется. */
class LoginUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): AppResult<Unit> =
        when (val result = authRepository.signIn(email.trim(), password)) {
            is AppResult.Success -> {
                authRepository.saveSession(result.data)
                AppResult.Success(Unit)
            }
            is AppResult.Error -> result
        }
}
