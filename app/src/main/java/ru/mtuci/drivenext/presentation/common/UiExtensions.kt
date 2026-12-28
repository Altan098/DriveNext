package ru.mtuci.drivenext.presentation.common

import android.content.Context
import android.view.View
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.domain.validation.ValidationError

/** Диалог с текстом ошибки (требование: ошибки сервера показываются в диалоговом окне). */
fun Context.showErrorDialog(message: String, onDismiss: (() -> Unit)? = null) {
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.error_title)
        .setMessage(message)
        .setPositiveButton(android.R.string.ok) { _, _ -> onDismiss?.invoke() }
        .setOnCancelListener { onDismiss?.invoke() }
        .show()
}

fun Context.showInfoDialog(message: String) {
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.info_title)
        .setMessage(message)
        .setPositiveButton(android.R.string.ok, null)
        .show()
}

fun View.setVisible(visible: Boolean) {
    visibility = if (visible) View.VISIBLE else View.GONE
}

/** Текст ошибки валидации из ресурсов. */
fun ValidationError.messageRes(): Int = when (this) {
    ValidationError.REQUIRED -> R.string.error_required
    ValidationError.EMAIL_INVALID -> R.string.error_email
    ValidationError.PASSWORD_TOO_SHORT -> R.string.error_password_short
    ValidationError.PASSWORDS_MISMATCH -> R.string.error_passwords_mismatch
    ValidationError.TERMS_NOT_ACCEPTED -> R.string.error_terms
    ValidationError.BIRTH_DATE_INVALID -> R.string.error_birth_date
    ValidationError.LICENSE_NUMBER_INVALID -> R.string.error_license_number
    ValidationError.ISSUE_DATE_INVALID -> R.string.error_issue_date
    ValidationError.PHOTO_MISSING -> R.string.error_photos
    ValidationError.CAR_YEAR_INVALID -> R.string.error_car_year
}

/** Показать или убрать ошибку под полем ввода. */
fun TextInputLayout.showError(error: ValidationError?) {
    this.error = error?.let { context.getString(it.messageRes()) }
}
