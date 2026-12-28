package ru.mtuci.drivenext.domain.model

/** Результат операции: успех с данными или ошибка с текстом для пользователя. */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Error(val message: String) : AppResult<Nothing>
}
