package com.sachintha.wellnessv2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Find all the buttons and text views
        val loginButton = findViewById<Button>(R.id.button_login)
        val signUpText = findViewById<TextView>(R.id.text_sign_up)
        val googleButton = findViewById<MaterialButton>(R.id.button_google_login)
        val facebookButton = findViewById<MaterialButton>(R.id.button_facebook_login)

        // This is the action that will navigate to the main screen
        val navigateToMainApp = {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Set the click listener for all three login buttons
        loginButton.setOnClickListener { navigateToMainApp() }
        googleButton.setOnClickListener { navigateToMainApp() }
        facebookButton.setOnClickListener { navigateToMainApp() }

        // Set the click listener for the sign up text
        signUpText.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }
    }
}