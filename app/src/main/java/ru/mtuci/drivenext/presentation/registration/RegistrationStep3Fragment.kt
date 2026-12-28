package ru.mtuci.drivenext.presentation.registration

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentRegistrationStep3Binding
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.presentation.common.CameraUriFactory
import ru.mtuci.drivenext.presentation.common.DateMaskWatcher
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showDatePicker
import ru.mtuci.drivenext.presentation.common.showError

/** Шаг 3: фото профиля, номер и дата выдачи ВУ, фото ВУ и паспорта. */
class RegistrationStep3Fragment : Fragment() {

    private var _binding: FragmentRegistrationStep3Binding? = null
    private val binding get() = _binding!!
    private val viewModel: RegistrationViewModel by activityViewModels { RegistrationViewModel.Factory }

    // Activity Result API: контракты регистрируются заранее, до старта фрагмента
    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) viewModel.onPhotoSelected(uri.toString())
    }

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        viewModel.onCameraResult(success)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegistrationStep3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            licenseNumberInput.setText(viewModel.licenseNumber)
            issueDateInput.setText(viewModel.issueDate)

            licenseNumberInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.LICENSE_NUMBER, it.toString()) }
            issueDateInput.addTextChangedListener(DateMaskWatcher(issueDateInput))
            issueDateInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.ISSUE_DATE, it.toString()) }
            issueDateLayout.setStartIconOnClickListener { openDatePicker() }

            avatarContainer.setOnClickListener { choosePhotoSource(PhotoTarget.AVATAR) }
            licensePhotoRow.setOnClickListener { choosePhotoSource(PhotoTarget.LICENSE) }
            passportPhotoRow.setOnClickListener { choosePhotoSource(PhotoTarget.PASSPORT) }
            nextButton.setOnClickListener { viewModel.onStep3Next() }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.step3NextEnabled.collect { binding.nextButton.isEnabled = it } }
                launch { viewModel.photos.collect { renderPhotos(it) } }
                launch {
                    viewModel.errors.collect { errors ->
                        binding.licenseNumberLayout.showError(errors[FormField.LICENSE_NUMBER])
                        binding.issueDateLayout.showError(errors[FormField.ISSUE_DATE])
                        markPhotoError(binding.licensePhotoText, FormField.LICENSE_PHOTO in errors)
                        markPhotoError(binding.passportPhotoText, FormField.PASSPORT_PHOTO in errors)
                    }
                }
            }
        }
    }

    /** Выбор источника: галерея (PickVisualMedia) или камера (TakePicture). */
    private fun choosePhotoSource(target: PhotoTarget) {
        viewModel.onPhotoTargetChosen(target)
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.photo_source_title)
            .setItems(arrayOf(getString(R.string.photo_source_gallery), getString(R.string.photo_source_camera))) { _, which ->
                if (which == 0) openGallery() else openCamera()
            }
            .show()
    }

    private fun openGallery() {
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun openCamera() {
        val outputUri = CameraUriFactory.create(requireContext())
        viewModel.onCameraLaunched(outputUri.toString())
        try {
            takePicture.launch(outputUri)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.camera_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun renderPhotos(photos: PhotosState) = with(binding) {
        if (photos.avatarUri != null) {
            avatarImage.setPadding(0, 0, 0, 0)
            avatarImage.setImageURI(Uri.parse(photos.avatarUri))
        }
        renderDocument(photos.licenseUri, licensePhotoPreview, licensePhotoIcon, licensePhotoText)
        renderDocument(photos.passportUri, passportPhotoPreview, passportPhotoIcon, passportPhotoText)
    }

    private fun renderDocument(uri: String?, preview: ImageView, icon: ImageView, text: TextView) {
        preview.setVisible(uri != null)
        icon.setVisible(uri == null)
        if (uri != null) {
            preview.setImageURI(Uri.parse(uri))
            text.setText(R.string.photo_uploaded)
            text.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
        }
    }

    private fun markPhotoError(text: TextView, hasError: Boolean) {
        if (hasError) {
            text.setText(R.string.error_photos)
            text.setTextColor(ContextCompat.getColor(requireContext(), R.color.error))
        }
    }

    private fun openDatePicker() {
        childFragmentManager.showDatePicker(
            title = getString(R.string.date_picker_issue),
            initial = viewModel.parsedDate(viewModel.issueDate),
            tag = "issue_date_picker"
        ) { date -> _binding?.issueDateInput?.setText(viewModel.formatDate(date)) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
