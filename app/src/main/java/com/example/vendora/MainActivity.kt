package com.example.vendora

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment

class MainActivity : AppCompatActivity() {

    // Store user role here so fragments can access
    var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Receive role from login
        userRole = intent.getStringExtra("role")

        // NavController setup (same as before)
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navController = navHostFragment.navController

        // Optionally, you can pass role to start destination fragment via NavController arguments
        val bundle = Bundle().apply {
            putString("role", userRole)
        }
        navController.setGraph(navController.graph, bundle)
    }
}

