package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import de.hdodenhof.circleimageview.CircleImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DoctorHomeActivity : BaseActivity() {

    private val TAG = "DoctorHomeActivity"

    // Base URL from RetrofitClient
    private val BASE_URL = com.simats.varnish.network.RetrofitClient.BASE_URL


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_home)

        loadDoctorDetails()
        setupBottomNavigation()
        setupQuickActions()
        setupFab()
        setupNotifications()

        // Handle Back press to exit the app from Home screen
        onBackPressedDispatcher.addCallback(this, object : androidx.activity.OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                androidx.appcompat.app.AlertDialog.Builder(this@DoctorHomeActivity)
                    .setTitle("Exit App")
                    .setMessage("Do you want to close the application?")
                    .setPositiveButton("Yes") { _, _ ->
                        finishAffinity()
                    }
                    .setNegativeButton("No", null)
                    .show()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        loadDoctorDetails()
        loadQuickStats()
    }

    // =========================
    // Quick Stats Calculation
    // =========================
    private fun loadQuickStats() {
        try {
            val dbHelper = DatabaseHelper(this)
            val doctorId = VarnishApplication.getDoctorId() ?: ""
            val cursor = dbHelper.getAllPatients(doctorId)
            val totalPatients = cursor.count
            cursor.close()

            // Scans completed -> from DB
            val scanCursor = dbHelper.getAllScans(doctorId)
            val totalScans = scanCursor.count
            scanCursor.close()

            // "High Risk" cases -> Count from DB
            var highRiskCount = 0
            val allScansCursor = dbHelper.getAllScans(doctorId)
            if (allScansCursor.moveToFirst()) {
                do {
                    val sev = allScansCursor.getString(allScansCursor.getColumnIndexOrThrow("severity"))
                    if (sev.contains("High", true) || sev.contains("Severe", true)) {
                        highRiskCount++
                    }
                } while (allScansCursor.moveToNext())
            }
            allScansCursor.close()

            val tvPatientsCount = findViewById<TextView>(R.id.tvPatientsCount)
            val tvHighRiskCount = findViewById<TextView>(R.id.tvHighRiskCount)
            val tvScansCount = findViewById<TextView>(R.id.tvScansCount)

            tvPatientsCount?.text = totalPatients.toString()
            tvHighRiskCount?.text = highRiskCount.toString()
            tvScansCount?.text = totalScans.toString()
        } catch (e: Exception) {
            Log.e(TAG, "Error loading quick stats: ${e.message}")
            // Fallback values if DB fails
            findViewById<TextView>(R.id.tvPatientsCount)?.text = "0"
            findViewById<TextView>(R.id.tvHighRiskCount)?.text = "0"
            findViewById<TextView>(R.id.tvScansCount)?.text = "0"
        }

        // Handle Clicks
        findViewById<View>(R.id.cardPatientsCount)?.setOnClickListener {
            startActivity(Intent(this, MyPatientsActivity::class.java))
        }
        
        findViewById<View>(R.id.cardHighRiskCount)?.setOnClickListener {
            val intent = Intent(this, ScanHistoryActivity::class.java)
            intent.putExtra("FILTER_SEVERITY", "severe")
            startActivity(intent)
        }
        
        findViewById<View>(R.id.cardScansCount)?.setOnClickListener {
            startActivity(Intent(this, ScanHistoryActivity::class.java))
        }
    }
// =========================
// Load Doctor Name + Image
// =========================
    private fun loadDoctorDetails() {
        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)

        val fullName = sessionPrefs.getString("full_name", "Doctor") ?: "Doctor"
        val specialty = sessionPrefs.getString("specialty", "Dentist") ?: "Dentist"
        val clinicName = sessionPrefs.getString("clinic_name", "Varnish Dental Clinic") ?: "Varnish Dental Clinic"
        val profileImage = sessionPrefs.getString("profile_image", "")

        val tvGreeting = findViewById<TextView>(R.id.tvGreeting)
        val tvDoctorName = findViewById<TextView>(R.id.tvDoctorName)
        val tvSpecialization = findViewById<TextView>(R.id.tvSpecialization)
        val tvCurrentDate = findViewById<TextView>(R.id.tvCurrentDate)
        val tvClinicName = findViewById<TextView>(R.id.tvClinicName)
        val ivProfile = findViewById<CircleImageView>(R.id.ivProfile)

        // Set Dynamic Greeting
        tvGreeting.text = getGreeting()

        // Avoid double Dr.
        tvDoctorName.text = if (fullName.startsWith("Dr.", true)) fullName else "Dr. $fullName"
        
        // Set Specialty
        tvSpecialization.text = specialty

        // Set Current Date
        val sdf = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())
        tvCurrentDate.text = sdf.format(Date())

        // Set Clinic Name
        tvClinicName.text = clinicName

        if (!profileImage.isNullOrEmpty()) {
            val imageUrl = if (profileImage.startsWith("http")) {
                profileImage
            } else {
                BASE_URL + profileImage
            }

            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_user_profile)
                .error(R.drawable.ic_user_profile)
                .circleCrop()
                .into(ivProfile)
        } else {
            ivProfile.setImageResource(R.drawable.ic_user_profile)
        }

        ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun getGreeting(): String {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)

        return when (hour) {
            in 0..11 -> "Good Morning,"
            in 12..15 -> "Good Afternoon,"
            in 16..20 -> "Good Evening,"
            else -> "Good Night,"
        }
    }
    // =========================
    // Bottom Navigation
    // =========================
    private fun setupBottomNavigation() {
        super.setupBottomNavigation(R.id.nav_home)

        findViewById<View>(R.id.ivProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    // =========================
    // Floating Chat Button
    // =========================
    private fun setupFab() {
        findViewById<FloatingActionButton>(R.id.fabChat).setOnClickListener {
            startActivity(Intent(this, ChatBotActivity::class.java))
        }
    }

    // =========================
    // Notification Click
    // =========================
    private fun setupNotifications() {
        findViewById<View>(R.id.btnNotification).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }
    }

    // =========================
    // Quick Actions
    // =========================
    private fun setupQuickActions() {

        configureQuickAction(
            R.id.actionScanTeeth,
            getString(R.string.action_scan_teeth),
            R.drawable.ic_camera_white,
            R.color.icon_bg_blue_solid,
            R.color.card_bg_blue
        )

        findViewById<View>(R.id.actionScanTeeth).setOnClickListener {
            startActivity(Intent(this, ScanTeethActivity::class.java))
        }

        configureQuickAction(
            R.id.actionPeptideTypes,
            getString(R.string.action_peptide_types),
            R.drawable.ic_peptide_sparkle,
            R.color.icon_bg_indigo_solid,
            R.color.card_bg_indigo
        )

        findViewById<View>(R.id.actionPeptideTypes).setOnClickListener {
            startActivity(Intent(this, PeptideTypesActivity::class.java))
        }

        configureQuickAction(
            R.id.actionVarnishInfo,
            getString(R.string.action_varnish_info),
            R.drawable.ic_shield_white,
            R.color.icon_bg_purple_solid,
            R.color.card_bg_purple
        )

        findViewById<View>(R.id.actionVarnishInfo).setOnClickListener {
            startActivity(Intent(this, VarnishInfoActivity::class.java))
        }

        configureQuickAction(
            R.id.actionScanHistory,
            getString(R.string.action_scan_history),
            R.drawable.ic_description,
            R.color.icon_bg_green_solid,
            R.color.card_bg_green
        )

        findViewById<View>(R.id.actionScanHistory).setOnClickListener {
            startActivity(Intent(this, ScanHistoryActivity::class.java))
        }

        configureQuickAction(
            R.id.actionPrevention,
            getString(R.string.action_prevention),
            R.drawable.ic_book_white,
            R.color.icon_bg_orange_solid,
            R.color.card_bg_orange
        )

        findViewById<View>(R.id.actionPrevention).setOnClickListener {
            startActivity(Intent(this, PreventionTipsActivity::class.java))
        }

        configureQuickAction(
            R.id.actionSavedPlans,
            getString(R.string.action_saved_plans),
            R.drawable.ic_bookmark_white,
            R.color.icon_bg_pink_solid,
            R.color.card_bg_pink
        )

        findViewById<View>(R.id.actionSavedPlans).setOnClickListener {
            startActivity(Intent(this, SavedRecommendationsActivity::class.java))
        }
    }

    private fun configureQuickAction(
        viewId: Int,
        title: String,
        iconRes: Int,
        iconBgColorRes: Int,
        cardBgColorRes: Int
    ) {
        val root = findViewById<View>(viewId)
        val cardView = root as? MaterialCardView
        val tvName = root?.findViewById<TextView>(R.id.tvActionName)
        val ivIcon = root?.findViewById<ImageView>(R.id.ivActionIcon)
        val iconContainer = root?.findViewById<FrameLayout>(R.id.iconContainer)

        tvName?.text = title
        ivIcon?.setImageResource(iconRes)
        
        cardView?.setCardBackgroundColor(ContextCompat.getColor(this, cardBgColorRes))
        
        iconContainer?.backgroundTintList = android.content.res.ColorStateList.valueOf(
            ContextCompat.getColor(this, iconBgColorRes)
        )
    }

}
