package ru.mtuci.drivenext.presentation.profile

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityProfileBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Экран «Профиль»: аватар (можно сменить), имя, почта и выход из аккаунта. */
class ProfileActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels { ProfileViewModel.Factory }

    private val pickImage = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) viewModel.onAvatarPicked(uri.toString())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.backButton.setOnClickListener { finish() }
        binding.avatarContainer.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.logoutButton.setOnClickListener { viewModel.onLogoutClicked() }

        if (savedInstanceState == null) viewModel.loadProfile()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        binding.loading.root.setVisible(state.isLoading)
                        state.profile?.let { profile ->
                            binding.nameText.text = profile.fullName
                            binding.emailText.text = profile.email
                            binding.joinedText.text = profile.createdAt?.let {
                                getString(R.string.profile_joined, formatDate(it))
                            }.orEmpty()
                        }
                        if (state.avatar != null) {
                            binding.avatarImage.setPadding(0, 0, 0, 0)
                            binding.avatarImage.setImageBitmap(state.avatar)
                        }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            is ProfileEvent.ShowError -> showErrorDialog(event.message)
                            ProfileEvent.AvatarSaved ->
                                Toast.makeText(this@ProfileActivity, R.string.profile_avatar_saved, Toast.LENGTH_SHORT).show()
                            ProfileEvent.LoggedOut -> {
                                // Возврат на экран входа с очисткой стека навигации
                                startActivity(Navigator.loginClearingStack(this@ProfileActivity))
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }

    /** 2026-11-12 -> «ноябрь 2026» */
    private fun formatDate(isoDate: String): String = try {
        LocalDate.parse(isoDate).format(DateTimeFormatter.ofPattern("LLLL yyyy", Locale("ru")))
    } catch (e: Exception) {
        isoDate
    }
}
