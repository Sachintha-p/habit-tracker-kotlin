package com.sachintha.wellnessv2// <-- IMPORTANT: Change this

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Find the BottomNavigationView from your layout
        val bottomNavView = findViewById<BottomNavigationView>(R.id.bottom_nav_view)

        // Find the NavHostFragment which manages screen changes
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController

        // This single line connects the navigation bar to the navigation graph.
        // It automatically handles switching screens when a button is tapped.
        NavigationUI.setupWithNavController(bottomNavView, navController)
    }
}