package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.repository.AuthRepository

class GetGoogleAuthUrlUseCase(private val authRepository: AuthRepository) {
    operator fun invoke(): AppResult<String> = authRepository.getGoogleAuthUrl()
}

class CompleteGoogleSignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(callbackUrl: String): AppResult<Unit> =
        when (val result = authRepository.completeOAuth(callbackUrl)) {
            is AppResult.Success -> {
                authRepository.saveSession(result.data)
                AppResult.Success(Unit)
            }
            is AppResult.Error -> result
        }
}
