package com.sachintha.wellnessv2

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnboardingAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    // Total number of onboarding pages
    override fun getItemCount(): Int = 3

    // Creates a new fragment for a given page position
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> OnboardingPageFragment.newInstance(
                "Track Daily Habits",
                "Easily add, edit, and track your wellness goals each day to build a consistent routine.",
                R.drawable.ic_launcher_foreground // TODO: Replace with a real icon
            )
            1 -> OnboardingPageFragment.newInstance(
                "Log Your Mood",
                "Keep a journal of your daily moods with a simple emoji selector to see your trends over time.",
                R.drawable.ic_launcher_foreground // TODO: Replace with a real icon
            )
            2 -> OnboardingPageFragment.newInstance(
                "Stay Hydrated",
                "Set custom reminders to drink water throughout the day and stay on top of your hydration goals.",
                R.drawable.ic_launcher_foreground // TODO: Replace with a real icon
            )
            else -> throw IllegalStateException("Invalid position")
        }
    }
}