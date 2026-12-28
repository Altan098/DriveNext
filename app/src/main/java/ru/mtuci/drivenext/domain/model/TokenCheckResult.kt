package ru.mtuci.drivenext.domain.model

/** Результат проверки access-токена на сервере. */
sealed interface TokenCheckResult {
    data object Valid : TokenCheckResult
    data object Invalid : TokenCheckResult
    data class Error(val message: String) : TokenCheckResult
}
