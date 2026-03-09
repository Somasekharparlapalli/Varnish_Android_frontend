package com.simats.varnish

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.google.android.material.switchmaterial.SwitchMaterial

class PrivacySettingsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy_settings)

        setupListeners()
        setupBottomNavigation(-1)
    }

    private fun setupListeners() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<AppCompatButton>(R.id.btnSave).setOnClickListener {
            Toast.makeText(this, "Privacy settings saved", Toast.LENGTH_SHORT).show()
            finish()
        }

        setupSwitchListener(R.id.switchDiagnostic, "Diagnostic data sharing")
        setupSwitchListener(R.id.switchUsage, "Usage analytics")
        setupSwitchListener(R.id.switchLocation, "Location services")
        setupSwitchListener(R.id.switchRecs, "Personalized recommendations")
        setupSwitchListener(R.id.switchMarketing, "Marketing communications")
        setupSwitchListener(R.id.switchThirdParty, "Third-party sharing")

        findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.rowExport).setOnClickListener {
            Toast.makeText(this, "Preparing data export...", Toast.LENGTH_SHORT).show()
        }

        findViewById<androidx.constraintlayout.widget.ConstraintLayout>(R.id.rowDelete).setOnClickListener {
             Toast.makeText(this, "Delete data requested", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSwitchListener(switchId: Int, name: String) {
        findViewById<SwitchMaterial>(switchId).setOnCheckedChangeListener { _, isChecked ->
             // In a real app, save to SharedPreferences here
             // Toast.makeText(this, "$name: ${if (isChecked) "Enabled" else "Disabled"}", Toast.LENGTH_SHORT).show()
        }
    }
}
