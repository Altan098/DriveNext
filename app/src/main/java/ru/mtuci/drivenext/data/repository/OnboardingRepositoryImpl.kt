package ru.mtuci.drivenext.data.repository

import ru.mtuci.drivenext.data.local.AppPreferences
import ru.mtuci.drivenext.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(private val prefs: AppPreferences) : OnboardingRepository {
    override fun isOnboardingCompleted(): Boolean = prefs.isOnboardingCompleted

    override fun setOnboardingCompleted() {
        prefs.isOnboardingCompleted = true
    }
}
