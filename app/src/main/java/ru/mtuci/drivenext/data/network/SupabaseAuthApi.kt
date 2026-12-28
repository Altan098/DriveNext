package ru.mtuci.drivenext.data.network

import android.net.Uri
import org.json.JSONObject

class SupabaseAuthApi(private val client: SupabaseClient) {

    val isConfigured: Boolean get() = client.isConfigured

    suspend fun signIn(email: String, password: String): HttpResponse = client.request(
        method = "POST",
        path = "/auth/v1/token?grant_type=password",
        body = JSONObject().put("email", email).put("password", password).bytes()
    )

    suspend fun signUp(email: String, password: String): HttpResponse = client.request(
        method = "POST",
        path = "/auth/v1/signup",
        body = JSONObject().put("email", email).put("password", password).bytes()
    )

    suspend fun refresh(refreshToken: String): HttpResponse = client.request(
        method = "POST",
        path = "/auth/v1/token?grant_type=refresh_token",
        body = JSONObject().put("refresh_token", refreshToken).bytes()
    )

    suspend fun getUser(accessToken: String): HttpResponse =
        client.request(method = "GET", path = "/auth/v1/user", accessToken = accessToken)

    suspend fun recover(email: String): HttpResponse = client.request(
        method = "POST",
        path = "/auth/v1/recover",
        body = JSONObject().put("email", email).bytes()
    )

    /** Страница входа через Google; после входа Supabase откроет [redirectUrl] с токенами. */
    fun googleAuthorizeUrl(redirectUrl: String): String =
        "${client.baseUrl}/auth/v1/authorize?provider=google&redirect_to=${Uri.encode(redirectUrl)}"

    private fun JSONObject.bytes(): ByteArray = toString().toByteArray(Charsets.UTF_8)
}
