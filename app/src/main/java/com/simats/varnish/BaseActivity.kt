package com.simats.varnish

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.simats.varnish.utils.LocaleHelper

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }


    fun setupBottomNavigation(currentId: Int) {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation) ?: return

        bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == currentId) return@setOnItemSelectedListener true

            val intent = when (item.itemId) {
                R.id.nav_home -> Intent(this, DoctorHomeActivity::class.java)
                R.id.nav_patients -> Intent(this, MyPatientsActivity::class.java)
                R.id.nav_reports -> Intent(this, ScanHistoryActivity::class.java)
                R.id.nav_settings -> Intent(this, SettingsActivity::class.java)
                R.id.nav_profile -> Intent(this, ProfileActivity::class.java)
                else -> null
            }

            intent?.let {
                // Clear the activity stack when switching main tabs for consistency
                it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(it)
                overridePendingTransition(0, 0)
                true
            } ?: false
        }
        bottomNav.selectedItemId = currentId
    }
}

