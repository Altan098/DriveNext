package ru.mtuci.drivenext.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.usecase.CompleteGoogleSignInUseCase
import ru.mtuci.drivenext.domain.usecase.GetGoogleAuthUrlUseCase
import ru.mtuci.drivenext.domain.usecase.GetLastEmailUseCase
import ru.mtuci.drivenext.domain.usecase.LoginUseCase
import ru.mtuci.drivenext.domain.usecase.ResetPasswordUseCase
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.domain.validation.FormValidator
import ru.mtuci.drivenext.domain.validation.ValidationError

data class LoginUiState(
    val isLoginEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: ValidationError? = null,
    val passwordError: ValidationError? = null
)

sealed interface LoginEvent {
    data object OpenMain : LoginEvent
    data class OpenBrowser(val url: String) : LoginEvent
    data class ShowError(val message: String) : LoginEvent
    data class PasswordResetSent(val email: String) : LoginEvent
}

class LoginViewModel(
    private val validator: FormValidator,
    private val login: LoginUseCase,
    private val resetPassword: ResetPasswordUseCase,
    private val getGoogleAuthUrl: GetGoogleAuthUrlUseCase,
    private val completeGoogleSignIn: CompleteGoogleSignInUseCase,
    getLastEmail: GetLastEmailUseCase
) : ViewModel() {

    val initialEmail: String = getLastEmail().orEmpty()

    private var email = initialEmail
    private var password = ""

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onEmailChanged(value: String) {
        email = value
        _state.value = _state.value.copy(emailError = null, isLoginEnabled = isFilled())
    }

    fun onPasswordChanged(value: String) {
        password = value
        _state.value = _state.value.copy(passwordError = null, isLoginEnabled = isFilled())
    }

    /** «Войти» активна только когда заполнены все поля. */
    private fun isFilled() = email.isNotBlank() && password.isNotEmpty()

    fun onLoginClicked() {
        if (_state.value.isLoading) return
        val errors = validator.validateLogin(email, password)
        if (errors.isNotEmpty()) {
            _state.value = _state.value.copy(
                emailError = errors[FormField.EMAIL],
                passwordError = errors[FormField.PASSWORD]
            )
            return
        }
        runWithLoading {
            when (val result = login(email, password)) {
                is AppResult.Success -> _events.send(LoginEvent.OpenMain)
                is AppResult.Error -> _events.send(LoginEvent.ShowError(result.message))
            }
        }
    }

    fun onForgotPasswordClicked() {
        if (!validator.isEmailValid(email)) {
            _state.value = _state.value.copy(emailError = ValidationError.EMAIL_INVALID)
            return
        }
        runWithLoading {
            when (val result = resetPassword(email)) {
                is AppResult.Success -> _events.send(LoginEvent.PasswordResetSent(email.trim()))
                is AppResult.Error -> _events.send(LoginEvent.ShowError(result.message))
            }
        }
    }

    fun onGoogleClicked() {
        viewModelScope.launch {
            when (val result = getGoogleAuthUrl()) {
                is AppResult.Success -> _events.send(LoginEvent.OpenBrowser(result.data))
                is AppResult.Error -> _events.send(LoginEvent.ShowError(result.message))
            }
        }
    }

    /** Supabase вернул пользователя в приложение по ссылке drivenext://login-callback#access_token=... */
    fun onOAuthCallback(url: String) {
        runWithLoading {
            when (val result = completeGoogleSignIn(url)) {
                is AppResult.Success -> _events.send(LoginEvent.OpenMain)
                is AppResult.Error -> _events.send(LoginEvent.ShowError(result.message))
            }
        }
    }

    private fun runWithLoading(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            try {
                block()
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                LoginViewModel(
                    c.formValidator, c.loginUseCase, c.resetPasswordUseCase,
                    c.getGoogleAuthUrlUseCase, c.completeGoogleSignInUseCase, c.getLastEmailUseCase
                )
            }
        }
    }
}
