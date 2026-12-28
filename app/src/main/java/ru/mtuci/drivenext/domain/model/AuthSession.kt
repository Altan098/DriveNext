package ru.mtuci.drivenext.domain.model

/** Активная сессия пользователя Supabase. */
data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String
)
