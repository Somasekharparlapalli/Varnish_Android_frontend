package com.simats.varnish

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.android.material.bottomnavigation.BottomNavigationView
import android.view.View
import com.simats.varnish.utils.LocaleHelper

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        /*if (this !is ChatBotActivity) {
            setupFloatingChatButton()
        }*/
    }

    private fun setupFloatingChatButton() {
        // Find the root content view
        val rootView = findViewById<android.view.ViewGroup>(android.R.id.content)
        
        // Remove existing one if it somehow got added twice
        val existing = findViewById<View>(R.id.fabChatPersistent)
        if (existing != null) {
            rootView.removeView(existing)
        }

        // Also check if the layout already has a fabChat (legacy one) 
        // We'll hide the legacy ones if they exist to use our persistent one
        findViewById<View>(R.id.fabChat)?.visibility = View.GONE

        // Inflate and add the new persistent FAB
        val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as android.view.LayoutInflater
        val fab = inflater.inflate(R.layout.layout_chat_fab, rootView, false)
        
        // Fix position if inside FrameLayout (android.R.id.content is a FrameLayout)
        val params = fab.layoutParams as android.widget.FrameLayout.LayoutParams
        params.gravity = android.view.Gravity.BOTTOM or android.view.Gravity.END
        
        // Adjust margin if there's a bottom navigation
        if (findViewById<View>(R.id.bottom_navigation) != null) {
            params.bottomMargin = dpToPx(72) // Space it above the bottom nav
        } else {
            params.bottomMargin = dpToPx(16)
        }
        
        fab.layoutParams = params
        rootView.addView(fab)

        fab.setOnClickListener {
            val intent = Intent(this, ChatBotActivity::class.java)
            // Prevent multiple instances
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            startActivity(intent)
        }
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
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
                // Use REORDER_TO_FRONT instead of CLEAR_TOP to preserve backstack history 
                it.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                startActivity(it)
                overridePendingTransition(0, 0)
                true
            } ?: false
        }

        // Handle Back press for non-home bottom navigation items to return to Home
        if (currentId != R.id.nav_home && currentId != -1) {
            onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val intent = Intent(this@BaseActivity, DoctorHomeActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                    startActivity(intent)
                    finish()
                }
            })
        }

        if (currentId != -1) {
            bottomNav.selectedItemId = currentId
        } else {
            // If currentId is -1, we might want to uncheck all items if possible, 
            // but setting it to -1 directly can cause a crash in some versions of Material Components.
            // A safer way to "deselect" is to make all items non-checkable temporarily or just leave it.
            // For now, let's just avoid setting it to -1.
        }
    }
}

