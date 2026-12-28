package ru.mtuci.drivenext.presentation.splash

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivitySplashBinding
import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.presentation.Navigator

class SplashActivity : AppCompatActivity() {

    private val viewModel: SplashViewModel by viewModels { SplashViewModel.Factory }
    private var errorDialogShown = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Системный SplashScreen API: вызывается ДО super.onCreate и setContentView
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        SplashUiState.Loading -> Unit
                        is SplashUiState.Navigate -> navigate(state.destination)
                        is SplashUiState.ShowError -> showError(state.message, state.destination)
                    }
                }
            }
        }
    }

    private fun navigate(destination: StartDestination) {
        startActivity(Navigator.intentFor(this, destination))
        finish()
    }

    private fun showError(message: String, destination: StartDestination) {
        if (errorDialogShown) return
        errorDialogShown = true
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.error_title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ -> navigate(destination) }
            .show()
    }
}
