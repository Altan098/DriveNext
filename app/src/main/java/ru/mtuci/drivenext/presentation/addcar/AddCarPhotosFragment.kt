package ru.mtuci.drivenext.presentation.addcar

import android.content.ActivityNotFoundException
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentAddCarPhotosBinding
import ru.mtuci.drivenext.domain.model.UserCar
import ru.mtuci.drivenext.presentation.common.CameraUriFactory


class AddCarPhotosFragment : Fragment() {

    private var _binding: FragmentAddCarPhotosBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    // Множественный выбор из галереи: возвращает список Uri (пустой, если пользователь ничего не выбрал)
    private val pickImages = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(UserCar.MAX_PHOTOS)
    ) { uris: List<Uri> -> onImagesPicked(uris) }

    private val pickFiles = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> -> onImagesPicked(uris) }

    // Камера за один запуск делает один снимок, поэтому серия — это несколько запусков подряд
    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success: Boolean ->
        if (success) {
            viewModel.onPhotoTaken()
            if (viewModel.nextCameraUri() != null) askOneMorePhoto()
        } else {
            finishCameraSeries()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddCarPhotosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = CarPhotosAdapter(
            scope = viewLifecycleOwner.lifecycleScope,
            resolver = requireContext().contentResolver,
            onAddClick = { choosePhotoSource() },
            onPhotoClick = { askDeletePhoto(it) }
        )
        // Две колонки, первая фотография — на всю ширину
        val layoutManager = GridLayoutManager(requireContext(), 2)
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int = if (position == 0) 2 else 1
        }
        binding.photosList.layoutManager = layoutManager
        binding.photosList.adapter = adapter
        binding.nextButton.setOnClickListener { viewModel.onPhotosNext() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.photos.collect { photos ->
                    adapter.submitList(photos)
                    binding.nextButton.isEnabled = photos.isNotEmpty()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AddCarActivity).setToolbarTitle(R.string.car_photos_title)
    }

    private fun choosePhotoSource() {
        val sources = arrayOf(
            getString(R.string.photo_source_gallery),
            getString(R.string.car_photos_files),
            getString(R.string.photo_source_camera)
        )
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.photo_source_title)
            .setItems(sources) { _, which ->
                when (which) {
                    0 -> pickImages.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                    1 -> pickFiles.launch(arrayOf("image/*"))
                    else -> startCameraSeries()
                }
            }
            .show()
    }

    private fun onImagesPicked(uris: List<Uri>) {
        val allAdded = viewModel.addPhotos(uris.map { it.toString() })
        if (!allAdded) {
            val text = getString(R.string.car_photos_limit, UserCar.MAX_PHOTOS)
            Toast.makeText(requireContext(), text, Toast.LENGTH_LONG).show()
        }
    }


    private fun startCameraSeries() {
        finishCameraSeries() // вдруг осталась незаконченная серия
        val count = UserCar.MAX_PHOTOS - viewModel.photos.value.size
        viewModel.startCameraSeries(List(count) { CameraUriFactory.create(requireContext()).toString() })
        openCamera()
    }

    private fun openCamera() {
        val uri = viewModel.nextCameraUri() ?: return
        try {
            takePicture.launch(Uri.parse(uri))
        } catch (e: ActivityNotFoundException) {
            finishCameraSeries()
            Toast.makeText(requireContext(), R.string.camera_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun askOneMorePhoto() {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(getString(R.string.car_photos_one_more, viewModel.photos.value.size, UserCar.MAX_PHOTOS))
            .setPositiveButton(R.string.yes) { _, _ -> openCamera() }
            .setNegativeButton(R.string.no) { _, _ -> finishCameraSeries() }
            .setOnCancelListener { finishCameraSeries() }
            .show()
    }


    private fun finishCameraSeries() {
        viewModel.finishCameraSeries().forEach {
            requireContext().contentResolver.delete(Uri.parse(it), null, null)
        }
    }

    private fun askDeletePhoto(uri: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setMessage(R.string.car_photos_delete)
            .setPositiveButton(R.string.yes) { _, _ -> viewModel.removePhoto(uri) }
            .setNegativeButton(R.string.no, null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
