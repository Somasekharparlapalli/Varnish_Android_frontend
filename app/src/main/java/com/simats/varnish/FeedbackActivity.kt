package com.simats.varnish

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.google.android.material.button.MaterialButton

class FeedbackActivity : BaseActivity() {

    private var selectedRating: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)

        setupRating()
        
        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }
        
        findViewById<MaterialButton>(R.id.btnSubmit).setOnClickListener {
            submitFeedback()
        }

        setupBottomNavigation(-1)
    }

    private fun setupRating() {
        val star1 = findViewById<ImageView>(R.id.star1)
        val star2 = findViewById<ImageView>(R.id.star2)
        val star3 = findViewById<ImageView>(R.id.star3)
        val star4 = findViewById<ImageView>(R.id.star4)
        val star5 = findViewById<ImageView>(R.id.star5)
        
        val stars = listOf(star1, star2, star3, star4, star5)

        fun updateRating(rating: Int) {
            selectedRating = rating
            stars.forEachIndexed { index, imageView ->
                if (index < rating) {
                    imageView.setImageResource(R.drawable.ic_star_filled)
                } else {
                    imageView.setImageResource(R.drawable.ic_star_outline)
                }
            }
        }

        star1.setOnClickListener { updateRating(1) }
        star2.setOnClickListener { updateRating(2) }
        star3.setOnClickListener { updateRating(3) }
        star4.setOnClickListener { updateRating(4) }
        star5.setOnClickListener { updateRating(5) }
    }

    private fun submitFeedback() {
        if (selectedRating == 0) {
            Toast.makeText(this, "Please provide a rating", Toast.LENGTH_SHORT).show()
            return
        }

        val etComments = findViewById<EditText>(R.id.etFeedbackComments)
        val message = etComments.text.toString().trim()
        
        val cbAccuracy = findViewById<CheckBox>(R.id.cbDetectionAccuracy).isChecked
        val cbEaseOfUse = findViewById<CheckBox>(R.id.cbEaseOfUse).isChecked
        val cbSpeed = findViewById<CheckBox>(R.id.cbAppSpeed).isChecked
        val cbChat = findViewById<CheckBox>(R.id.cbAiChat).isChecked
        val cbContact = findViewById<CheckBox>(R.id.cbContactConsent).isChecked

        // Check if at least one thing is provided (comment or checkbox)
        if (message.isEmpty() && !cbAccuracy && !cbEaseOfUse && !cbSpeed && !cbChat) {
            Toast.makeText(this, "Please provide some feedback or comments", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Simulate submission
        Toast.makeText(this, "Feedback submitted successfully!", Toast.LENGTH_LONG).show()
        finish()
    }
}
