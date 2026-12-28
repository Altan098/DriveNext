package ru.mtuci.drivenext.presentation.onboarding

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/** Связывает ViewPager2 со списком страниц онбординга. */
class OnboardingPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = OnboardingPages.all.size

    override fun createFragment(position: Int): Fragment = OnboardingPageFragment.newInstance(position)
}
