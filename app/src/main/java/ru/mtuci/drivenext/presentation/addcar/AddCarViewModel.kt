package ru.mtuci.drivenext.presentation.addcar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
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
import ru.mtuci.drivenext.domain.model.UserCar
import ru.mtuci.drivenext.domain.usecase.SaveCarPhotosUseCase
import ru.mtuci.drivenext.domain.usecase.SaveUserCarUseCase
import ru.mtuci.drivenext.domain.validation.FormValidator
import ru.mtuci.drivenext.domain.validation.ValidationErrors
import java.util.UUID

sealed interface AddCarEvent {
    data object OpenStep2 : AddCarEvent
    data object OpenPhotos : AddCarEvent
    data object Completed : AddCarEvent
    data class ShowError(val message: String) : AddCarEvent
}

enum class CarField { ADDRESS, YEAR, BRAND, MODEL, MILEAGE, DESCRIPTION }


class AddCarViewModel(
    private val savedState: SavedStateHandle,
    private val validator: FormValidator,
    private val saveUserCar: SaveUserCarUseCase,
    private val saveCarPhotos: SaveCarPhotosUseCase
) : ViewModel() {


    private val carId: String =
        savedState[KEY_ID] ?: UUID.randomUUID().toString().also { savedState[KEY_ID] = it }


    val transmission: String? get() = savedState[KEY_TRANSMISSION]

    private val _step1Enabled = MutableStateFlow(false)
    val step1Enabled: StateFlow<Boolean> = _step1Enabled.asStateFlow()

    private val _step2Enabled = MutableStateFlow(false)
    val step2Enabled: StateFlow<Boolean> = _step2Enabled.asStateFlow()

    private val _errors = MutableStateFlow<ValidationErrors>(emptyMap())
    val errors: StateFlow<ValidationErrors> = _errors.asStateFlow()


    val photos: StateFlow<List<String>> = savedState.getStateFlow(KEY_PHOTOS, arrayListOf())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _events = Channel<AddCarEvent>(Channel.BUFFERED)
    val events: Flow<AddCarEvent> = _events.receiveAsFlow()

    init {
        updateButtons()
    }

    fun text(field: CarField): String = savedState[field.name] ?: ""

    fun onTextChanged(field: CarField, value: String) {
        savedState[field.name] = value
        if (field == CarField.YEAR) _errors.value = emptyMap()
        updateButtons()
    }

    fun onTransmissionSelected(value: String?) {
        savedState[KEY_TRANSMISSION] = value
        updateButtons()
    }

    private fun updateButtons() {
        _step1Enabled.value = text(CarField.ADDRESS).isNotBlank()
        _step2Enabled.value = transmission != null && CarField.entries.all { text(it).isNotBlank() }
    }

    // ---------- Шаг 1: адрес ----------
    fun onStep1Next() {
        if (_step1Enabled.value) viewModelScope.launch { _events.send(AddCarEvent.OpenStep2) }
    }

    // ---------- Шаг 2: данные автомобиля ----------
    fun onStep2Send() {
        val errors = validator.validateCar(text(CarField.YEAR))
        _errors.value = errors
        if (errors.isNotEmpty()) return
        val car = buildCar() ?: return
        send(AddCarEvent.OpenPhotos) { saveUserCar(car) }
    }

    // ---------- Шаг 3: фотографии ----------

    fun addPhotos(uris: List<String>): Boolean {
        val all = (photos.value + uris).distinct()
        savedState[KEY_PHOTOS] = ArrayList(all.take(UserCar.MAX_PHOTOS))
        return all.size <= UserCar.MAX_PHOTOS
    }

    fun removePhoto(uri: String) {
        savedState[KEY_PHOTOS] = ArrayList(photos.value - uri)
    }


    private var cameraQueue: List<String>
        get() = savedState.get<ArrayList<String>>(KEY_CAMERA).orEmpty()
        set(value) {
            savedState[KEY_CAMERA] = ArrayList(value)
        }

    fun startCameraSeries(uris: List<String>) {
        cameraQueue = uris
    }

    fun nextCameraUri(): String? = cameraQueue.firstOrNull()


    fun onPhotoTaken() {
        val uri = nextCameraUri() ?: return
        cameraQueue = cameraQueue.drop(1)
        addPhotos(listOf(uri))
    }


    fun finishCameraSeries(): List<String> = cameraQueue.also { cameraQueue = emptyList() }

    fun onPhotosNext() {
        if (photos.value.isEmpty()) return
        val car = buildCar() ?: return
        send(AddCarEvent.Completed) { saveCarPhotos(car, photos.value) }
    }

    private fun buildCar(): UserCar? {
        return UserCar(
            id = carId,
            address = text(CarField.ADDRESS).trim(),
            year = text(CarField.YEAR).trim().toIntOrNull() ?: return null,
            brand = text(CarField.BRAND).trim(),
            model = text(CarField.MODEL).trim(),
            transmission = transmission ?: return null,
            mileage = text(CarField.MILEAGE).trim().toIntOrNull() ?: return null,
            description = text(CarField.DESCRIPTION).trim()
        )
    }


    private fun send(onSuccess: AddCarEvent, request: suspend () -> AppResult<Unit>) {
        if (_isLoading.value) return
        _isLoading.value = true
        viewModelScope.launch {
            val result = request()
            _isLoading.value = false
            when (result) {
                is AppResult.Success -> _events.send(onSuccess)
                is AppResult.Error -> _events.send(AddCarEvent.ShowError(result.message))
            }
        }
    }

    companion object {
        private const val KEY_ID = "car_id"
        private const val KEY_TRANSMISSION = "transmission"
        private const val KEY_PHOTOS = "photos"
        private const val KEY_CAMERA = "camera_queue"

        val Factory = viewModelFactory {
            initializer {
                val c = (this[APPLICATION_KEY] as App).container
                AddCarViewModel(
                    createSavedStateHandle(), c.formValidator, c.saveUserCarUseCase, c.saveCarPhotosUseCase
                )
            }
        }
    }
}
