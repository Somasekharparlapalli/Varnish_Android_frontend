package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.view.View

class AboutAppActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_app)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupBottomNavigation(-1)

        findViewById<View>(R.id.btnFaqs).setOnClickListener {
            startActivity(Intent(this, FaqActivity::class.java))
        }

        findViewById<View>(R.id.btnPrivacy).setOnClickListener {
             // Assuming Privacy Policy page exists or goes to Settings->Privacy logic. 
             // For now, if no detailed page, maybe just a toast or generic Privacy Activity if exists. 
             // We have PrivacySettingsActivity. Lets use that or just placeholder if specific policy page is different.
             // Usually Privacy Policy is a webview or text page. I will just link to PrivacySettingsActivity for now as placeholder or create Intent.
             // Actually I'll check if PrivacyPolicyActivity exists? No.
             // I'll link to PrivacySettingsActivity as a proxy or just leave as placeholder.
             // Better: Start PrivacySettingsActivity
             startActivity(Intent(this, PrivacySettingsActivity::class.java))
        }

        findViewById<View>(R.id.btnContact).setOnClickListener {
            startActivity(Intent(this, ContactSupportActivity::class.java))
        }
    }
}
