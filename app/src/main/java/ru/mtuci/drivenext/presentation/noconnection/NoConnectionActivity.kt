package ru.mtuci.drivenext.presentation.noconnection

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityNoConnectionBinding
import ru.mtuci.drivenext.domain.model.StartDestination
import ru.mtuci.drivenext.presentation.Navigator

class NoConnectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoConnectionBinding
    private val viewModel: NoConnectionViewModel by viewModels { NoConnectionViewModel.Factory }

    private val resumeStartFlow: Boolean
        get() = intent.getBooleanExtra(EXTRA_RESUME_START_FLOW, false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoConnectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.retryButton.setOnClickListener { viewModel.onRetryClicked(resumeStartFlow) }

        // Без интернета назад уходить некуда — сворачиваем приложение
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                moveTaskToBack(true)
            }
        })

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.isLoading.collect { renderLoading(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    private fun renderLoading(isLoading: Boolean) {
        binding.retryButton.isEnabled = !isLoading
        binding.retryButton.text = if (isLoading) "" else getString(R.string.no_connection_retry)
        binding.retryProgress.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun handleEvent(event: NoConnectionEvent) {
        when (event) {
            NoConnectionEvent.StillOffline ->
                Toast.makeText(this, R.string.no_connection_title_single_line, Toast.LENGTH_SHORT).show()
            NoConnectionEvent.ReturnBack -> finish()
            is NoConnectionEvent.Navigate -> {
                if (event.errorMessage != null) showError(event.errorMessage, event.destination)
                else navigate(event.destination)
            }
        }
    }

    private fun navigate(destination: StartDestination) {
        startActivity(Navigator.intentFor(this, destination))
        finish()
    }

    private fun showError(message: String, destination: StartDestination) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.error_title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton(android.R.string.ok) { _, _ -> navigate(destination) }
            .show()
    }

    companion object {
        private const val EXTRA_RESUME_START_FLOW = "resume_start_flow"

        /**
         * @param resumeStartFlow true — экран открыт при запуске приложения (после Splash),
         * после появления сети нужно определить стартовый экран; false — экран открыт поверх
         * другого экрана, после появления сети нужно просто вернуться назад.
         */
        fun newIntent(context: Context, resumeStartFlow: Boolean): Intent =
            Intent(context, NoConnectionActivity::class.java)
                .putExtra(EXTRA_RESUME_START_FLOW, resumeStartFlow)
    }
}
