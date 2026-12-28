package ru.mtuci.drivenext.domain.repository

import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.AuthSession
import ru.mtuci.drivenext.domain.model.TokenCheckResult

interface AuthRepository {
    /** Проверяет сохранённый access-токен (при необходимости обновляет его по refresh-токену). */
    suspend fun checkAccessToken(): TokenCheckResult

    suspend fun signIn(email: String, password: String): AppResult<AuthSession>

    suspend fun signUp(email: String, password: String): AppResult<AuthSession>

    suspend fun sendPasswordReset(email: String): AppResult<Unit>

    /** Адрес страницы входа через Google (Supabase OAuth). */
    fun getGoogleAuthUrl(): AppResult<String>

    /** Разбирает ссылку, на которую Supabase вернул пользователя после входа через Google. */
    suspend fun completeOAuth(callbackUrl: String): AppResult<AuthSession>

    fun saveSession(session: AuthSession)

    /** Почта последнего успешного входа (для автозаполнения). */
    fun getLastEmail(): String?

    fun clearSession()

    /** Сохранённая сессия (токен и id пользователя) или null, если не вошли. */
    fun getSession(): AuthSession?
}
