package ru.mtuci.drivenext.presentation.booking

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import ru.mtuci.drivenext.databinding.ActivityBookingSuccessBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

/** Экран «Удачной поездки»: бронирование создано. */
class BookingSuccessActivity : NetworkAwareActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityBookingSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bookingsButton.setOnClickListener {
            // Под «Моими бронированиями» кладём главный экран, чтобы «Назад» вёл домой, а не закрывал приложение
            Navigator.myBookingsOverMain(this).startActivities()
            finish()
        }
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
