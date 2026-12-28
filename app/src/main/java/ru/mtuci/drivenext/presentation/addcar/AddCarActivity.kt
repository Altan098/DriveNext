package ru.mtuci.drivenext.presentation.addcar

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityAddCarBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog

class AddCarActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityAddCarBinding
    private val viewModel: AddCarViewModel by viewModels { AddCarViewModel.Factory }


    private val blockBack = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.commit { replace(R.id.fragmentContainer, AddCarStep1Fragment()) }
        }
        binding.toolbar.backButton.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        onBackPressedDispatcher.addCallback(this, blockBack)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.isLoading.collect { loading ->
                        binding.loading.root.setVisible(loading)
                        blockBack.isEnabled = loading
                    }
                }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }


    fun setToolbarTitle(@StringRes titleRes: Int) {
        binding.toolbar.titleText.setText(titleRes)
    }

    private fun handleEvent(event: AddCarEvent) {
        when (event) {
            AddCarEvent.OpenStep2 -> openStep(AddCarStep2Fragment())
            AddCarEvent.OpenPhotos -> openStep(AddCarPhotosFragment())
            AddCarEvent.Completed -> {
                startActivity(Navigator.addCarSuccessClearingStack(this))
                finish()
            }
            is AddCarEvent.ShowError -> showErrorDialog(event.message)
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
