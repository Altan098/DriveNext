package ru.mtuci.drivenext.presentation.addcar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentAddCarStep1Binding


class AddCarStep1Fragment : Fragment() {

    private var _binding: FragmentAddCarStep1Binding? = null
    private val binding get() = _binding!!
    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddCarStep1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.addressInput.setText(viewModel.text(CarField.ADDRESS))
        binding.addressInput.doAfterTextChanged { viewModel.onTextChanged(CarField.ADDRESS, it.toString()) }
        binding.nextButton.setOnClickListener { viewModel.onStep1Next() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.step1Enabled.collect { binding.nextButton.isEnabled = it }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AddCarActivity).setToolbarTitle(R.string.add_car_title)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
