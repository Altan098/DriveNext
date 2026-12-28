package ru.mtuci.drivenext.domain.model

/** Экран, на который нужно перейти после загрузки приложения. */
enum class StartDestination {
    NO_CONNECTION,
    ONBOARDING,
    LOGIN,
    MAIN
}

/**
 * Результат определения стартового экрана.
 * [errorMessage] заполняется, если сервер вернул ошибку — её нужно показать в диалоге.
 */
data class StartResult(
    val destination: StartDestination,
    val errorMessage: String? = null
)
