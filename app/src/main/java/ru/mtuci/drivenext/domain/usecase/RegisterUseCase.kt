package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.RegistrationForm
import ru.mtuci.drivenext.domain.repository.AuthRepository
import ru.mtuci.drivenext.domain.repository.ProfileRepository

/**
 * Регистрация: создать аккаунт в Supabase Auth → загрузить фото и анкету →
 * сохранить сессию (пользователь сразу считается вошедшим).
 */
class RegisterUseCase(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(form: RegistrationForm): AppResult<Unit> {
        val session = when (val signUp = authRepository.signUp(form.email.trim(), form.password)) {
            is AppResult.Success -> signUp.data
            is AppResult.Error -> return signUp
        }
        return when (val profile = profileRepository.createProfile(session, form)) {
            is AppResult.Success -> {
                authRepository.saveSession(session)
                AppResult.Success(Unit)
            }
            is AppResult.Error -> profile
        }
    }
}
