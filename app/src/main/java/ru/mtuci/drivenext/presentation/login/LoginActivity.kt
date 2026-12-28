package ru.mtuci.drivenext.presentation.login

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityLoginBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showError
import ru.mtuci.drivenext.presentation.common.showErrorDialog
import ru.mtuci.drivenext.presentation.common.showInfoDialog
import ru.mtuci.drivenext.presentation.registration.RegistrationActivity

class LoginActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels { LoginViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            binding.emailInput.setText(viewModel.initialEmail)
            handleOAuthIntent(intent)
        }
        binding.emailInput.doAfterTextChanged { viewModel.onEmailChanged(it?.toString().orEmpty()) }
        binding.passwordInput.doAfterTextChanged { viewModel.onPasswordChanged(it?.toString().orEmpty()) }

        binding.loginButton.setOnClickListener { viewModel.onLoginClicked() }
        binding.forgotPasswordButton.setOnClickListener { viewModel.onForgotPasswordClicked() }
        binding.googleButton.setOnClickListener { viewModel.onGoogleClicked() }
        binding.registerButton.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    /** launchMode="singleTask": возврат из браузера после входа через Google приходит сюда. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOAuthIntent(intent)
    }

    private fun handleOAuthIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "drivenext") viewModel.onOAuthCallback(data.toString())
    }

    private fun render(state: LoginUiState) {
        binding.loginButton.isEnabled = state.isLoginEnabled && !state.isLoading
        binding.emailLayout.showError(state.emailError)
        binding.passwordLayout.showError(state.passwordError)
        binding.loading.root.setVisible(state.isLoading)
    }

    private fun handleEvent(event: LoginEvent) {
        when (event) {
            LoginEvent.OpenMain -> {
                startActivity(Navigator.mainClearingStack(this))
                finish()
            }
            is LoginEvent.OpenBrowser -> try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(event.url)))
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(this, event.url, Toast.LENGTH_LONG).show()
            }
            is LoginEvent.ShowError -> showErrorDialog(event.message)
            is LoginEvent.PasswordResetSent -> showInfoDialog(getString(R.string.login_reset_sent, event.email))
        }
    }
}
