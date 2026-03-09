package com.simats.varnish

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class PreventionTipsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prevention_tips)
        setupBottomNavigation(-1)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<android.widget.Button>(R.id.btnLearnMoreVarnish).setOnClickListener {
            val intent = android.content.Intent(this, VarnishInfoActivity::class.java)
            startActivity(intent)
        }
    }
}
