package com.simats.varnish

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LearningResourcesActivity : BaseActivity() {

    private lateinit var layoutResources: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_learning_resources)

            layoutResources = findViewById(R.id.layoutResources)
            
            findViewById<View>(R.id.btnBack)?.setOnClickListener {
                finish()
            }

            setupResourceList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupResourceList() {
        allResources = listOf(
            ResourceItem(
                "Understanding Antimicrobial Peptides",
                "Comprehensive guide to antimicrobial peptides, their mechanisms of action, and role in dental care.",
                "Article", "12 min read",
                listOf("Peptide Structure", "Mechanism of Action", "Clinical Applications", "Safety Profile"),
                R.drawable.ic_book_open, "#2E7D32", "#E8F5E9", // Green
                "https://pubmed.ncbi.nlm.nih.gov/32414167/"
            ),
            ResourceItem(
                "AI in Dental Diagnostics",
                "How artificial intelligence is revolutionizing dental caries detection and risk assessment.",
                "Article", "8 min read",
                listOf("Machine Learning Models", "Image Analysis", "Predictive Analytics", "Clinical Integration"),
                R.drawable.ic_scan_teeth, "#1565C0", "#E3F2FD", // Blue
                "https://www.nature.com/articles/s41415-020-1707-8"
            ),
             ResourceItem(
                "Caries Prevention Mechanisms",
                "Detailed explanation of how antimicrobial peptide varnishes prevent dental caries formation.",
                "Video", "15 min read", // Changed to Video for demo
                listOf("Biofilm Disruption", "Bacterial Inhibition", "Remineralization", "Long-term Protection"),
                R.drawable.ic_peptide_types_logo, "#AA00FF", "#F3E5F5", // Purple
                "https://www.youtube.com/results?search_query=caries+prevention+peptides"
            ),
            ResourceItem(
                "Histatin-5: Pediatric Applications",
                "Clinical research paper on Histatin-5 efficacy in preventing caries in children aged 3-12 years.",
                "Research Paper", "24 min read",
                listOf("Clinical Trials", "Safety Data", "Efficacy Results", "Treatment Protocols"),
                R.drawable.ic_file_document, "#2E7D32", "#E8F5E9", // Green
                "https://pubmed.ncbi.nlm.nih.gov/28351654/"
            ),
            ResourceItem(
                "LL-37 and KSL-W Comparative Study",
                "Meta-analysis comparing LL-37 and KSL-W peptides for moderate risk adult patients.",
                "Research Paper", "30 min read",
                listOf("Comparative Efficacy", "Side Effects", "Patient Outcomes", "Cost Analysis"),
                R.drawable.ic_file_document, "#FF8F00", "#FFF3E0", // Orange
                "https://www.ncbi.nlm.nih.gov/pmc/articles/PMC6449556/"
            ),
            ResourceItem(
                "Nisin and Cecropin in Geriatric Care",
                "Longitudinal study on Nisin and Cecropin peptides for severe caries risk in elderly patients.",
                "Research Paper", "22 min read",
                listOf("Geriatric Considerations", "Multidrug Resistance", "Quality of Life", "Compliance Outcomes"),
                R.drawable.ic_file_document, "#D32F2F", "#FFEBEE", // Red
                "https://pubmed.ncbi.nlm.nih.gov/"
            ),
             ResourceItem(
                "Clinical Guidelines 2024",
                "Official guidelines for the application of peptide-based varnishes in clinical settings.",
                "Guideline", "10 min read",
                listOf("Application Protocol", "Dosage", "Contraindications", "Patient Advice"),
                R.drawable.ic_book_open, "#1565C0", "#E3F2FD", // Blue
                "https://www.ada.org/resources/research/science-and-research-institute/evidence-based-dental-research/clinical-assignments"
            )
        )
        
        // Initial load
        filterResources("All")
        
        setupFilters()
    }
    
    private val filterViews = mutableListOf<TextView>()
    private lateinit var allResources: List<ResourceItem>

    private fun setupFilters() {
        val layoutFilters = findViewById<LinearLayout>(R.id.layoutFilters) ?: return
        
        for (i in 0 until layoutFilters.childCount) {
             val view = layoutFilters.getChildAt(i)
             if (view is TextView) {
                 filterViews.add(view)
                 view.setOnClickListener {
                     updateFilterUI(view)
                     val category = view.tag.toString()
                     filterResources(category)
                 }
             }
        }
    }
    
    private fun updateFilterUI(selectedView: TextView) {
        for (view in filterViews) {
            if (view == selectedView) {
                view.setBackgroundResource(R.drawable.bg_chip_selected)
                view.setTextColor(Color.WHITE)
            } else {
                view.setBackgroundResource(R.drawable.bg_chip_unselected)
                view.setTextColor(Color.parseColor("#616161"))
            }
        }
    }

    private fun filterResources(category: String) {
        layoutResources.removeAllViews()
        val inflater = LayoutInflater.from(this)
        
        val filteredList = if (category == "All") {
            allResources
        } else {
            allResources.filter { it.type == category }
        }

        if (filteredList.isEmpty()) {
             // Optional: Show empty state
        }

        for (resource in filteredList) {
            try {
                val view = inflater.inflate(R.layout.item_learning_resource, layoutResources, false)

                view.findViewById<TextView>(R.id.tvTitle)?.text = resource.title
                view.findViewById<TextView>(R.id.tvDescription)?.text = resource.description
                
                // Type Badge
                val tvType = view.findViewById<TextView>(R.id.tvType)
                if (tvType != null) {
                    tvType.text = resource.type
                    try {
                        tvType.setTextColor(Color.parseColor(resource.primaryColor))
                        tvType.background?.setTint(Color.parseColor(resource.secondaryColor))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                
                view.findViewById<TextView>(R.id.tvReadTime)?.text = resource.readTime
                
                // Icon
                val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)
                if (iconContainer != null) {
                    try {
                        iconContainer.background?.setTint(Color.parseColor(resource.secondaryColor))
                    } catch (e: Exception) { e.printStackTrace() }
                }

                val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
                if (ivIcon != null) {
                    ivIcon.setImageResource(resource.iconRes)
                    try {
                        ivIcon.setColorFilter(Color.parseColor(resource.primaryColor))
                    } catch (e: Exception) { e.printStackTrace() }
                }
                
                // Topics
                val chip1 = view.findViewById<TextView>(R.id.chip1)
                val chip2 = view.findViewById<TextView>(R.id.chip2)
                val chip3 = view.findViewById<TextView>(R.id.chip3)
                
                if (chip1 != null) {
                    if (resource.topics.isNotEmpty()) chip1.text = resource.topics[0] else chip1.visibility = View.GONE
                }
                if (chip2 != null) {
                    if (resource.topics.size > 1) chip2.text = resource.topics[1] else chip2.visibility = View.GONE
                }
                if (chip3 != null) {
                    if (resource.topics.size > 2) chip3.text = resource.topics[2] else chip3.visibility = View.GONE
                }

                // Read Now Logic
                val btnReadNow = view.findViewById<LinearLayout>(R.id.btnReadNow)
                btnReadNow.setOnClickListener {
                     val dialog = ExternalResourceDialog(this, resource.title, "${resource.readTime} • ${resource.type}", resource.url)
                     dialog.show()
                }
                
                // Download Logic
                val btnDownload = view.findViewById<LinearLayout>(R.id.btnDownload)
                if (btnDownload != null) {
                    btnDownload.setOnClickListener {
                        android.widget.Toast.makeText(this, "Downloading resource...", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }

                layoutResources.addView(view)
            } catch (e: Exception) {
                e.printStackTrace()
                // Skip this item if it fails
            }
        }
    }


    data class ResourceItem(
        val title: String,
        val description: String,
        val type: String,
        val readTime: String,
        val topics: List<String>,
        val iconRes: Int,
        val primaryColor: String,
        val secondaryColor: String,
        val url: String // Added URL field
    )
}
