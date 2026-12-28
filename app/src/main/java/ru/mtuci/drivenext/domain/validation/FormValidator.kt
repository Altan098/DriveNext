package ru.mtuci.drivenext.domain.validation

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

/** Поля форм входа и регистрации. */
enum class FormField {
    EMAIL, PASSWORD, CONFIRM_PASSWORD, TERMS,
    LAST_NAME, FIRST_NAME, BIRTH_DATE, GENDER,
    LICENSE_NUMBER, ISSUE_DATE, LICENSE_PHOTO, PASSPORT_PHOTO,
    CAR_YEAR
}

/** Типы ошибок валидации (тексты подставляет слой представления). */
enum class ValidationError {
    REQUIRED,
    EMAIL_INVALID,
    PASSWORD_TOO_SHORT,
    PASSWORDS_MISMATCH,
    TERMS_NOT_ACCEPTED,
    BIRTH_DATE_INVALID,
    LICENSE_NUMBER_INVALID,
    ISSUE_DATE_INVALID,
    PHOTO_MISSING,
    CAR_YEAR_INVALID
}

typealias ValidationErrors = Map<FormField, ValidationError>

/**
 * Правила проверки форм. Чистый Kotlin без Android — легко тестировать.
 * [today] передаётся снаружи, чтобы в тестах можно было подставить фиксированную дату.
 */
class FormValidator(private val today: () -> LocalDate = { LocalDate.now() }) {

    /** Дата в формате ДД/ММ/ГГГГ, «строгий» разбор: 31/02/2000 — ошибка. */
    fun parseDate(text: String): LocalDate? = try {
        LocalDate.parse(text.trim(), DATE_FORMAT)
    } catch (e: DateTimeParseException) {
        null
    }

    fun formatDate(date: LocalDate): String = date.format(DATE_FORMAT)

    /** name@domainname.com или .ru */
    fun isEmailValid(email: String): Boolean = EMAIL_REGEX.matches(email.trim())

    fun validateLogin(email: String, password: String): ValidationErrors = buildMap {
        when {
            email.isBlank() -> put(FormField.EMAIL, ValidationError.REQUIRED)
            !isEmailValid(email) -> put(FormField.EMAIL, ValidationError.EMAIL_INVALID)
        }
        if (password.isEmpty()) put(FormField.PASSWORD, ValidationError.REQUIRED)
    }

    /** Шаг 1: почта, пароль, повтор пароля, согласие с условиями. */
    fun validateStep1(email: String, password: String, confirm: String, termsAccepted: Boolean): ValidationErrors =
        buildMap {
            when {
                email.isBlank() -> put(FormField.EMAIL, ValidationError.REQUIRED)
                !isEmailValid(email) -> put(FormField.EMAIL, ValidationError.EMAIL_INVALID)
            }
            when {
                password.isEmpty() -> put(FormField.PASSWORD, ValidationError.REQUIRED)
                password.length < MIN_PASSWORD_LENGTH -> put(FormField.PASSWORD, ValidationError.PASSWORD_TOO_SHORT)
            }
            when {
                confirm.isEmpty() -> put(FormField.CONFIRM_PASSWORD, ValidationError.REQUIRED)
                confirm != password -> put(FormField.CONFIRM_PASSWORD, ValidationError.PASSWORDS_MISMATCH)
            }
            if (!termsAccepted) put(FormField.TERMS, ValidationError.TERMS_NOT_ACCEPTED)
        }

    /** Шаг 2: ФИО, дата рождения, пол. Арендатору должно быть от 18 до 100 лет. */
    fun validateStep2(lastName: String, firstName: String, birthDate: String, genderSelected: Boolean): ValidationErrors =
        buildMap {
            if (lastName.isBlank()) put(FormField.LAST_NAME, ValidationError.REQUIRED)
            if (firstName.isBlank()) put(FormField.FIRST_NAME, ValidationError.REQUIRED)
            if (birthDate.isBlank()) {
                put(FormField.BIRTH_DATE, ValidationError.REQUIRED)
            } else {
                val date = parseDate(birthDate)
                val now = today()
                if (date == null || date.isAfter(now.minusYears(MIN_AGE)) || date.isBefore(now.minusYears(MAX_AGE))) {
                    put(FormField.BIRTH_DATE, ValidationError.BIRTH_DATE_INVALID)
                }
            }
            if (!genderSelected) put(FormField.GENDER, ValidationError.REQUIRED)
        }

    /** Шаг 3: номер ВУ (10 символов), дата выдачи, фото документов. */
    fun validateStep3(
        licenseNumber: String,
        issueDate: String,
        birthDate: LocalDate?,
        hasLicensePhoto: Boolean,
        hasPassportPhoto: Boolean
    ): ValidationErrors = buildMap {
        when {
            licenseNumber.isBlank() -> put(FormField.LICENSE_NUMBER, ValidationError.REQUIRED)
            licenseNumber.trim().length != LICENSE_NUMBER_LENGTH ->
                put(FormField.LICENSE_NUMBER, ValidationError.LICENSE_NUMBER_INVALID)
        }
        if (issueDate.isBlank()) {
            put(FormField.ISSUE_DATE, ValidationError.REQUIRED)
        } else {
            val date = parseDate(issueDate)
            val tooEarly = date != null && birthDate != null && date.isBefore(birthDate.plusYears(MIN_LICENSE_AGE))
            if (date == null || date.isAfter(today()) || tooEarly) {
                put(FormField.ISSUE_DATE, ValidationError.ISSUE_DATE_INVALID)
            }
        }
        if (!hasLicensePhoto) put(FormField.LICENSE_PHOTO, ValidationError.PHOTO_MISSING)
        if (!hasPassportPhoto) put(FormField.PASSPORT_PHOTO, ValidationError.PHOTO_MISSING)
    }

    /** Лаба 5: год выпуска автомобиля — от 1950 до текущего. */
    fun validateCar(year: String): ValidationErrors = buildMap {
        val number = year.trim().toIntOrNull()
        when {
            year.isBlank() -> put(FormField.CAR_YEAR, ValidationError.REQUIRED)
            number == null || number < MIN_CAR_YEAR || number > today().year ->
                put(FormField.CAR_YEAR, ValidationError.CAR_YEAR_INVALID)
        }
    }

    companion object {
        const val MIN_PASSWORD_LENGTH = 6 // минимум Supabase Auth
        const val LICENSE_NUMBER_LENGTH = 10
        private const val MIN_CAR_YEAR = 1950
        private const val MIN_AGE = 18L
        private const val MAX_AGE = 100L
        private const val MIN_LICENSE_AGE = 16L

        private val EMAIL_REGEX =
            Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.(com|ru)$", RegexOption.IGNORE_CASE)

        private val DATE_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT)
    }
}
