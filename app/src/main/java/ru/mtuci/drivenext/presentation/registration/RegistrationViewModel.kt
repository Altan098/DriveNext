package ru.mtuci.drivenext.presentation.registration

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.Gender
import ru.mtuci.drivenext.domain.model.RegistrationForm
import ru.mtuci.drivenext.domain.usecase.RegisterUseCase
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.domain.validation.FormValidator
import ru.mtuci.drivenext.domain.validation.ValidationError
import ru.mtuci.drivenext.domain.validation.ValidationErrors
import java.time.LocalDate

enum class PhotoTarget { AVATAR, LICENSE, PASSPORT }

data class PhotosState(
    val avatarUri: String? = null,
    val licenseUri: String? = null,
    val passportUri: String? = null
)

sealed interface RegistrationEvent {
    data object OpenStep2 : RegistrationEvent
    data object OpenStep3 : RegistrationEvent
    data object Completed : RegistrationEvent
    data class ShowMessage(@StringRes val messageRes: Int) : RegistrationEvent
    data class ShowError(val message: String) : RegistrationEvent
}

/**
 * Общая ViewModel трёх шагов регистрации (живёт в RegistrationActivity),
 * поэтому при возврате на предыдущий шаг введённые данные сохраняются.
 */
class RegistrationViewModel(
    private val validator: FormValidator,
    private val register: RegisterUseCase
) : ViewModel() {

    // Черновик анкеты (источник правды для полей при пересоздании фрагментов)
    var email = ""; private set
    var password = ""; private set
    var confirmPassword = ""; private set
    var termsAccepted = false; private set
    var lastName = ""; private set
    var firstName = ""; private set
    var middleName = ""; private set
    var birthDate = ""; private set
    var gender: Gender? = null; private set
    var licenseNumber = ""; private set
    var issueDate = ""; private set

    private val _errors = MutableStateFlow<ValidationErrors>(emptyMap())
    val errors: StateFlow<ValidationErrors> = _errors.asStateFlow()

    private val _photos = MutableStateFlow(PhotosState())
    val photos: StateFlow<PhotosState> = _photos.asStateFlow()

    private val _step2NextEnabled = MutableStateFlow(false)
    val step2NextEnabled: StateFlow<Boolean> = _step2NextEnabled.asStateFlow()

    private val _step3NextEnabled = MutableStateFlow(false)
    val step3NextEnabled: StateFlow<Boolean> = _step3NextEnabled.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _events = Channel<RegistrationEvent>(Channel.BUFFERED)
    val events: Flow<RegistrationEvent> = _events.receiveAsFlow()

    // Для какого поля выбирается фото и куда камера сохраняет снимок
    private var pendingTarget: PhotoTarget? = null
    private var pendingCameraUri: String? = null

    fun onFieldChanged(field: FormField, value: String) {
        when (field) {
            FormField.EMAIL -> email = value
            FormField.PASSWORD -> password = value
            FormField.CONFIRM_PASSWORD -> confirmPassword = value
            FormField.LAST_NAME -> lastName = value
            FormField.FIRST_NAME -> firstName = value
            FormField.BIRTH_DATE -> birthDate = value
            FormField.LICENSE_NUMBER -> licenseNumber = value
            FormField.ISSUE_DATE -> issueDate = value
            else -> Unit
        }
        clearError(field)
        updateButtons()
    }

    fun onMiddleNameChanged(value: String) {
        middleName = value
    }

    fun onTermsChanged(accepted: Boolean) {
        termsAccepted = accepted
        clearError(FormField.TERMS)
    }

    fun onGenderSelected(value: Gender) {
        gender = value
        clearError(FormField.GENDER)
    }

    fun parsedDate(text: String): LocalDate? = validator.parseDate(text)
    fun formatDate(date: LocalDate): String = validator.formatDate(date)

    // ---------- Шаг 1 ----------
    fun onStep1Next() {
        val errors = validator.validateStep1(email, password, confirmPassword, termsAccepted)
        _errors.value = errors
        if (errors.isEmpty()) send(RegistrationEvent.OpenStep2)
    }

    // ---------- Шаг 2 ----------
    fun onStep2Next() {
        val errors = validator.validateStep2(lastName, firstName, birthDate, gender != null)
        _errors.value = errors
        when {
            errors.isEmpty() -> send(RegistrationEvent.OpenStep3)
            errors.containsValue(ValidationError.REQUIRED) ->
                send(RegistrationEvent.ShowMessage(R.string.error_fill_required))
        }
    }

    // ---------- Шаг 3 ----------
    fun onPhotoTargetChosen(target: PhotoTarget) {
        pendingTarget = target
    }

    fun onCameraLaunched(outputUri: String) {
        pendingCameraUri = outputUri
    }

    fun onCameraResult(success: Boolean) {
        val uri = pendingCameraUri
        if (success && uri != null) onPhotoSelected(uri)
        pendingCameraUri = null
    }

    fun onPhotoSelected(uri: String) {
        _photos.value = when (pendingTarget) {
            PhotoTarget.AVATAR -> _photos.value.copy(avatarUri = uri)
            PhotoTarget.LICENSE -> _photos.value.copy(licenseUri = uri).also { clearError(FormField.LICENSE_PHOTO) }
            PhotoTarget.PASSPORT -> _photos.value.copy(passportUri = uri).also { clearError(FormField.PASSPORT_PHOTO) }
            null -> _photos.value
        }
        pendingTarget = null
    }

    fun onStep3Next() {
        if (_isLoading.value) return
        val photos = _photos.value
        val errors = validator.validateStep3(
            licenseNumber, issueDate, validator.parseDate(birthDate),
            hasLicensePhoto = photos.licenseUri != null,
            hasPassportPhoto = photos.passportUri != null
        )
        _errors.value = errors
        if (errors.isNotEmpty()) {
            val textErrors = errors.filterKeys { it != FormField.LICENSE_PHOTO && it != FormField.PASSPORT_PHOTO }
            when {
                textErrors.containsValue(ValidationError.REQUIRED) ->
                    send(RegistrationEvent.ShowMessage(R.string.error_fill_required))
                textErrors.isEmpty() -> send(RegistrationEvent.ShowMessage(R.string.error_photos))
            }
            return
        }
        submit(photos)
    }

    private fun submit(photos: PhotosState) {
        val form = RegistrationForm(
            email = email,
            password = password,
            lastName = lastName,
            firstName = firstName,
            middleName = middleName.ifBlank { null },
            birthDate = validator.parseDate(birthDate) ?: return,
            gender = gender ?: return,
            licenseNumber = licenseNumber,
            licenseIssueDate = validator.parseDate(issueDate) ?: return,
            avatarUri = photos.avatarUri,
            licensePhotoUri = photos.licenseUri ?: return,
            passportPhotoUri = photos.passportUri ?: return
        )
        viewModelScope.launch {
            _isLoading.value = true
            try {
                when (val result = register(form)) {
                    is AppResult.Success -> _events.send(RegistrationEvent.Completed)
                    is AppResult.Error -> _events.send(RegistrationEvent.ShowError(result.message))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.send(RegistrationEvent.ShowError(e.localizedMessage ?: "Неизвестная ошибка"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun clearError(field: FormField) {
        if (field in _errors.value) _errors.value = _errors.value - field
    }

    /** «Далее» на шагах 2 и 3 активна только после заполнения обязательных полей. */
    private fun updateButtons() {
        _step2NextEnabled.value = lastName.isNotBlank() && firstName.isNotBlank() && birthDate.isNotBlank()
        _step3NextEnabled.value = licenseNumber.isNotBlank() && issueDate.isNotBlank()
    }

    private fun send(event: RegistrationEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                RegistrationViewModel(c.formValidator, c.registerUseCase)
            }
        }
    }
}
