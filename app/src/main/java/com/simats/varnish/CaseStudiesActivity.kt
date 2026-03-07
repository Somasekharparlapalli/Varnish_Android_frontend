package com.simats.varnish

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.widget.EditText

class CaseStudiesActivity : BaseActivity() {

    private lateinit var caseStudiesList: LinearLayout
    private val allCaseStudies = mutableListOf<CaseStudyDetail>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_case_studies)

        caseStudiesList = findViewById(R.id.caseStudiesList)

        setupButtons()
        setupMockData()
        populateList(allCaseStudies)
    }

    private fun setupButtons() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        // Filter logic could be added here
        val chips = listOf(
            findViewById<TextView>(R.id.chipAll),
            findViewById<TextView>(R.id.chipPediatric),
            findViewById<TextView>(R.id.chipMiddleAged),
            findViewById<TextView>(R.id.chipGeriatric)
        )
        
        chips.forEach { chip ->
            chip.setOnClickListener {
                // visual selection update
                chips.forEach { c -> 
                    c.setBackgroundResource(R.drawable.bg_chip_unselected)
                    c.setTextColor(Color.parseColor("#757575"))
                }
                chip.setBackgroundResource(R.drawable.bg_chip_selected)
                chip.setTextColor(Color.WHITE)
                
                 // Filter Logic
                 val category = chip.text.toString()
                 val filteredList = if (category == "All") allCaseStudies else allCaseStudies.filter { 
                     it.title.contains(category, ignoreCase = true) || it.ageGroup.contains(category, ignoreCase = true) 
                     // Simple mock matching, in reality would look at category field
                 }
                 populateList(filteredList)
            }
        }
    }

    private fun setupMockData() {
        allCaseStudies.add(
            CaseStudyDetail(
                "LL-37 Efficacy in Middle-Aged Patients",
                "Moderate",
                "Dr. Michael Chen",
                "Jan 28, 2026",
                "Clinical trial evaluating LL-37 antimicrobial peptide application for moderate risk caries prevention in middle-aged adults.",
                "LL-37",
                "87%",
                "35-60 years",
                "• Significant reduction in bacteria colonization\n• Effective against Streptococcus mutans\n• Long-lasting protective effect (8-10 weeks)\n• Well tolerated by all participants"
            )
        )

        allCaseStudies.add(
            CaseStudyDetail(
                "KSL-W Peptide in Adult Caries Management",
                "Moderate",
                "Dr. Emily Rodriguez",
                "Jan 25, 2026",
                "Analysis of KSL-W peptide varnish effectiveness in preventing root caries in adults with moderate risk factors.",
                "KSL-W",
                "89%",
                "33-50 years",
                "• Strong antimicrobial activity\n• Effective on exposed root surfaces\n• Reduced biofilm formation by 75%\n• Monthly application recommended"
            )
        )

        allCaseStudies.add(
            CaseStudyDetail(
                "Nisin Application in Geriatric Dental Care",
                "Severe",
                "Dr. Robert Williams",
                "Jan 23, 2026",
                "Long-term study on Nisin peptide varnish for severe caries risk management in geriatric patients.",
                "Nisin",
                "93%",
                "65+ years",
                "• Highly effective against multi-drug resistant bacteria\n• Safe for elderly patients with comorbidities\n• Reduced need for invasive treatments\n• Improved quality of life scores"
            )
        )
        
        allCaseStudies.add(
            CaseStudyDetail(
                "Cecropin Peptide in High-Risk Seniors",
                "Severe",
                "Dr. Lisa Thompson",
                "Jan 18, 2026",
                "Evaluation of Cecropin antimicrobial peptide in preventing advanced caries in high-risk geriatric population.",
                "Cecropin",
                "91%",
                "60+ years",
                "• Excellent penetration into deep lesions\n• Synergistic effect with Nisin\n• Reduced progression of existing caries\n• Minimal side effects"
            )
        )
        
        allCaseStudies.add(
            CaseStudyDetail(
                "Comparative Analysis of Multiple Peptides",
                "Mixed",
                "Dr. David Park",
                "Jan 15, 2026",
                "Meta-analysis comparing the efficacy of different antimicrobial peptides across various age groups and risk levels.",
                "Multiple",
                "Varies",
                "All Ages",
                "• Age-specific peptides show higher efficacy\n• Combination therapy beneficial in severe cases\n• Patient compliance rates above 95%\n• Cost-effective compared to traditional methods"
            )
        )


    }

    private fun populateList(studies: List<CaseStudyDetail>) {
        caseStudiesList.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (study in studies) {
            val view = inflater.inflate(R.layout.item_case_study_detail, caseStudiesList, false)

            view.findViewById<TextView>(R.id.tvTitle).text = study.title
            
            val badge = view.findViewById<TextView>(R.id.tvBadge)
            badge.text = study.riskLevel
            if (study.riskLevel == "Severe") {
                 badge.setBackgroundResource(R.drawable.bg_badge_severe)
                 badge.setTextColor(Color.parseColor("#D32F2F"))
            } else if (study.riskLevel == "Mixed") {
                 badge.setBackgroundResource(R.drawable.bg_light_purple_rounded) // Reuse generic purple
                 badge.setTextColor(Color.parseColor("#7B1FA2"))
            } else {
                 badge.setBackgroundResource(R.drawable.bg_badge_moderate)
                 badge.setTextColor(Color.parseColor("#FF8F00"))
            }

            view.findViewById<TextView>(R.id.tvAuthor).text = study.author
            view.findViewById<TextView>(R.id.tvDate).text = study.date
            view.findViewById<TextView>(R.id.tvDescription).text = study.description
            
            view.findViewById<TextView>(R.id.tvPeptideValue).text = study.peptide
            view.findViewById<TextView>(R.id.tvEfficacyValue).text = study.efficacy
            view.findViewById<TextView>(R.id.tvAgeValue).text = study.ageGroup
            view.findViewById<TextView>(R.id.tvKeyFindings).text = study.keyFindings

            caseStudiesList.addView(view)
        }
        
        // Update count subtitle
        findViewById<TextView>(R.id.tvSubtitle).text = "${studies.size} studies available"
    }

    data class CaseStudyDetail(
        val title: String,
        val riskLevel: String,
        val author: String,
        val date: String,
        val description: String,
        val peptide: String,
        val efficacy: String,
        val ageGroup: String,
        val keyFindings: String
    )
}
