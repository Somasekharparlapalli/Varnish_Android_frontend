package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class OnboardingStep4Activity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_step4)

        val btnGetStarted: AppCompatButton = findViewById(R.id.btnGetStarted)
        val btnBack: AppCompatButton = findViewById(R.id.btnBack)
        val tvSkip: TextView = findViewById(R.id.tvSkip)

        btnGetStarted.setOnClickListener {
            // Navigate to Welcome Activity
            startActivity(Intent(this, WelcomeActivity::class.java))
            finish()
        }

        btnBack.setOnClickListener {
            finish() // Go back to Step 3
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java))
            finishAffinity()
        }
    }
}
