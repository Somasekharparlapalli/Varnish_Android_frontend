package com.simats.varnish

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.simats.varnish.data.VarnishPreferences

class VarnishApplication : Application() {

    companion object {
        lateinit var prefs: VarnishPreferences

        fun getDoctorId(): String? {
            val id = prefs.getDoctorId()
            return id?.split(".")?.get(0) // Handle cases like "1.0"
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = VarnishPreferences(applicationContext)

        // Apply Global Theme
        val themePrefs = getSharedPreferences("varnish_prefs", MODE_PRIVATE)
        val isDarkMode = themePrefs.getBoolean("dark_mode", false)
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}

