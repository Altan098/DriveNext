package ru.mtuci.drivenext.presentation.addcar

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import ru.mtuci.drivenext.databinding.ActivityAddCarSuccessBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

/** Экран «Ваш автомобиль добавлен». */
class AddCarSuccessActivity : NetworkAwareActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAddCarSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.homeButton.setOnClickListener { goHome() }

        // Стек очищен, поэтому системное «Назад» тоже ведёт на главный экран
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goHome()
        })
    }

    private fun goHome() {
        startActivity(Navigator.mainClearingStack(this))
        finish()
    }
}
