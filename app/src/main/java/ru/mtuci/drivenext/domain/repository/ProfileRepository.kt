package ru.mtuci.drivenext.domain.repository

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.AuthSession
import ru.mtuci.drivenext.domain.model.RegistrationForm
import ru.mtuci.drivenext.domain.model.UserProfile

interface ProfileRepository {
    /** Загружает фото в хранилище и сохраняет анкету пользователя в таблицу users. */
    suspend fun createProfile(session: AuthSession, form: RegistrationForm): AppResult<Unit>

    /** Анкета текущего пользователя. */
    suspend fun getProfile(): AppResult<UserProfile>

    /** Скачивает картинку аватара; null — если не получилось. */
    suspend fun getAvatar(path: String): ByteArray?

    /** Загружает новое фото профиля, возвращает новый путь к файлу. */
    suspend fun updateAvatar(uri: String): AppResult<String>
}
