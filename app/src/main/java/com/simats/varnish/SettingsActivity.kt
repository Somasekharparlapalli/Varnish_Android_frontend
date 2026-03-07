package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.switchmaterial.SwitchMaterial

class SettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        setupBottomNavigation(R.id.nav_settings)

        val prefs = getSharedPreferences("varnish_prefs", MODE_PRIVATE)
        val isDarkMode = prefs.getBoolean("dark_mode", false)

        // General Section
        setupRowSwitch(R.id.rowNotifications, getString(R.string.notifications), getString(R.string.enabled), R.drawable.ic_notifications, R.color.blue_primary, R.color.card_bg_blue, true)
        
        val currentLang = com.simats.varnish.utils.LocaleHelper.getLanguage(this)
        val langName = if (currentLang == "te") "Telugu" else if (currentLang == "hi") "Hindi" else "English"
        setupRowChevron(R.id.rowLanguage, getString(R.string.language), langName, R.drawable.ic_language, R.color.green_primary, R.color.card_bg_green) {
             startActivity(Intent(this, LanguageSelectionActivity::class.java))
        }

        setupRowSwitch(R.id.rowDarkMode, getString(R.string.dark_mode), if (isDarkMode) getString(R.string.enabled) else getString(R.string.disabled), R.drawable.ic_dark_mode, R.color.purple_primary, R.color.card_bg_purple, isDarkMode) { checked ->
             // Persist & Apply
             prefs.edit().putBoolean("dark_mode", checked).apply()
             if (checked) {
                 androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
             } else {
                 androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
             }
             recreate()
        }

        // Privacy & Security Section
        setupRowChevron(R.id.rowChangePassword, getString(R.string.change_password), getString(R.string.update_password), R.drawable.ic_lock, R.color.orange_primary, R.color.card_bg_orange) {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
        setupRowChevron(R.id.rowPrivacySettings, getString(R.string.privacy_settings), getString(R.string.manage_privacy), R.drawable.ic_shield, R.color.red_primary, R.color.card_bg_pink) {
            startActivity(Intent(this, PrivacySettingsActivity::class.java))
        }

        // Support Section
        setupRowChevron(R.id.rowHelp, getString(R.string.help_faq), getString(R.string.get_help), R.drawable.ic_help_outline, R.color.blue_primary, R.color.card_bg_blue) {
            startActivity(Intent(this, FaqActivity::class.java))
        }
        setupRowChevron(R.id.rowAbout, getString(R.string.about_app), getString(R.string.version_info), R.drawable.ic_info_outline, R.color.green_primary, R.color.card_bg_green) {
            startActivity(Intent(this, AboutAppActivity::class.java))
        }
        setupRowChevron(R.id.rowContact, getString(R.string.contact_support), getString(R.string.get_team_help), R.drawable.ic_chat, R.color.blue_primary, R.color.card_bg_indigo) {
            startActivity(Intent(this, ContactSupportActivity::class.java))
        }
        setupRowChevron(R.id.rowFeedback, getString(R.string.feedback), getString(R.string.send_feedback), R.drawable.ic_feedback, R.color.purple_primary, R.color.card_bg_purple) {
            startActivity(Intent(this, FeedbackActivity::class.java))
        }

        // Legal & Information Section
        setupRowChevron(R.id.rowTerms, getString(R.string.terms_service), getString(R.string.read_terms), R.drawable.ic_file_document, R.color.blue_primary, R.color.card_bg_blue) {
            startActivity(Intent(this, TermsOfServiceActivity::class.java))
        }
        setupRowAppInfo(R.id.rowAppInfo)
        setupRowChevron(R.id.rowDisclaimer, getString(R.string.system_disclaimer), getString(R.string.legal_info), R.drawable.ic_warning, R.color.orange_primary, R.color.card_bg_orange) {
            startActivity(Intent(this, SystemDisclaimerActivity::class.java))
        }

        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<View>(R.id.btnLogout).setOnClickListener {
            Toast.makeText(this, getString(R.string.logging_out), Toast.LENGTH_SHORT).show()
            val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
            sessionPrefs.edit().clear().apply()
            val intent = Intent(this, DoctorLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun setupRowAppInfo(viewId: Int) {
        val view = findViewById<View>(viewId)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvSubtitle = view.findViewById<TextView>(R.id.tvSubtitle)
        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
        val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)

        tvTitle.text = getString(R.string.app_info)
        tvSubtitle.text = getString(R.string.version_1_0_0)
        ivIcon.setImageResource(R.drawable.ic_smartphone)
        
        iconContainer.background = ContextCompat.getDrawable(this, R.drawable.bg_white_rounded_16dp)
        iconContainer.background?.setTint(ContextCompat.getColor(this, R.color.bg_teal_light))
        ivIcon.setColorFilter(ContextCompat.getColor(this, R.color.teal_primary))

        view.setOnClickListener {
            startActivity(Intent(this, AppInfoActivity::class.java))
        }
    }

    private fun setupRowChevron(viewId: Int, title: String, subtitle: String, iconRes: Int, colorRes: Int, bgColorRes: Int, onClick: (() -> Unit)? = null) {
        val view = findViewById<View>(viewId)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvSubtitle = view.findViewById<TextView>(R.id.tvSubtitle)
        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
        val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)

        tvTitle.text = title
        tvSubtitle.text = subtitle
        ivIcon.setImageResource(iconRes)
        
        iconContainer.background = ContextCompat.getDrawable(this, R.drawable.bg_white_rounded_16dp)
        iconContainer.background?.setTint(ContextCompat.getColor(this, bgColorRes))
        ivIcon.setColorFilter(ContextCompat.getColor(this, colorRes))

        view.setOnClickListener {
            onClick?.invoke()
        }
    }

    private fun setupRowSwitch(viewId: Int, title: String, subtitle: String, iconRes: Int, colorRes: Int, bgColorRes: Int, isChecked: Boolean, onCheckedChange: ((Boolean) -> Unit)? = null) {
        val view = findViewById<View>(viewId)
        val tvTitle = view.findViewById<TextView>(R.id.tvTitle)
        val tvSubtitle = view.findViewById<TextView>(R.id.tvSubtitle)
        val ivIcon = view.findViewById<ImageView>(R.id.ivIcon)
        val iconContainer = view.findViewById<FrameLayout>(R.id.iconContainer)
        val switchWidget = view.findViewById<SwitchMaterial>(R.id.switchWidget)

        tvTitle.text = title
        tvSubtitle.text = subtitle
        ivIcon.setImageResource(iconRes)

        iconContainer.background = ContextCompat.getDrawable(this, R.drawable.bg_white_rounded_16dp)
        iconContainer.background?.setTint(ContextCompat.getColor(this, bgColorRes))
        ivIcon.setColorFilter(ContextCompat.getColor(this, colorRes))

        switchWidget.isChecked = isChecked
        switchWidget.setOnCheckedChangeListener { _, checked ->
             tvSubtitle.text = if (checked) getString(R.string.enabled) else getString(R.string.disabled)
             onCheckedChange?.invoke(checked)
        }
        
        view.setOnClickListener {
            switchWidget.toggle()
        }
    }
}
