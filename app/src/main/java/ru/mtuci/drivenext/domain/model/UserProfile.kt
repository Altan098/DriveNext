package ru.mtuci.drivenext.domain.model

/** Данные профиля для экранов «Настройки» и «Профиль». */
data class UserProfile(
    val firstName: String,
    val lastName: String,
    val middleName: String?,
    val email: String,
    val avatarPath: String?,
    /** Дата регистрации в формате yyyy-MM-dd (берётся из created_at). */
    val createdAt: String?,
    /** Номер водительского удостоверения (лаба 4, нужен для бронирования). */
    val licenseNumber: String? = null
) {
    val fullName: String get() = "$firstName $lastName"
}
