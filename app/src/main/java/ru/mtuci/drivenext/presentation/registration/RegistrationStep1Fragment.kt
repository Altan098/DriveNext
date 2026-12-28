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
import ru.mtuci.drivenext.databinding.FragmentRegistrationStep1Binding
import ru.mtuci.drivenext.domain.validation.FormField
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showError

/** Шаг 1: почта, пароль, повтор пароля, согласие с условиями. */
class RegistrationStep1Fragment : Fragment() {

    private var _binding: FragmentRegistrationStep1Binding? = null
    private val binding get() = _binding!!
    private val viewModel: RegistrationViewModel by activityViewModels { RegistrationViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegistrationStep1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Сначала подставляем сохранённые значения, затем вешаем слушатели
        binding.emailInput.setText(viewModel.email)
        binding.passwordInput.setText(viewModel.password)
        binding.confirmPasswordInput.setText(viewModel.confirmPassword)
        binding.termsCheckbox.isChecked = viewModel.termsAccepted

        binding.emailInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.EMAIL, it.toString()) }
        binding.passwordInput.doAfterTextChanged { viewModel.onFieldChanged(FormField.PASSWORD, it.toString()) }
        binding.confirmPasswordInput.doAfterTextChanged {
            viewModel.onFieldChanged(FormField.CONFIRM_PASSWORD, it.toString())
        }
        binding.termsCheckbox.setOnCheckedChangeListener { _, checked -> viewModel.onTermsChanged(checked) }
        binding.nextButton.setOnClickListener { viewModel.onStep1Next() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errors.collect { errors ->
                    binding.emailLayout.showError(errors[FormField.EMAIL])
                    binding.passwordLayout.showError(errors[FormField.PASSWORD])
                    binding.confirmPasswordLayout.showError(errors[FormField.CONFIRM_PASSWORD])
                    binding.termsError.setVisible(FormField.TERMS in errors)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
