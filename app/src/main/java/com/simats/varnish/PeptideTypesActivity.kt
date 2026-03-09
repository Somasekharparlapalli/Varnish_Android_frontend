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
import androidx.core.content.ContextCompat

class PeptideTypesActivity : BaseActivity(){

    private lateinit var layoutPeptides: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_peptide_types)

        layoutPeptides = findViewById(R.id.layoutPeptides)

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupBottomNavigation(-1) 
        setupPeptideList()
    }

    private fun setupPeptideList() {
        val peptides = listOf(
            Peptide(
                "LL-37 Peptide", "Broad-spectrum Protection",
                "Highly effective against gram-positive and gram-negative bacteria. Ideal for moderate to severe caries prevention.",
                "Effectiveness: 94%", "Duration: 6-8 weeks",
                R.drawable.ic_shield, "#2979FF", "#E3F2FD"
            ),
            Peptide(
                "Nisin Peptide", "Natural Biofilm Inhibitor",
                "Prevents bacterial biofilm formation and targets Streptococcus mutans. Best for early-stage caries prevention.",
                "Effectiveness: 89%", "Duration: 4-6 weeks",
                R.drawable.ic_drop, "#00C853", "#E8F5E9"
            ),
            Peptide(
                "Histatin-5 Peptide", "Rapid Action Formula",
                "Fast-acting antimicrobial with strong candidacidal properties. Effective for mixed bacterial-fungal infections.",
                "Effectiveness: 91%", "Duration: 3-5 weeks",
                R.drawable.ic_lightning, "#AA00FF", "#F3E5F5"
            ),
            Peptide(
                "KSL-W Peptide", "Advanced Synthetic Formula",
                "Engineered peptide with enhanced stability and prolonged antimicrobial activity. Recommended for high-risk patients.",
                "Effectiveness: 96%", "Duration: 8-10 weeks",
                R.drawable.ic_star, "#FF9100", "#FFF3E0"
            ),
            Peptide(
                "Cecropin Peptide", "Membrane Disruption Agent",
                "Disrupts bacterial cell membranes and prevents resistance development. Suitable for recurrent caries cases.",
                "Effectiveness: 92%", "Duration: 5-7 weeks",
                R.drawable.ic_shield_variant, "#FF1744", "#FFEBEE"
            )
        )

        val inflater = LayoutInflater.from(this)

        for ((i, peptide) in peptides.withIndex()) {
            val view = inflater.inflate(R.layout.item_peptide_card, layoutPeptides, false)

            view.findViewById<TextView>(R.id.tvTitle).text = peptide.title
            val subtitle = view.findViewById<TextView>(R.id.tvSubtitle)
            subtitle.text = peptide.subtitle
            subtitle.setTextColor(Color.parseColor(peptide.primaryColor))

            view.findViewById<TextView>(R.id.tvDescription).text = peptide.description

            // Icon Setup
            val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)
            iconContainer.background.setTint(Color.parseColor(peptide.primaryColor)) // Use primary color for bg container to match image style usually, but here image has filled colored shape
            
            // Wait, image shows filled colored shape (blue/green/purple etc) with white icon inside. 
            // My xml for item_peptide_card has backgroundTint hardcoded to #E3F2FD in layout XML but I am overriding it here.
            // In layout I see ImageView app:tint="#2979FF".
            // To match image: Container is filled color (Primary), Icon inside is White.
            iconContainer.background.setTint(Color.parseColor(peptide.primaryColor))
            
            val icon = view.findViewById<ImageView>(R.id.ivIcon)
            icon.setImageResource(peptide.iconRes)
            icon.setColorFilter(Color.WHITE) // Icon is white

            // Badges Setup
            val badgeEffectiveness = view.findViewById<TextView>(R.id.tvEffectiveness)
            badgeEffectiveness.text = peptide.effectiveness
            badgeEffectiveness.setTextColor(Color.parseColor(peptide.primaryColor))
            badgeEffectiveness.background.setTint(Color.parseColor(peptide.secondaryColor))

            val badgeDuration = view.findViewById<TextView>(R.id.tvDuration)
            badgeDuration.text = peptide.duration
            badgeDuration.setTextColor(Color.parseColor(peptide.primaryColor))
            badgeDuration.background.setTint(Color.parseColor(peptide.secondaryColor))
            
            // Card Stroke
             val contentLayout = view.findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.layoutContent)
             val cardView = view.findViewById<androidx.cardview.widget.CardView>(R.id.cardPeptide)
             
             // We can apply stroke to the card view programmatically if we create a drawable for it, 
             // but CardView doesn't support stroke natively easily without material curve. 
             // Alternative: Stroke on the layout inside simple colored CardView.
             
             val shape = android.graphics.drawable.GradientDrawable()
             shape.shape = android.graphics.drawable.GradientDrawable.RECTANGLE
             shape.cornerRadius = 16 * resources.displayMetrics.density
             shape.setColor(Color.WHITE)
             // Using alpha for stroke
             val color = Color.parseColor(peptide.primaryColor)
             val alphaColor = androidx.core.graphics.ColorUtils.setAlphaComponent(color, 64) // 25% opacity
             shape.setStroke(3, alphaColor) // 1dp stroke
             
             // To make it look like border, we set this drawable as background of contentLayout? 
             // But content layout is inside CardView. 
             // Better to set it on a FrameLayout wrapping content or simple view inside.
             // Actually, if we set background on contentLayout, it overlays card background.
             // This works.
             contentLayout.background = shape

            // Show More Text Color
            val layoutShowMore = view.findViewById<LinearLayout>(R.id.layoutShowMore)
            val tvShowMoreText = view.findViewById<TextView>(R.id.tvShowMoreText)
            val ivShowMoreIcon = view.findViewById<ImageView>(R.id.ivShowMoreIcon)

            tvShowMoreText.setTextColor(Color.parseColor(peptide.primaryColor))
            ivShowMoreIcon.setColorFilter(Color.parseColor(peptide.primaryColor))
             
            val clickListener = View.OnClickListener {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(peptide.title)
                    .setMessage("${peptide.subtitle}\n\n${peptide.description}\n\n${peptide.effectiveness}\n${peptide.duration}")
                    .setPositiveButton("Close", null)
                    .show()
            }
            layoutShowMore.setOnClickListener(clickListener)
            view.setOnClickListener(clickListener) // Make entire card clickable for easier interaction

            layoutPeptides.addView(view, i)
        }
    }
}
