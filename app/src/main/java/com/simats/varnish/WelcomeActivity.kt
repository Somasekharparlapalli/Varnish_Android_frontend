package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.widget.AppCompatButton

class WelcomeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_welcome)

        val btnSignIn: AppCompatButton = findViewById(R.id.btnSignIn)
        val btnCreateAccount: AppCompatButton = findViewById(R.id.btnCreateAccount)

        btnSignIn.setOnClickListener {
            startActivity(Intent(this, DoctorLoginActivity::class.java))
        }

        btnCreateAccount.setOnClickListener {
            startActivity(Intent(this, DoctorSignupActivity::class.java))
        }
    }
}
