package ru.mtuci.drivenext.presentation.base

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.presentation.noconnection.NoConnectionActivity

abstract class NetworkAwareActivity : AppCompatActivity() {

    private val connectivityViewModel: ConnectivityViewModel by viewModels { ConnectivityViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                connectivityViewModel.isConnected.collect { connected ->
                    if (!connected) {
                        startActivity(NoConnectionActivity.newIntent(this@NetworkAwareActivity, resumeStartFlow = false))
                    }
                }
            }
        }
    }
}
