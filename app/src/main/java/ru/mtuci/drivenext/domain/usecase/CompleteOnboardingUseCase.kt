package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.repository.OnboardingRepository

class CompleteOnboardingUseCase(private val onboardingRepository: OnboardingRepository) {
    operator fun invoke() = onboardingRepository.setOnboardingCompleted()
}
