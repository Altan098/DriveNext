package ru.mtuci.drivenext.presentation.onboarding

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
import ru.mtuci.drivenext.domain.usecase.CompleteOnboardingUseCase

data class OnboardingUiState(
    val currentPage: Int = 0,
    val pageCount: Int
) {
    val isLastPage: Boolean get() = currentPage == pageCount - 1
}

sealed interface OnboardingEvent {
    data class ScrollToPage(val page: Int) : OnboardingEvent
    data object NavigateToLogin : OnboardingEvent
}

class OnboardingViewModel(
    private val completeOnboarding: CompleteOnboardingUseCase,
    pageCount: Int
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState(pageCount = pageCount))
    val state: StateFlow<OnboardingUiState> = _state.asStateFlow()

    private val _events = Channel<OnboardingEvent>(Channel.BUFFERED)
    val events: Flow<OnboardingEvent> = _events.receiveAsFlow()

    fun onPageSelected(position: Int) {
        _state.value = _state.value.copy(currentPage = position)
    }

    /** «Далее» листает вперёд, на последнем слайде кнопка становится «Поехали». */
    fun onNextClicked() {
        val current = _state.value
        if (current.isLastPage) finishOnboarding()
        else viewModelScope.launch { _events.send(OnboardingEvent.ScrollToPage(current.currentPage + 1)) }
    }

    fun onSkipClicked() = finishOnboarding()

    private fun finishOnboarding() {
        // Запоминаем, что онбординг пройден — повторно он не покажется
        completeOnboarding()
        viewModelScope.launch { _events.send(OnboardingEvent.NavigateToLogin) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as App
                OnboardingViewModel(app.container.completeOnboardingUseCase, OnboardingPages.all.size)
            }
        }
    }
}
