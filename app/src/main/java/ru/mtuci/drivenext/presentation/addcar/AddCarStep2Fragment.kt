package ru.mtuci.drivenext.presentation.addcar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentAddCarStep2Binding
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.presentation.common.showError

class AddCarStep2Fragment : Fragment() {

    private var _binding: FragmentAddCarStep2Binding? = null
    private val binding get() = _binding!!
    private val viewModel: AddCarViewModel by activityViewModels { AddCarViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddCarStep2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bindInput(binding.yearInput, CarField.YEAR)
        bindInput(binding.brandInput, CarField.BRAND)
        bindInput(binding.modelInput, CarField.MODEL)
        bindInput(binding.mileageInput, CarField.MILEAGE)
        bindInput(binding.descriptionInput, CarField.DESCRIPTION)
        setupTransmissionSpinner()
        binding.sendButton.setOnClickListener { viewModel.onStep2Send() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.step2Enabled.collect { binding.sendButton.isEnabled = it } }
                launch { viewModel.errors.collect { binding.yearLayout.showError(it[FormField.CAR_YEAR]) } }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (requireActivity() as AddCarActivity).setToolbarTitle(R.string.add_car_title)
    }

    private fun bindInput(input: EditText, field: CarField) {
        input.setText(viewModel.text(field))
        input.doAfterTextChanged { viewModel.onTextChanged(field, it.toString()) }
    }

    private fun setupTransmissionSpinner() {
        // Первая строка — подсказка «Трансмиссия», остальные — варианты выбора
        val items = listOf(getString(R.string.add_car_transmission)) + resources.getStringArray(R.array.transmissions)
        val spinner = binding.transmissionSpinner
        spinner.adapter = HintSpinnerAdapter(requireContext(), items)
        spinner.setSelection(items.indexOf(viewModel.transmission).coerceAtLeast(0))

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                viewModel.onTransmissionSelected(if (position == 0) null else items[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                viewModel.onTransmissionSelected(null)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
