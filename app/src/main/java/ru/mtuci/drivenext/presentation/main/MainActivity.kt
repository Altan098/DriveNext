package ru.mtuci.drivenext.presentation.main

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityMainBinding
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity
import ru.mtuci.drivenext.presentation.favorites.FavoritesFragment
import ru.mtuci.drivenext.presentation.home.HomeFragment
import ru.mtuci.drivenext.presentation.settings.SettingsFragment

/**
 * Главный экран с нижним меню из трёх вкладок (Главная, Избранное, Настройки).
 * Меню сделано обычным LinearLayout: при нажатии меняем цвет вкладок и подменяем фрагмент.
 */
class MainActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedTab = TAB_HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tabHome.setOnClickListener { selectTab(TAB_HOME) }
        binding.tabBookmarks.setOnClickListener { selectTab(TAB_BOOKMARKS) }
        binding.tabSettings.setOnClickListener { selectTab(TAB_SETTINGS) }

        if (savedInstanceState == null) {
            selectTab(TAB_HOME)
        } else {
            // После поворота фрагмент уже восстановлен системой, нужно только покрасить вкладки
            selectedTab = savedInstanceState.getInt(KEY_TAB, TAB_HOME)
            updateTabs()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB, selectedTab)
    }

    private fun selectTab(tab: Int) {
        if (tab == selectedTab && supportFragmentManager.findFragmentById(R.id.fragmentContainer) != null) return
        selectedTab = tab
        val fragment: Fragment = when (tab) {
            TAB_HOME -> HomeFragment()
            TAB_BOOKMARKS -> FavoritesFragment() // лаба 4
            else -> SettingsFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
        updateTabs()
    }

    /** Выбранной вкладке — активный цвет, остальным — неактивный. */
    private fun updateTabs() {
        paintTab(binding.tabHomeIcon, binding.tabHomeText, selectedTab == TAB_HOME)
        paintTab(binding.tabBookmarksIcon, binding.tabBookmarksText, selectedTab == TAB_BOOKMARKS)
        paintTab(binding.tabSettingsIcon, binding.tabSettingsText, selectedTab == TAB_SETTINGS)
    }

    private fun paintTab(icon: ImageView, text: TextView, active: Boolean) {
        val color = ContextCompat.getColor(this, if (active) R.color.nav_active else R.color.nav_inactive)
        icon.setColorFilter(color)
        text.setTextColor(color)
    }

    private companion object {
        const val TAB_HOME = 0
        const val TAB_BOOKMARKS = 1
        const val TAB_SETTINGS = 2
        const val KEY_TAB = "selected_tab"
    }
}
