package ru.mtuci.drivenext.domain.model

import java.time.LocalDate

enum class Gender { MALE, FEMALE }

/** Все данные, собранные на трёх шагах регистрации. */
data class RegistrationForm(
    val email: String,
    val password: String,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val birthDate: LocalDate,
    val gender: Gender,
    val licenseNumber: String,
    val licenseIssueDate: LocalDate,
    /** Uri фотографий (content://...) — необязательное фото профиля и два обязательных документа. */
    val avatarUri: String?,
    val licensePhotoUri: String,
    val passportPhotoUri: String
)
