package com.simats.varnish

import android.animation.LayoutTransition
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat

class FaqActivity : BaseActivity() {

    private lateinit var llFaqContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faq)

        llFaqContainer = findViewById(R.id.llFaqContainer)
        // Enable layout transition for smooth expansion/collapse
        llFaqContainer.layoutTransition = LayoutTransition()

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<View>(R.id.btnContactSupport).setOnClickListener {
            startActivity(android.content.Intent(this, ContactSupportActivity::class.java))
        }

        findViewById<View>(R.id.fabAction).setOnClickListener {
             Toast.makeText(this, "AI Chat Assistant", Toast.LENGTH_SHORT).show()
        }

        setupBottomNavigation(-1)
        loadFaqItems()
    }

    private fun loadFaqItems() {
        val faqData = listOf(
            Pair("What is antimicrobial peptide varnish?", "It is a protective coating applied to teeth that uses antimicrobial peptides to prevent cavities and strengthen tooth enamel."),
            Pair("How does AI detect dental caries?", "Our AI analyzes dental scans to identify early signs of decay that might be invisible to the naked eye, ensuring timely intervention."),
            Pair("Is the varnish application painful?", "No, the application is completely painless and non-invasive. It feels similar to applying a layer of fluoride gel."),
            Pair("How often should I get my teeth scanned?", "We recommend a dental scan every 6 months to monitor your oral health and detect any changes early."),
            Pair("Can children use this treatment?", "Yes, it is safe and highly recommended for children to protect their developing teeth from cavities."),
            Pair("How long does the varnish last?", "The protection typically lasts for about 3 to 6 months, depending on oral hygiene habits and diet.")
        )

        for ((question, answer) in faqData) {
            addFaqItem(question, answer)
        }
    }

    private fun addFaqItem(question: String, answer: String) {
        val view = LayoutInflater.from(this).inflate(R.layout.item_faq, llFaqContainer, false)
        val tvQuestion = view.findViewById<TextView>(R.id.tvQuestion)
        val ivExpand = view.findViewById<ImageView>(R.id.ivExpand)
        val tvAnswer = view.findViewById<TextView>(R.id.tvAnswer)

        tvQuestion.text = question
        tvAnswer.text = answer

        view.setOnClickListener {
            val isVisible = tvAnswer.visibility == View.VISIBLE
            tvAnswer.visibility = if (isVisible) View.GONE else View.VISIBLE
            ivExpand.animate().rotation(if (isVisible) 0f else 180f).setDuration(200).start()
            
            // Toggle highlight color
             if (!isVisible) {
                // Expanded
                // view.setBackgroundResource(R.drawable.bg_faq_item_expanded) // Optional: change bg if needed
             } else {
                // Collapsed
                // view.setBackgroundResource(R.drawable.bg_faq_item)
             }
        }

        llFaqContainer.addView(view)
    }
}
