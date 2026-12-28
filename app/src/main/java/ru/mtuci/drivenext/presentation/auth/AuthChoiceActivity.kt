package ru.mtuci.drivenext.presentation.auth

import android.content.Intent
import android.os.Bundle
import ru.mtuci.drivenext.databinding.ActivityAuthChoiceBinding
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.login.LoginActivity
import ru.mtuci.drivenext.presentation.registration.RegistrationActivity

/** Экран «Вход/регистрация»: только навигация, бизнес-логики здесь нет. */
class AuthChoiceActivity : NetworkAwareActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAuthChoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.loginButton.setOnClickListener { startActivity(Intent(this, LoginActivity::class.java)) }
        binding.registerButton.setOnClickListener { startActivity(Intent(this, RegistrationActivity::class.java)) }
    }
}
