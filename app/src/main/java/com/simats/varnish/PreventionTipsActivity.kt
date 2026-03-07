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
            onBackPressed()
        }

        findViewById<FloatingActionButton>(R.id.fabChat).setOnClickListener {
            Toast.makeText(this, "AI Chat Assistant", Toast.LENGTH_SHORT).show()
        }
    }
}
