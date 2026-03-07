package com.simats.varnish

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.appcompat.widget.AppCompatButton

class RecommendationDetailActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recommendation_detail)

        // Get Data from Intent
        val riskType = intent.getStringExtra("RISK_TYPE") ?: "SEVERE"

        setupBottomNavigation(-1)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<AppCompatButton>(R.id.btnViewAllPeptideTypes).setOnClickListener {
            val intent = Intent(this, PeptideTypesActivity::class.java)
            startActivity(intent)
        }

        findViewById<AppCompatButton>(R.id.btnSaveRecommendation).setOnClickListener {
            // Add to Case Studies Mock Data
            MockDataManager.addCaseStudy(
                MockDataManager.CaseStudy(
                    "New Patient Case Study",
                    "Recent Analysis • ${java.text.SimpleDateFormat("MMM dd, yyyy").format(java.util.Date())}",
                    "Recommended Peptide",
                    "Saved",
                    false
                )
            )
            
            Toast.makeText(this, "Recommendation Saved & Added to Cases", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, SavedRecommendationsActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
        
        // Tap to learn more →
        findViewById<CardView>(R.id.btnLearnMore)?.setOnClickListener {
            startActivity(Intent(this, PeptideTypesActivity::class.java))
        }

        // Tap to schedule →
        findViewById<CardView>(R.id.btnScheduleFollowUp)?.setOnClickListener {
             startActivity(Intent(this, ScheduleAppointmentActivity::class.java))
        }

        // Tap for tips →
        findViewById<CardView>(R.id.btnPreventionTips)?.setOnClickListener {
            startActivity(Intent(this, PreventionTipsActivity::class.java))
        }
    }

    private fun setupUI(riskType: String) {
        val cardRisk = findViewById<CardView>(R.id.card_risk_level)
        val tvRiskTitle = findViewById<TextView>(R.id.tv_risk_level_title)
        val tvRiskSubtitle = findViewById<TextView>(R.id.tv_risk_level_subtitle)
        
        // Peptide 1
        val tvPeptide1Name = findViewById<TextView>(R.id.tv_peptide_1_name)
        val tvPeptide1Tag = findViewById<TextView>(R.id.tv_peptide_1_tag)
        val tvPeptide1Desc = findViewById<TextView>(R.id.tv_peptide_1_desc)
        val tvPeptide1Conc = findViewById<TextView>(R.id.tv_peptide_1_conc)
        val tvPeptide1App = findViewById<TextView>(R.id.tv_peptide_1_app)
        val tvPeptide1Result = findViewById<TextView>(R.id.tv_peptide_1_result)
        
        // Peptide 2
        val tvPeptide2Name = findViewById<TextView>(R.id.tv_peptide_2_name)
        val tvPeptide2Tag = findViewById<TextView>(R.id.tv_peptide_2_tag)
        val tvPeptide2Desc = findViewById<TextView>(R.id.tv_peptide_2_desc)
        val tvPeptide2Conc = findViewById<TextView>(R.id.tv_peptide_2_conc)
        val tvPeptide2App = findViewById<TextView>(R.id.tv_peptide_2_app)
        val tvPeptide2Result = findViewById<TextView>(R.id.tv_peptide_2_result)
        
        // Analysis
        val tvRiskVal = findViewById<TextView>(R.id.tv_risk_val)
        val pbRisk = findViewById<ProgressBar>(R.id.pb_risk)
        val tvProtectionVal = findViewById<TextView>(R.id.tv_protection_val)
        val pbProtection = findViewById<ProgressBar>(R.id.pb_protection)
        val tvFutureVal = findViewById<TextView>(R.id.tv_future_val)
        val pbFuture = findViewById<ProgressBar>(R.id.pb_future)
        
        // Treatment Plan Items
        val tvPlan1Title = findViewById<TextView>(R.id.tv_plan_1_title)
        val tvPlan1Desc = findViewById<TextView>(R.id.tv_plan_1_desc)
        val tvPlan1Priority = findViewById<TextView>(R.id.tv_plan_1_priority)
        val tvPlan2Desc = findViewById<TextView>(R.id.tv_plan_2_desc)
        
        // Effectiveness
        val tvPercentage = findViewById<TextView>(R.id.tvPercentage)
        val tvDuration = findViewById<TextView>(R.id.tvDuration)

        if (riskType == "MODERATE") {
            // Theme: Orange
            val orangeColor = Color.parseColor("#FF6F00") // Darker orange
            val orangeBg = Color.parseColor("#FFF8E1") // Light orange
            val orangeCard = Color.parseColor("#FF9800")
            
            // Risk Card
            cardRisk.setCardBackgroundColor(orangeCard)
            tvRiskTitle.text = "Moderate"
            tvRiskSubtitle.text = "Early intervention recommended"
            
            // Peptide 1: KSL-W Peptide
            tvPeptide1Name.text = "KSL-W Peptide"
            tvPeptide1Tag.text = "Moderate"
            tvPeptide1Tag.setBackgroundResource(R.drawable.bg_tag_orange_rounded)
            tvPeptide1Tag.setTextColor(Color.parseColor("#EF6C00")) // Darker orange text
            tvPeptide1Desc.text = "Synthetic antimicrobial peptide designed for moderate caries treatment. Targets Streptococcus mutans specifically."
            tvPeptide1Conc.text = "2.5-3.0 mg/mL"
            tvPeptide1App.text = "Weekly"
            tvPeptide1Result.text = "Reduces bacterial load by 75-85% and promotes remineralization within 4-6 weeks"
            
            // Peptide 2: LL-37 Peptide
            tvPeptide2Name.text = "LL-37 Peptide"
            tvPeptide2Tag.text = "Moderate"
            tvPeptide2Tag.setBackgroundResource(R.drawable.bg_tag_orange_rounded)
            tvPeptide2Tag.setTextColor(Color.parseColor("#EF6C00"))
            tvPeptide2Desc.text = "Human cathelicidin with strong antimicrobial properties for moderate cases. Natural defense peptide with immunomodulatory effects."
            tvPeptide2Conc.text = "2.5-3.0 mg/mL"
            tvPeptide2App.text = "Weekly"
            tvPeptide2Result.text = "Reduces bacterial load by 75-85% and promotes remineralization within 4-6 weeks"
            
            // Analysis
            tvRiskVal.text = "65"
            tvRiskVal.setTextColor(Color.parseColor("#D84315")) // darker red/orange
            pbRisk.progress = 65
            pbRisk.progressTintList = ColorStateList.valueOf(Color.parseColor("#FF5722"))
            
            tvProtectionVal.text = "45"
            pbProtection.progress = 45
            
            tvFutureVal.text = "85"
            pbFuture.progress = 85
            
            // Treatment Plan
            tvPlan1Title.text = "Apply P-113 (Histatin Derivative)"
            tvPlan1Desc.text = "Weekly application for 4-6 weeks - 2.5-3.0 mg/mL"
            tvPlan1Priority.text = "Priority: High"
            // Change priority color if needed, but High is usually red/orange? Image says Priority: High (orange bg?)
            tvPlan1Priority.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF3E0")) // Orange light
            tvPlan1Priority.setTextColor(Color.parseColor("#E65100"))
            
            tvPlan2Desc.text = "Book appointment in 14 days for progress check"
            
            // Effectiveness
            tvPercentage.text = "92%"
            tvDuration.text = "2-4 weeks"
            
        } else if (riskType == "MILD") {
            // Theme: Blue
            val blueCard = Color.parseColor("#2962FF") // Blue
            
            // Risk Card
            cardRisk.setCardBackgroundColor(blueCard)
            tvRiskTitle.text = "Mild"
            tvRiskSubtitle.text = "Early intervention beneficial"
            
            // Peptide 1: Histatin-5 Peptide
            tvPeptide1Name.text = "Histatin-5 Peptide"
            tvPeptide1Name.setTextColor(Color.parseColor("#6200EA")) // Keep purple name? Image shows purple name.
            tvPeptide1Tag.text = "Mild"
            tvPeptide1Tag.setBackgroundResource(R.drawable.bg_tag_green) // Assuming we have this or similar
            tvPeptide1Tag.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E8F5E9")) // Light Green
            tvPeptide1Tag.setTextColor(Color.parseColor("#2E7D32")) // Green text
            tvPeptide1Desc.text = "Natural salivary peptide effective for mild caries prevention in young patients. Promotes enamel remineralization."
            tvPeptide1Conc.text = "1.5-2.0 mg/mL"
            tvPeptide1App.text = "Bi-weekly"
            tvPeptide1Result.text = "Prevents caries progression and strengthens enamel within 2-4 weeks"
            
            // Hide Second Peptide Card
            val cardPeptide2 = findViewById<CardView>(R.id.card_peptide_2)
            cardPeptide2.visibility = android.view.View.GONE
            
            // Analysis
            tvRiskVal.text = "35"
            pbRisk.progress = 35
            
            tvProtectionVal.text = "60"
            pbProtection.progress = 60
            
            tvFutureVal.text = "90"
            pbFuture.progress = 90
            
            // Treatment Plan
            tvPlan1Title.text = "Apply Nisin Z"
            tvPlan1Desc.text = "Bi-weekly application for 1 month - 1.5-2.0 mg/mL"
            tvPlan1Priority.text = "Priority: Medium"
            tvPlan1Priority.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E3F2FD")) // Blue
            tvPlan1Priority.setTextColor(Color.parseColor("#1565C0"))
            
            tvPlan2Desc.text = "Book appointment in 14 days for progress check"
            
            // Effectiveness
            tvPercentage.text = "95%"
            tvDuration.text = "2-3 weeks"
            
        } else {
            // SEVERE (Default Red Theme)
            // Ensure 2nd card is visible
             val cardPeptide2 = findViewById<CardView>(R.id.card_peptide_2)
             cardPeptide2.visibility = android.view.View.VISIBLE
        }
    }
}
