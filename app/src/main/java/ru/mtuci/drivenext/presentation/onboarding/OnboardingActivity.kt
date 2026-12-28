package ru.mtuci.drivenext.presentation.onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.launch
import ru.mtuci.drivenext.R
import ru.mtuci.drivenext.databinding.ActivityOnboardingBinding
import ru.mtuci.drivenext.presentation.auth.AuthChoiceActivity
import ru.mtuci.drivenext.presentation.base.NetworkAwareActivity

class OnboardingActivity : NetworkAwareActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private val viewModel: OnboardingViewModel by viewModels { OnboardingViewModel.Factory }

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) = viewModel.onPageSelected(position)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPager.adapter = OnboardingPagerAdapter(this)
        binding.viewPager.registerOnPageChangeCallback(pageChangeCallback)

        binding.skipButton.setOnClickListener { viewModel.onSkipClicked() }
        binding.nextButton.setOnClickListener { viewModel.onNextClicked() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect { render(it) } }
                launch { viewModel.events.collect { handleEvent(it) } }
            }
        }
    }

    override fun onDestroy() {
        binding.viewPager.unregisterOnPageChangeCallback(pageChangeCallback)
        super.onDestroy()
    }

    private fun render(state: OnboardingUiState) {
        binding.nextButton.setText(if (state.isLastPage) R.string.onboarding_go else R.string.onboarding_next)
        renderIndicator(state.pageCount, state.currentPage)
    }

    private fun handleEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.ScrollToPage -> binding.viewPager.setCurrentItem(event.page, true)
            OnboardingEvent.NavigateToLogin -> {
                startActivity(Intent(this, AuthChoiceActivity::class.java))
                finish()
            }
        }
    }

    /** Индикатор страниц: активная — длинная тёмная «таблетка», остальные — короткие серые. */
    private fun renderIndicator(count: Int, selected: Int) {
        val container = binding.pageIndicator
        if (container.childCount != count) {
            container.removeAllViews()
            repeat(count) { container.addView(View(this)) }
        }
        val height = resources.getDimensionPixelSize(R.dimen.indicator_height)
        val margin = resources.getDimensionPixelSize(R.dimen.indicator_spacing)
        for (i in 0 until count) {
            val active = i == selected
            val width = resources.getDimensionPixelSize(
                if (active) R.dimen.indicator_active_width else R.dimen.indicator_inactive_width
            )
            container.getChildAt(i).apply {
                layoutParams = LinearLayout.LayoutParams(width, height).apply { marginEnd = margin }
                background = ContextCompat.getDrawable(
                    this@OnboardingActivity,
                    if (active) R.drawable.indicator_active else R.drawable.indicator_inactive
                )
            }
        }
    }
}
