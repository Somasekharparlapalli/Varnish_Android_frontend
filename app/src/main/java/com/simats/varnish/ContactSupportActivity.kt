package com.simats.varnish

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.google.android.material.button.MaterialButton

class ContactSupportActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_support)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<MaterialButton>(R.id.btnSendMessage).setOnClickListener {
            handleSendMessage()
        }
        
        // Quick Contact interactions
        findViewById<android.view.View>(R.id.btnLiveChat).setOnClickListener {
             Toast.makeText(this, "Starting Live Chat...", Toast.LENGTH_SHORT).show()
        }
        
        findViewById<android.view.View>(R.id.btnCallUs).setOnClickListener {
             Toast.makeText(this, "Calling Support...", Toast.LENGTH_SHORT).show()
        }

        setupBottomNavigation(-1)
    }

    private fun handleSendMessage() {
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etSubject = findViewById<EditText>(R.id.etSubject)
        val etMessage = findViewById<EditText>(R.id.etMessage)

        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val subject = etSubject.text.toString().trim()
        val message = etMessage.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Simulate sending message
        Toast.makeText(this, "Message sent successfully! We'll get back to you soon.", Toast.LENGTH_LONG).show()
        
        // Clear fields
        etName.text.clear()
        etEmail.text.clear()
        etSubject.text.clear()
        etMessage.text.clear()
        
        // Go back (optional, or just stay on screen)
        finish()
    }
}
