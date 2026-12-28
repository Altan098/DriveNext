package ru.mtuci.drivenext.presentation.registration

import android.os.Bundle
import ru.mtuci.drivenext.databinding.ActivityRegistrationSuccessBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

/** «Поздравляем»: «Далее» открывает главный экран и очищает стек навигации. */
class RegistrationSuccessActivity : NetworkAwareActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityRegistrationSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.nextButton.setOnClickListener {
            startActivity(Navigator.mainClearingStack(this))
            finish()
        }
    }
}
