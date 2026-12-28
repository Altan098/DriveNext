package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.domain.model.StartResult
import ru.mtuci.drivenext.domain.model.TokenCheckResult
import ru.mtuci.drivenext.domain.repository.AuthRepository
import ru.mtuci.drivenext.domain.repository.NetworkRepository
import ru.mtuci.drivenext.domain.repository.OnboardingRepository

/**
 * Определяет, куда перейти после экрана загрузки:
 * 1) нет интернета            -> «Нет подключения»;
 * 2) первый запуск            -> онбординг (после него — вход);
 * 3) токен действителен       -> главный экран;
 * 4) токена нет/недействителен -> экран входа.
 */
class GetStartDestinationUseCase(
    private val networkRepository: NetworkRepository,
    private val onboardingRepository: OnboardingRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): StartResult {
        if (!networkRepository.isInternetAvailable()) {
            return StartResult(StartDestination.NO_CONNECTION)
        }
        if (!onboardingRepository.isOnboardingCompleted()) {
            return StartResult(StartDestination.ONBOARDING)
        }
        return when (val token = authRepository.checkAccessToken()) {
            TokenCheckResult.Valid -> StartResult(StartDestination.MAIN)
            TokenCheckResult.Invalid -> StartResult(StartDestination.LOGIN)
            is TokenCheckResult.Error -> StartResult(StartDestination.LOGIN, token.message)
        }
    }
}
