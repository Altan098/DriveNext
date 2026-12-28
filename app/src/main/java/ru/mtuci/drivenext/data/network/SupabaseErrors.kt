package ru.mtuci.drivenext.data.network

import org.json.JSONObject

/** Превращает ответ Supabase с ошибкой в понятный пользователю текст. */
object SupabaseErrors {

    const val NETWORK_ERROR = "Не удалось связаться с сервером. Проверьте подключение к интернету."
    const val NOT_CONFIGURED =
        "Supabase не настроен: добавьте SUPABASE_URL и SUPABASE_ANON_KEY в local.properties."

    private val knownCodes = mapOf(
        "invalid_credentials" to "Неверная электронная почта или пароль.",
        "user_already_exists" to "Пользователь с такой электронной почтой уже зарегистрирован.",
        "email_exists" to "Пользователь с такой электронной почтой уже зарегистрирован.",
        "weak_password" to "Слишком простой пароль. Используйте не менее 6 символов.",
        "email_not_confirmed" to "Электронная почта не подтверждена. Проверьте письмо от Supabase.",
        "over_request_rate_limit" to "Слишком много запросов. Попробуйте позже.",
        "over_email_send_rate_limit" to "Слишком много писем. Попробуйте позже.",
        "validation_failed" to "Сервер отклонил введённые данные.",
        "signup_disabled" to "Регистрация новых пользователей отключена."
    )

    fun message(response: HttpResponse): String {
        val json = runCatching { JSONObject(response.body) }.getOrNull()
        val code = json?.optString("error_code")?.takeIf { it.isNotBlank() }
            ?: json?.optString("error")?.takeIf { it.isNotBlank() }
        code?.let { knownCodes[it] }?.let { return it }

        val text = json?.let { obj ->
            listOf("msg", "message", "error_description", "error")
                .firstNotNullOfOrNull { key -> obj.optString(key).takeIf { it.isNotBlank() } }
        } ?: response.body.take(200).ifBlank { "неизвестная ошибка" }
        return "Ошибка сервера (${response.code}): $text"
    }
}
