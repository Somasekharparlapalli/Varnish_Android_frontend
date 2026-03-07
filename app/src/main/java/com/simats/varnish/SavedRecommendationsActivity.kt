package com.simats.varnish

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.floatingactionbutton.FloatingActionButton

class SavedRecommendationsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saved_recommendations)
        setupBottomNavigation(-1)

        // Setup Header Back Button
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Setup RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rvSavedRecommendations)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = SavedRecommendationsAdapter(getDummyData())

        // Setup FAB
        findViewById<FloatingActionButton>(R.id.fabChat).setOnClickListener {
            Toast.makeText(this, "Opening Chat...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getDummyData(): List<SavedRecommendation> {
        return listOf(
            SavedRecommendation(
                "Severe Caries Treatment - Nisin & Cecropin Peptides",
                "Geriatric patient • Multiple teeth affected",
                "Jan 23, 2026",
                "Geriatric (65+)",
                "Nisin + Cecropin",
                "6-8 weeks",
                RiskLevel.SEVERE
            ),
            SavedRecommendation(
                "Moderate Caries Treatment - KSL-W & LL-37 Peptides",
                "Middle-aged patient • Posterior molar region",
                "Jan 22, 2026",
                "Middle Ages (30-60)",
                "KSL-W + LL-37",
                "4-6 weeks",
                RiskLevel.MODERATE
            ),
            SavedRecommendation(
                "Mild Caries Prevention - Histatin-5 Peptide",
                "Pediatric patient • Early prevention stage",
                "Jan 20, 2026",
                "Pediatric (0-18)",
                "Histatin-5",
                "2-4 weeks",
                RiskLevel.MILD
            ),
            SavedRecommendation(
                "Moderate Risk Follow-up Treatment",
                "Post-treatment monitoring - Canine region",
                "Jan 15, 2026",
                "Middle Ages (30-60)",
                "KSL-W + LL-37",
                "4-6 weeks",
                RiskLevel.MODERATE
            ),
            SavedRecommendation(
                "Severe Risk - Advanced Antimicrobial Protocol",
                "High decay rate areas detected",
                "Jan 10, 2026",
                "Geriatric (65+)",
                "Nisin + Cecropin",
                "6-8 weeks",
                RiskLevel.SEVERE
            )
        )
    }
}

enum class RiskLevel {
    SEVERE, MODERATE, MILD
}

data class SavedRecommendation(
    val title: String,
    val subtitle: String,
    val date: String,
    val patientType: String,
    val peptides: String,
    val duration: String,
    val riskLevel: RiskLevel
)

class SavedRecommendationsAdapter(private val items: List<SavedRecommendation>) :
    RecyclerView.Adapter<SavedRecommendationsAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvSubtitle: TextView = view.findViewById(R.id.tvSubtitle)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvPatientType: TextView = view.findViewById(R.id.tvPatientType)
        val tvPeptides: TextView = view.findViewById(R.id.tvPeptides)
        val tvDuration: TextView = view.findViewById(R.id.tvDuration)
        val tvRisk: TextView = view.findViewById(R.id.tvRisk)
        val iconContainer: FrameLayout = view.findViewById(R.id.iconContainer)
        val ivDocIcon: ImageView = view.findViewById(R.id.ivDocIcon)
        val riskBadge: FrameLayout = view.findViewById(R.id.riskBadge)
        val ivRiskInfo: ImageView = view.findViewById(R.id.ivRiskInfo)
        val btnView: AppCompatButton = view.findViewById(R.id.btnViewRecommendation)
        val btnDelete: ImageView = view.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saved_recommendation, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.tvTitle.text = item.title
        holder.tvSubtitle.text = item.subtitle
        holder.tvDate.text = item.date
        holder.tvPatientType.text = "•   ${item.patientType}"
        holder.tvPeptides.text = item.peptides
        holder.tvDuration.text = item.duration

        val context = holder.itemView.context

        // Configure Risk Styles
        try {
            when (item.riskLevel) {
                RiskLevel.SEVERE -> {
                    // Icon Header
                    holder.iconContainer.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_severe_bg)) // Light Red
                    holder.ivDocIcon.setImageResource(R.drawable.ic_file_document_red)

                    // Risk Badge
                    holder.riskBadge.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_severe_bg))
                    holder.tvRisk.text = "Severe\nRisk"
                    holder.tvRisk.setTextColor(ContextCompat.getColor(context, R.color.risk_severe_text)) // Red
                    
                    // Risk Info Icon
                    holder.ivRiskInfo.setImageResource(R.drawable.ic_error_outline_red)
                    holder.ivRiskInfo.setColorFilter(ContextCompat.getColor(context, R.color.risk_severe_text))
                }
                RiskLevel.MODERATE -> {
                    // Icon Header
                    holder.iconContainer.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_moderate_bg)) // Light Orange
                    holder.ivDocIcon.setImageResource(R.drawable.ic_file_document_yellow)

                    // Risk Badge
                    holder.riskBadge.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_moderate_bg))
                    holder.tvRisk.text = "Moderate\nRisk"
                    holder.tvRisk.setTextColor(ContextCompat.getColor(context, R.color.risk_moderate_text)) // Orange
                    
                    // Risk Info Icon
                    holder.ivRiskInfo.setImageResource(R.drawable.ic_info_outline_orange)
                     // Or use warning icon if preferred
                    holder.ivRiskInfo.setColorFilter(ContextCompat.getColor(context, R.color.risk_moderate_text))
                }
                RiskLevel.MILD -> {
                     // Icon Header
                    holder.iconContainer.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_mild_bg)) // Light Green
                    holder.ivDocIcon.setImageResource(R.drawable.ic_file_document_green)

                    // Risk Badge
                    holder.riskBadge.background.mutate().setTint(ContextCompat.getColor(context, R.color.risk_mild_bg))
                    holder.tvRisk.text = "Mild Risk" // Or just "Mild Risk"
                    holder.tvRisk.setTextColor(ContextCompat.getColor(context, R.color.risk_mild_text)) // Green
                    
                     // Risk Info Icon
                    holder.ivRiskInfo.setImageResource(R.drawable.ic_check_circle_outline_green)
                    holder.ivRiskInfo.setColorFilter(ContextCompat.getColor(context, R.color.risk_mild_text))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        holder.btnView.setOnClickListener {
             val intent = android.content.Intent(context, RecommendationDetailActivity::class.java)
             intent.putExtra("RISK_TYPE", item.riskLevel.name)
             context.startActivity(intent)
        }

        holder.btnDelete.setOnClickListener {
            Toast.makeText(context, "Delete clicked", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = items.size
}
