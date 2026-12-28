package ru.mtuci.drivenext.domain.usecase

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.UserProfile
import ru.mtuci.drivenext.domain.repository.ProfileRepository

class GetProfileUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(): AppResult<UserProfile> = repository.getProfile()
}

/** Картинка аватара (байты) по пути в хранилище. */
class GetAvatarUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(path: String): ByteArray? = repository.getAvatar(path)
}

/** Загружает новый аватар и сохраняет путь к нему в профиле. */
class UpdateAvatarUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(uri: String): AppResult<String> = repository.updateAvatar(uri)
}
