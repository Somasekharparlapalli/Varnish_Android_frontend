package com.simats.varnish

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class FeedbackActivity : BaseActivity() {

    private var selectedSatisfaction: String? = null
    private var selectedRating: Int = 0
    private var selectedCategory: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_feedback)

        setupSatisfaction()
        setupRating()
        setupCategories()
        setupMessageInput()

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressed()
        }
        
        findViewById<MaterialButton>(R.id.btnSubmit).setOnClickListener {
            submitFeedback()
        }
    }

    private fun setupSatisfaction() {
        val btnUnhappy = findViewById<LinearLayout>(R.id.btnUnhappy)
        val btnNeutral = findViewById<LinearLayout>(R.id.btnNeutral)
        val btnHappy = findViewById<LinearLayout>(R.id.btnHappy)

        val buttons = listOf(btnUnhappy, btnNeutral, btnHappy)
        
        fun selectSatisfaction(view: View, value: String) {
            selectedSatisfaction = value
            buttons.forEach { it.isSelected = false }
            view.isSelected = true
            
            // Tint icons? Logic not strictly needed if background selector handles visual state well enough
            // But selector changes bg color and border. Icons remain grey.
        }

        btnUnhappy.setOnClickListener { selectSatisfaction(it, "Unhappy") }
        btnNeutral.setOnClickListener { selectSatisfaction(it, "Neutral") }
        btnHappy.setOnClickListener { selectSatisfaction(it, "Happy") }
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

    private fun setupCategories() {
        val btnFeatures = findViewById<LinearLayout>(R.id.btnCatFeatures)
        val btnUsability = findViewById<LinearLayout>(R.id.btnCatUsability)
        val btnPerformance = findViewById<LinearLayout>(R.id.btnCatPerformance)
        val btnBug = findViewById<LinearLayout>(R.id.btnCatBug)
        
        val buttons = mapOf(
            btnFeatures to "Features",
            btnUsability to "Usability",
            btnPerformance to "Performance",
            btnBug to "Bug Report"
        )
        
        // Single selection for categories as per general UX for "What's your feedback about?"
        // Could be multi, but sticking to single to match 'isSelected' state complexity logic simply.
        fun selectCategory(view: LinearLayout, value: String) {
            selectedCategory = value
            buttons.keys.forEach { it.isSelected = false }
            view.isSelected = true
        }
        
        btnFeatures.setOnClickListener { selectCategory(it as LinearLayout, "Features") }
        btnUsability.setOnClickListener { selectCategory(it as LinearLayout, "Usability") }
        btnPerformance.setOnClickListener { selectCategory(it as LinearLayout, "Performance") }
        btnBug.setOnClickListener { selectCategory(it as LinearLayout, "Bug Report") }
    }

    private fun setupMessageInput() {
        val etFeedback = findViewById<EditText>(R.id.etFeedback)
        val tvCharCount = findViewById<TextView>(R.id.tvCharCount)

        etFeedback.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val length = s?.length ?: 0
                tvCharCount.text = "$length / 500\ncharacters"
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun submitFeedback() {
        if (selectedCategory == null) {
            Toast.makeText(this, "Please select a feedback category", Toast.LENGTH_SHORT).show()
            return
        }
        
        val message = findViewById<EditText>(R.id.etFeedback).text.toString().trim()
        if (message.isEmpty()) {
            Toast.makeText(this, "Please explain your feedback", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Simulate submission
        Toast.makeText(this, "Feedback submitted successfully!", Toast.LENGTH_LONG).show()
        finish()
    }
}
