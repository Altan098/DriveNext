package ru.mtuci.drivenext.data.repository

import android.net.Uri
import org.json.JSONObject
import ru.mtuci.drivenext.data.local.AppPreferences
import ru.mtuci.drivenext.data.network.HttpResponse
import ru.mtuci.drivenext.data.network.SupabaseAuthApi
import ru.mtuci.drivenext.data.network.SupabaseErrors
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.AuthSession
import ru.mtuci.drivenext.domain.model.TokenCheckResult
import ru.mtuci.drivenext.domain.repository.AuthRepository
import java.io.IOException
import java.net.HttpURLConnection

class AuthRepositoryImpl(
    private val prefs: AppPreferences,
    private val api: SupabaseAuthApi
) : AuthRepository {

    override suspend fun checkAccessToken(): TokenCheckResult {
        val token = prefs.accessToken
        if (token.isNullOrBlank() || !api.isConfigured) return TokenCheckResult.Invalid

        return try {
            val response = api.getUser(token)
            when {
                response.isSuccessful -> TokenCheckResult.Valid
                response.code == HttpURLConnection.HTTP_UNAUTHORIZED ||
                    response.code == HttpURLConnection.HTTP_FORBIDDEN -> tryRefresh()
                else -> TokenCheckResult.Error(SupabaseErrors.message(response))
            }
        } catch (e: IOException) {
            TokenCheckResult.Error(SupabaseErrors.NETWORK_ERROR)
        }
    }

    /** access-токен живёт ~1 час; по refresh-токену получаем новый без повторного входа. */
    private suspend fun tryRefresh(): TokenCheckResult {
        val refreshToken = prefs.refreshToken
        if (refreshToken.isNullOrBlank()) {
            prefs.clearSession()
            return TokenCheckResult.Invalid
        }
        val response = api.refresh(refreshToken)
        val session = if (response.isSuccessful) parseSession(response.body) else null
        return if (session != null) {
            saveSession(session)
            TokenCheckResult.Valid
        } else {
            prefs.clearSession()
            TokenCheckResult.Invalid
        }
    }

    override suspend fun signIn(email: String, password: String): AppResult<AuthSession> = call {
        val response = api.signIn(email, password)
        if (!response.isSuccessful) return@call AppResult.Error(SupabaseErrors.message(response))
        prefs.lastEmail = email
        sessionOrError(response)
    }

    override suspend fun signUp(email: String, password: String): AppResult<AuthSession> = call {
        val response = api.signUp(email, password)
        if (!response.isSuccessful) {
            // Повторная попытка после сбоя на загрузке анкеты: аккаунт уже создан — просто входим
            val alreadyExists = response.body.contains("user_already_exists") || response.body.contains("email_exists")
            if (alreadyExists) {
                val retry = api.signIn(email, password)
                if (retry.isSuccessful) return@call sessionOrError(retry)
            }
            return@call AppResult.Error(SupabaseErrors.message(response))
        }
        parseSession(response.body)?.let { return@call AppResult.Success(it) }
        // Сессии нет — в проекте Supabase включено подтверждение почты
        AppResult.Error(
            "Аккаунт создан, но Supabase требует подтвердить электронную почту. " +
                "Отключите «Confirm email» в Authentication → Sign In / Providers → Email или подтвердите почту из письма."
        )
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> = call {
        val response = api.recover(email)
        if (response.isSuccessful) AppResult.Success(Unit) else AppResult.Error(SupabaseErrors.message(response))
    }

    override fun getGoogleAuthUrl(): AppResult<String> =
        if (api.isConfigured) AppResult.Success(api.googleAuthorizeUrl(OAUTH_REDIRECT_URL))
        else AppResult.Error(SupabaseErrors.NOT_CONFIGURED)

    override suspend fun completeOAuth(callbackUrl: String): AppResult<AuthSession> = call {
        val uri = Uri.parse(callbackUrl)
        // Supabase кладёт параметры во фрагмент (#access_token=...), ошибки — в query или во фрагмент
        val params = Uri.parse("drivenext://cb?" + (uri.encodedFragment ?: ""))
        val error = params.getQueryParameter("error_description") ?: uri.getQueryParameter("error_description")
            ?: params.getQueryParameter("error") ?: uri.getQueryParameter("error")
        if (error != null) return@call AppResult.Error("Вход через Google не выполнен: $error")

        val accessToken = params.getQueryParameter("access_token")
        val refreshToken = params.getQueryParameter("refresh_token")
        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
            return@call AppResult.Error("Вход через Google не выполнен: сервер не вернул токен.")
        }
        val user = api.getUser(accessToken)
        if (!user.isSuccessful) return@call AppResult.Error(SupabaseErrors.message(user))
        val userId = JSONObject(user.body).optString("id")
        AppResult.Success(AuthSession(accessToken, refreshToken, userId))
    }

    override fun saveSession(session: AuthSession) {
        prefs.accessToken = session.accessToken
        prefs.refreshToken = session.refreshToken
        prefs.userId = session.userId
    }

    override fun getLastEmail(): String? = prefs.lastEmail

    override fun clearSession() = prefs.clearSession()

    override fun getSession(): AuthSession? {
        val access = prefs.accessToken
        val refresh = prefs.refreshToken
        val userId = prefs.userId
        if (access.isNullOrBlank() || userId.isNullOrBlank()) return null
        return AuthSession(access, refresh.orEmpty(), userId)
    }

    private fun sessionOrError(response: HttpResponse): AppResult<AuthSession> =
        parseSession(response.body)?.let { AppResult.Success(it) }
            ?: AppResult.Error("Сервер вернул некорректный ответ.")

    private fun parseSession(body: String): AuthSession? = runCatching {
        val json = JSONObject(body)
        val access = json.optString("access_token")
        val refresh = json.optString("refresh_token")
        val userId = json.optJSONObject("user")?.optString("id").orEmpty()
        if (access.isBlank() || refresh.isBlank()) null else AuthSession(access, refresh, userId)
    }.getOrNull()

    /** Общая обёртка: проверка настроек Supabase и перехват сетевых ошибок. */
    private suspend fun <T> call(block: suspend () -> AppResult<T>): AppResult<T> {
        if (!api.isConfigured) return AppResult.Error(SupabaseErrors.NOT_CONFIGURED)
        return try {
            block()
        } catch (e: IOException) {
            AppResult.Error(SupabaseErrors.NETWORK_ERROR)
        } catch (e: org.json.JSONException) {
            AppResult.Error("Сервер вернул некорректный ответ.")
        }
    }

    companion object {
        /** Должен совпадать с intent-filter LoginActivity и Redirect URLs в Supabase. */
        const val OAUTH_REDIRECT_URL = "drivenext://login-callback"
    }
}
