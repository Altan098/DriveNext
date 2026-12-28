package ru.mtuci.drivenext.data.repository

import ru.mtuci.drivenext.data.network.HttpResponse
import ru.mtuci.drivenext.domain.model.AuthSession
import ru.mtuci.drivenext.domain.model.TokenCheckResult
import ru.mtuci.drivenext.domain.repository.AuthRepository
import java.net.HttpURLConnection

/**
 * Выполняет запрос с токеном пользователя.
 * access-токен живёт около часа, поэтому при ответе 401 пробуем обновить его и повторяем запрос один раз.
 */
class TokenHelper(private val authRepository: AuthRepository) {

    fun session(): AuthSession? = authRepository.getSession()

    suspend fun request(block: suspend (AuthSession) -> HttpResponse): HttpResponse? {
        val session = authRepository.getSession() ?: return null
        val response = block(session)
        if (!isTokenExpired(response)) return response

        // Токен протух — обновляем и пробуем ещё раз
        if (authRepository.checkAccessToken() != TokenCheckResult.Valid) return response
        val newSession = authRepository.getSession() ?: return response
        return block(newSession)
    }

    /** Таблицы при протухшем токене отвечают 401, а Storage — 400 с текстом про exp/jwt. */
    private fun isTokenExpired(response: HttpResponse): Boolean =
        response.code == HttpURLConnection.HTTP_UNAUTHORIZED ||
            (!response.isSuccessful &&
                (response.body.contains("jwt expired") || response.body.contains("claim timestamp check failed")))
}
