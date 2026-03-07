package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class OnboardingActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        val btnNext: AppCompatButton = findViewById(R.id.btnNext)
        val tvSkip: TextView = findViewById(R.id.tvSkip)

        btnNext.setOnClickListener {
            // Navigate to main activity or next onboarding step
            // For now, we will just go to MainActivity
            startActivity(Intent(this, OnboardingStep2Activity::class.java))
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java))
            finishAffinity()
        }
    }
}
