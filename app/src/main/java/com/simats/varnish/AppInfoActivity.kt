

package com.simats.varnish

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.view.View

class AppInfoActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_app_info)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupFeatures()
        setupActions()
        setupBottomNavigation(-1)
    }

    private fun setupFeatures() {
        // Feature 1: AI-Powered Detection
        setupFeature(R.id.feature1, "AI-Powered Detection", "Advanced algorithms for accurate caries identification", 
            R.drawable.ic_feature_detection, R.drawable.bg_blue_light_circle)

        // Feature 2: Peptide Varnish Recommendations
        setupFeature(R.id.feature2, "Peptide Varnish Recommendations", "Personalized treatment plans based on detection results", 
            R.drawable.ic_feature_varnish, R.drawable.bg_green_light_circle)

        // Feature 3: Patient Management
        setupFeature(R.id.feature3, "Patient Management", "Comprehensive patient records and history tracking", 
            R.drawable.ic_feature_patient, R.drawable.bg_purple_light_circle) // Need purple circle, assuming reuse or create logic
            // bg_purple_light_circle exists

        // Feature 4: Secure & Compliant
        setupFeature(R.id.feature4, "Secure & Compliant", "HIPAA-compliant data security and privacy protection", 
            R.drawable.ic_feature_secure, R.drawable.bg_orange_light_circle) // Need orange, bg_orange_light_circle exists
    }

    private fun setupFeature(viewId: Int, title: String, description: String, iconRes: Int, bgRes: Int) {
        val view = findViewById<View>(viewId)
        view.findViewById<TextView>(R.id.tvTitle).text = title
        view.findViewById<TextView>(R.id.tvDescription).text = description
        val iv = view.findViewById<ImageView>(R.id.ivIcon)
        iv.setImageResource(iconRes)
        iv.setBackgroundResource(bgRes)
    }

    private fun setupActions() {
        findViewById<LinearLayout>(R.id.btnEmailSupport).setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:support@aicariesprevention.com")
            }
            try {
                startActivity(intent)
            } catch(e: Exception) {
                // Handle no email app
            }
        }

        findViewById<LinearLayout>(R.id.btnWebsite).setOnClickListener {
             val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.aicariesprevention.com"))
             startActivity(intent)
        }
    }
}
