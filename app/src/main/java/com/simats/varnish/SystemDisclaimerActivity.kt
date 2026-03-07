package com.simats.varnish

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class SystemDisclaimerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_system_disclaimer)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }
}
