package com.sachintha.wellnessv2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var onboardingAdapter: OnboardingAdapter
    private lateinit var nextButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        // Find all the views from our new layout
        viewPager = findViewById(R.id.view_pager_onboarding)
        val tabLayout = findViewById<TabLayout>(R.id.tab_layout_indicator)
        nextButton = findViewById(R.id.button_next)
        val skipText = findViewById<TextView>(R.id.text_skip)

        // Create and set the adapter for our ViewPager2
        onboardingAdapter = OnboardingAdapter(this)
        viewPager.adapter = onboardingAdapter

        // Link the TabLayout (the dots) to the ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { _, _ -> }.attach()

        // Add a listener to check when the user swipes to a new page
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                // If the user is on the last page, change the "Next" button text to "Finish"
                if (position == onboardingAdapter.itemCount - 1) {
                    nextButton.text = "Finish"
                } else {
                    nextButton.text = "Next"
                }
            }
        })

        // Set up the logic for the Next/Finish button
        nextButton.setOnClickListener {
            if (viewPager.currentItem < onboardingAdapter.itemCount - 1) {
                // If it's not the last page, just move to the next page
                viewPager.currentItem += 1
            } else {
                // If it is the last page, navigate to the main app
                navigateToMain()
            }
        }

        // Set up the logic for the Skip button
        skipText.setOnClickListener {
            navigateToMain()
        }
    }

    private fun navigateToMain() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        // Finish this activity so the user can't go back to it
        finish()
    }
}