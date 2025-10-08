package com.sachintha.wellnessv2

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val signupButton = findViewById<Button>(R.id.button_signup)
        val signInText = findViewById<TextView>(R.id.text_sign_in)

        signupButton.setOnClickListener {
            // In a real app, you would save the user's details here.
            // For now, we'll just show a message and close the screen.
            Toast.makeText(this, "Sign up successful!", Toast.LENGTH_SHORT).show()
            finish() // Closes this screen and returns to the login page
        }

        signInText.setOnClickListener {
            finish() // Closes this screen and returns to the login page
        }
    }
}