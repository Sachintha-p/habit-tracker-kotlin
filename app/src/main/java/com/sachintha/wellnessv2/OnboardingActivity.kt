package com.sachintha.wellnessv2// <-- IMPORTANT: Change this to match your new project's package name

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class OnboardingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // This line connects the Kotlin file to your XML layout file
        setContentView(R.layout.activity_onboarding)

        // Find the button in your layout by its ID
        val getStartedButton: Button = findViewById(R.id.get_started_button)

        // Set an action to perform when the button is clicked
        getStartedButton.setOnClickListener {
            // Create an "Intent" which is a request to open a new screen (MainActivity)
            val intent = Intent(this, MainActivity::class.java)

            // Execute the intent to open MainActivity
            startActivity(intent)

            // Finish this OnboardingActivity so the user can't press "back" to return to it
            finish()
        }
    }
}