package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.databinding.ActivityPatientDetailsBinding
import com.simats.varnish.models.GenericResponse
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PatientDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityPatientDetailsBinding
    private var patientId: Long = 0

    // ✅ Modern Activity Result API
    private val editPatientLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                // 🔄 Reload updated patient from SQLite instantly
                loadPatientData()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPatientDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation(-1)

        patientId = intent.getLongExtra("PATIENT_ID", 0)

        binding.btnScanTeeth.setOnClickListener {
            val fullName = binding.tvName.text.toString()
            val customId = binding.tvPatientId.text.toString()
            val scanIntent = Intent(this, ScanTeethActivity::class.java)
            scanIntent.putExtra("PATIENT_ID", patientId)
            scanIntent.putExtra("PATIENT_NAME", fullName)
            scanIntent.putExtra("CUSTOM_PATIENT_ID", customId)
            startActivity(scanIntent)
        }

        binding.btnViewHistory.setOnClickListener {
            val historyIntent = Intent(this, ScanHistoryActivity::class.java)
            historyIntent.putExtra("PATIENT_ID", patientId)
            startActivity(historyIntent)
        }

        binding.btnEditPatient.setOnClickListener {
            val editIntent = Intent(this, EditPatientActivity::class.java)
            editIntent.putExtra("PATIENT_ID", patientId)

            // ✅ Use launcher instead of startActivity()
            editPatientLauncher.launch(editIntent)
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnDeletePatient.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    override fun onResume() {
        super.onResume()
        if (patientId != 0L) {
            loadPatientData()
        }
    }

    private fun loadPatientData() {
        val dbHelper = DatabaseHelper(this)
        val cursor = dbHelper.getPatient(patientId)

        if (cursor.moveToFirst()) {
            val customPatientId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
            val age = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AGE))
            val gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE))
            val medicalHistory = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEDICAL_HISTORY))
            val oralHygiene = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORAL_HYGIENE))

            binding.tvPatientId.text = customPatientId ?: "N/A"
            binding.tvName.text = name
            binding.tvAge.text = age
            binding.tvGender.text = gender
            binding.tvPhone.text = phone
            binding.tvMedicalHistory.text = if (medicalHistory.isNullOrEmpty()) "None" else medicalHistory
            binding.tvOralHygiene.text = oralHygiene ?: "N/A"
        }

        cursor.close()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Patient")
            .setMessage("Are you sure you want to delete this patient? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deletePatient()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deletePatient() {
        val doctorId = VarnishApplication.getDoctorId()?.toIntOrNull()

        if (doctorId == null) {
            deletePatientLocally()
            return
        }

        val builder = AlertDialog.Builder(this)
        val progressBar = android.widget.ProgressBar(this)
        progressBar.setPadding(40, 40, 40, 40)
        builder.setView(progressBar)
        builder.setCancelable(false)
        builder.setMessage("Deleting from server...")
        val loadingDialog = builder.create()
        loadingDialog.show()

        val customPatientIdVal = binding.tvPatientId.text.toString()
        val apiService = RetrofitClient.instance

        apiService.deletePatient(customPatientIdVal).enqueue(object : Callback<GenericResponse> {
            override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                loadingDialog.dismiss()
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@PatientDetailsActivity,
                        response.body()?.message ?: "Patient deleted successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                    deletePatientLocally()
                } else {
                    Toast.makeText(
                        this@PatientDetailsActivity,
                        "Server issue. Deleted locally.",
                        Toast.LENGTH_SHORT
                    ).show()
                    deletePatientLocally()
                }
            }

            override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                loadingDialog.dismiss()
                Toast.makeText(
                    this@PatientDetailsActivity,
                    "Network error: ${t.message}. Deleted locally.",
                    Toast.LENGTH_SHORT
                ).show()
                deletePatientLocally()
            }
        })
    }

    private fun deletePatientLocally() {
        val dbHelper = DatabaseHelper(this)
        val success = dbHelper.deletePatient(patientId)
        if (success) {
            Toast.makeText(this, "Patient deleted successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error deleting patient locally", Toast.LENGTH_SHORT).show()
        }
    }
}
