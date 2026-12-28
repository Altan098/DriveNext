package ru.mtuci.drivenext.presentation.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.mtuci.drivenext.App
import ru.mtuci.drivenext.domain.model.AppResult
import ru.mtuci.drivenext.domain.model.UserProfile
import ru.mtuci.drivenext.domain.usecase.GetAvatarUseCase
import ru.mtuci.drivenext.domain.usecase.GetProfileUseCase
import ru.mtuci.drivenext.domain.usecase.LogoutUseCase
import ru.mtuci.drivenext.domain.usecase.UpdateAvatarUseCase

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: UserProfile? = null,
    val avatar: Bitmap? = null
)

sealed interface ProfileEvent {
    data class ShowError(val message: String) : ProfileEvent
    data object AvatarSaved : ProfileEvent
    data object LoggedOut : ProfileEvent
}

/** Общая ViewModel для экранов «Настройки» и «Профиль». */
class ProfileViewModel(
    private val getProfile: GetProfileUseCase,
    private val getAvatar: GetAvatarUseCase,
    private val updateAvatar: UpdateAvatarUseCase,
    private val logout: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            when (val result = getProfile()) {
                is AppResult.Success -> {
                    _state.value = _state.value.copy(profile = result.data)
                    result.data.avatarPath?.let { loadAvatar(it) }
                }
                is AppResult.Error -> _events.send(ProfileEvent.ShowError(result.message))
            }
            _state.value = _state.value.copy(isLoading = false)
        }
    }

    /** Пользователь выбрал новое фото — загружаем его на сервер и сохраняем в профиле. */
    fun onAvatarPicked(uri: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            when (val result = updateAvatar(uri)) {
                is AppResult.Success -> {
                    loadAvatar(result.data)
                    _events.send(ProfileEvent.AvatarSaved)
                }
                is AppResult.Error -> _events.send(ProfileEvent.ShowError(result.message))
            }
            _state.value = _state.value.copy(isLoading = false)
        }
    }

    fun onLogoutClicked() {
        logout()
        viewModelScope.launch { _events.send(ProfileEvent.LoggedOut) }
    }

    private suspend fun loadAvatar(path: String) {
        val bytes = getAvatar(path) ?: return
        val bitmap = withContext(Dispatchers.Default) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size) }
        _state.value = _state.value.copy(avatar = bitmap)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                ProfileViewModel(c.getProfileUseCase, c.getAvatarUseCase, c.updateAvatarUseCase, c.logoutUseCase)
            }
        }
    }
}
