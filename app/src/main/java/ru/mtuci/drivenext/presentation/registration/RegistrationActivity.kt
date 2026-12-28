package ru.mtuci.drivenext.presentation.registration

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityRegistrationBinding
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog

/**
 * Контейнер трёх шагов регистрации. Шаги — фрагменты в back stack:
 * «Назад» на шаге 2/3 возвращает на предыдущий шаг, на шаге 1 — закрывает экран.
 */
class RegistrationActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityRegistrationBinding
    private val viewModel: RegistrationViewModel by viewModels { RegistrationViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.fragmentContainer, RegistrationStep1Fragment()) }
        }
        binding.backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.isLoading.collect { binding.loading.root.setVisible(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    private fun handleEvent(event: RegistrationEvent) {
        when (event) {
            RegistrationEvent.OpenStep2 -> openStep(RegistrationStep2Fragment())
            RegistrationEvent.OpenStep3 -> openStep(RegistrationStep3Fragment())
            RegistrationEvent.Completed -> {
                startActivity(
                    Intent(this, RegistrationSuccessActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
                finish()
            }
            is RegistrationEvent.ShowMessage ->
                Snackbar.make(binding.root, event.messageRes, Snackbar.LENGTH_LONG).show()
            is RegistrationEvent.ShowError -> showErrorDialog(event.message)
        }
    }

    private fun openStep(fragment: Fragment) {
        supportFragmentManager.commit {
            setCustomAnimations(
                android.R.anim.slide_in_left, android.R.anim.fade_out,
                android.R.anim.fade_in, android.R.anim.slide_out_right
            )
            replace(R.id.fragmentContainer, fragment)
            addToBackStack(null)
        }
    }
}
