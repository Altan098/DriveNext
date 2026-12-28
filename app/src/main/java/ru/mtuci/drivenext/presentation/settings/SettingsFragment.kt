package ru.mtuci.drivenext.presentation.settings

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.FragmentSettingsBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.common.setVisible
import ru.mtuci.drivenext.presentation.common.showErrorDialog
import ru.mtuci.drivenext.presentation.profile.ProfileEvent
import ru.mtuci.drivenext.presentation.profile.ProfileViewModel

/** Вкладка «Настройки»: профиль пользователя и меню. */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels { ProfileViewModel.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.profileBlock.setOnClickListener { startActivity(Navigator.profile(requireContext())) }
        binding.itemBookings.setOnClickListener { startActivity(Navigator.myBookings(requireContext())) }
        binding.itemAddCar.setOnClickListener { startActivity(Navigator.becomeLandlord(requireContext())) }
        binding.itemTheme.setOnClickListener { showInProgress() }
        binding.itemNotifications.setOnClickListener { showInProgress() }
        binding.itemHelp.setOnClickListener { showInProgress() }
        binding.itemInvite.setOnClickListener { inviteFriend() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        binding.profileProgress.setVisible(state.isLoading)
                        state.profile?.let {
                            binding.nameText.text = it.fullName
                            binding.emailText.text = it.email
                        }
                        if (state.avatar != null) {
                            binding.avatarImage.setPadding(0, 0, 0, 0)
                            binding.avatarImage.setImageBitmap(state.avatar)
                        }
                    }
                }
                launch {
                    viewModel.events.collect { event ->
                        if (event is ProfileEvent.ShowError) requireContext().showErrorDialog(event.message)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Обновляем каждый раз — вдруг на экране «Профиль» поменяли аватар
        viewModel.loadProfile()
    }

    private fun showInProgress() {
        Toast.makeText(requireContext(), R.string.settings_in_progress, Toast.LENGTH_SHORT).show()
    }

    /** «Пригласи друга» — системное окно «Поделиться». */
    private fun inviteFriend() {
        val intent = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, getString(R.string.invite_text))
        startActivity(Intent.createChooser(intent, getString(R.string.settings_invite)))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
