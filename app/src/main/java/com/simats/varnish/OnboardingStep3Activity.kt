package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton

class OnboardingStep3Activity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_step3)

        val btnNext: AppCompatButton = findViewById(R.id.btnNext)
        val btnBack: AppCompatButton = findViewById(R.id.btnBack)
        val tvSkip: TextView = findViewById(R.id.tvSkip)

        btnNext.setOnClickListener {
            // Navigate to Step 4
            startActivity(Intent(this, OnboardingStep4Activity::class.java))
            // Do not finish() Step 3 so back button works perfectly from Step 4 if needed (User didn't ask for generic back stack behavior but "finishAffinity" usually means clear stack. 
            // However, Step 3 has NO Back button now. If we go to Step 4, we might want to come back?
            // User requested Back button on Step 4. So we should NOT finish Step 3 here.
        }

        btnBack.setOnClickListener {
            finish() // Go back to Step 2
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, WelcomeActivity::class.java))
            finishAffinity()
        }
    }
}
