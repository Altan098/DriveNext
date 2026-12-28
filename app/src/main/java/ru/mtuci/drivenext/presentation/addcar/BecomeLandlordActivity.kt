package ru.mtuci.drivenext.presentation.addcar

import android.os.Bundle
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityBecomeLandlordBinding
import ru.mtuci.drivenext.presentation.Navigator
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

/** Экран «Стать арендодателем»: информационные блоки и кнопка «Начать». */
class BecomeLandlordActivity : NetworkAwareActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityBecomeLandlordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.titleText.setText(R.string.landlord_title)
        // Под этим экраном только главный с открытой вкладкой «Настройки», finish() возвращает на неё
        binding.toolbar.backButton.setOnClickListener { finish() }
        binding.startButton.setOnClickListener { startActivity(Navigator.addCar(this)) }
    }
}
