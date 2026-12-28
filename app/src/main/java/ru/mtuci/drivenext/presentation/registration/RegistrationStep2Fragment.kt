package ru.mtuci.drivenext.presentation.registration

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
import ru.mtuci.drivenext.databinding.FragmentRegistrationStep2Binding
import ru.mtuci.drivenext.domain.model.Gender
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.presentation.common.DateMaskWatcher
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showDatePicker
import ru.mtuci.drivenext.presentation.common.showError

/** Шаг 2: фамилия, имя, отчество, дата рождения, пол. */
class RegistrationStep2Fragment : Fragment() {

    private var _binding: FragmentRegistrationStep2Binding? = null
    private val binding get() = _binding!!
    private val viewModel: RegistrationViewModel by activityViewModels { RegistrationViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegistrationStep2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        with(binding) {
            lastNameInput.setText(viewModel.lastName)
            firstNameInput.setText(viewModel.firstName)
            middleNameInput.setText(viewModel.middleName)
            birthDateInput.setText(viewModel.birthDate)
            when (viewModel.gender) {
                Gender.MALE -> genderMale.isChecked = true
                Gender.FEMALE -> genderFemale.isChecked = true
                null -> Unit
            }

            lastNameInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.LAST_NAME, it.toString()) }
            firstNameInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.FIRST_NAME, it.toString()) }
            middleNameInput.doAfterTextChanged { viewModel.onMiddleNameChanged(it.toString()) }
            birthDateInput.addTextChangedListener(DateMaskWatcher(birthDateInput))
            birthDateInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.BIRTH_DATE, it.toString()) }
            birthDateLayout.setStartIconOnClickListener { openDatePicker() }

            genderGroup.setOnCheckedChangeListener { _, checkedId ->
                when (checkedId) {
                    R.id.genderMale -> viewModel.onGenderSelected(Gender.MALE)
                    R.id.genderFemale -> viewModel.onGenderSelected(Gender.FEMALE)
                }
            }
            nextButton.setOnClickListener { viewModel.onStep2Next() }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.step2NextEnabled.collect { binding.nextButton.isEnabled = it } }
                launch {
                    viewModel.errors.collect { errors ->
                        binding.lastNameLayout.showError(errors[FormField.LAST_NAME])
                        binding.firstNameLayout.showError(errors[FormField.FIRST_NAME])
                        binding.birthDateLayout.showError(errors[FormField.BIRTH_DATE])
                        binding.genderError.setVisible(FormField.GENDER in errors)
                    }
                }
            }
        }
    }

    private fun openDatePicker() {
        childFragmentManager.showDatePicker(
            title = getString(R.string.date_picker_birth),
            initial = viewModel.parsedDate(viewModel.birthDate),
            tag = "birth_date_picker"
        ) { date -> _binding?.birthDateInput?.setText(viewModel.formatDate(date)) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
