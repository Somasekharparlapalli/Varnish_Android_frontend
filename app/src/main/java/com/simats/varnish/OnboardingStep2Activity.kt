package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class OnboardingStep2Activity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_step2)

        val btnNext: AppCompatButton = findViewById(R.id.btnNext)
        val btnBack: AppCompatButton = findViewById(R.id.btnBack)
        val tvSkip: TextView = findViewById(R.id.tvSkip)

        btnNext.setOnClickListener {
            // Navigate to main activity
            startActivity(Intent(this, OnboardingStep3Activity::class.java))
        }

        btnBack.setOnClickListener {
            finish() // Go back to Step 1
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java))
            finishAffinity()
        }
    }
}
