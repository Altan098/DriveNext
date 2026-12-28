package ru.mtuci.drivenext.presentation.auth

import android.os.Bundle
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityPlaceholderBinding
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

/** Заглушка экрана входа/регистрации — будет реализован в следующих лабораторных. */
class LoginActivity : NetworkAwareActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPlaceholderBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.placeholderText.setText(R.string.placeholder_login)
    }
}
