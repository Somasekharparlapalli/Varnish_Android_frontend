package com.simats.varnish

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.models.AddPatientResponse
import com.simats.varnish.models.PatientRequest
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class AddPatientActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_patient)

        setupHeader()
        setupSpinners()
        setupSaveButton()

        // Auto-generate Patient ID
        val generatedId = "PID-" + System.currentTimeMillis().toString().takeLast(6)
        findViewById<EditText>(R.id.etPatientId).setText(generatedId)
    }

    private fun setupHeader() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupSpinners() {

        // Gender Spinner
        val genderSpinner = findViewById<Spinner>(R.id.spGender)
        val genderOptions = listOf("Select Gender", "Male", "Female", "Other")
        val genderAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, genderOptions)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = genderAdapter

        // Oral Hygiene Spinner
        val hygieneSpinner = findViewById<Spinner>(R.id.spOralHygiene)
        val hygieneOptions = listOf("Select Score", "Excellent", "Good", "Fair", "Poor")
        val hygieneAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, hygieneOptions)
        hygieneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        hygieneSpinner.adapter = hygieneAdapter
    }

    private fun setupSaveButton() {
        findViewById<Button>(R.id.btnSave).setOnClickListener {

            if (validateInputs()) {

                val patientId = findViewById<EditText>(R.id.etPatientId).text.toString()
                val name = findViewById<EditText>(R.id.etName).text.toString()
                val age = findViewById<EditText>(R.id.etAge).text.toString()
                val phone = findViewById<EditText>(R.id.etPhone).text.toString()
                val medicalHistory =
                    findViewById<EditText>(R.id.etMedicalHistory).text.toString()
                val gender =
                    findViewById<Spinner>(R.id.spGender).selectedItem.toString()
                val oralHygiene =
                    findViewById<Spinner>(R.id.spOralHygiene).selectedItem.toString()

                val databaseHelper = DatabaseHelper(this)
                val result = databaseHelper.addPatient(
                    patientId,
                    name,
                    age,
                    gender,
                    phone,
                    medicalHistory,
                    oralHygiene
                )

                if (result != -1L) {
                    syncPatientWithServer(
                        patientId,
                        name,
                        age,
                        gender,
                        phone,
                        medicalHistory,
                        oralHygiene
                    )
                } else {
                    Toast.makeText(
                        this,
                        "Error Saving Patient Locally",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun addPatient(
        patientId: String,
        name: String,
        age: String,
        gender: String,
        phone: String,
        medicalHistory: String,
        oralHygiene: String
    ) {
        val databaseHelper = DatabaseHelper(this)
        val result = databaseHelper.addPatient(
            patientId,
            name,
            age,
            gender,
            phone,
            medicalHistory,
            oralHygiene
        )

        if (result != -1L) {
            syncPatientWithServer(
                patientId,
                name,
                age,
                gender,
                phone,
                medicalHistory,
                oralHygiene
            )
        } else {
            Toast.makeText(this, "Error Saving Patient Locally", Toast.LENGTH_SHORT).show()
        }
    }

    // ✅ FULLY FIXED FUNCTION
    private fun syncPatientWithServer(
        patientId: String,
        name: String,
        age: String,
        gender: String,
        phone: String,
        medicalHistory: String,
        oralHygiene: String
    ) {

        val apiService = RetrofitClient.instance

        // Convert doctorId safely to Int
        val doctorId = VarnishApplication.getDoctorId()?.toIntOrNull()

        if (doctorId == null) {
            Toast.makeText(
                this,
                "Doctor ID missing. Saved locally only.",
                Toast.LENGTH_LONG
            ).show()
            finish()
            return
        }

        // Show Loading Dialog
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        val progressBar = android.widget.ProgressBar(this)
        progressBar.setPadding(40, 40, 40, 40)
        builder.setView(progressBar)
        builder.setCancelable(false)
        builder.setMessage("Saving to server...")
        val loadingDialog = builder.create()
        loadingDialog.show()

        val request = PatientRequest(
            patientId = patientId.trim(),
            fullName = name.trim(),
            age = age.toIntOrNull() ?: 0,
            gender = gender,
            phone_number = phone.trim(),
            medicalHistory = medicalHistory.trim(),
            oralHygieneScore = oralHygiene,
            doctorId = doctorId
        )

        apiService.addPatient(request)
            .enqueue(object : Callback<AddPatientResponse> {

                override fun onResponse(
                    call: Call<AddPatientResponse>,
                    response: Response<AddPatientResponse>
                ) {

                    loadingDialog.dismiss()

                    if (response.isSuccessful && response.body() != null) {

                        val body = response.body()!!

                        if (body.status) {
                            Toast.makeText(
                                this@AddPatientActivity,
                                body.message ?: "Patient Saved Successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                            finish()
                        } else {
                            showErrorDialog(
                                "Server Response Error",
                                body.message ?: "Unknown error"
                            )
                        }

                    } else {
                        val errorBody =
                            response.errorBody()?.string() ?: "No error details"
                        showErrorDialog(
                            "Server Error ${response.code()}",
                            errorBody
                        )
                    }
                }

                override fun onFailure(
                    call: Call<AddPatientResponse>,
                    t: Throwable
                ) {
                    loadingDialog.dismiss()
                    showErrorDialog(
                        "Network Error",
                        t.message ?: "Unknown network error"
                    )
                }
            })
    }

    private fun showErrorDialog(title: String, message: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun validateInputs(): Boolean {

        val patientId = findViewById<EditText>(R.id.etPatientId).text.toString()
        val name = findViewById<EditText>(R.id.etName).text.toString()
        val age = findViewById<EditText>(R.id.etAge).text.toString()
        val phone = findViewById<EditText>(R.id.etPhone).text.toString()
        val genderItem =
            findViewById<Spinner>(R.id.spGender).selectedItem as String
        val hygieneItem =
            findViewById<Spinner>(R.id.spOralHygiene).selectedItem as String

        if (patientId.isEmpty()) {
            Toast.makeText(this, "Please enter patient ID", Toast.LENGTH_SHORT).show()
            return false
        }

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter full name", Toast.LENGTH_SHORT).show()
            return false
        }

        if (age.isEmpty()) {
            Toast.makeText(this, "Please enter age", Toast.LENGTH_SHORT).show()
            return false
        }

        if (genderItem == "Select Gender") {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show()
            return false
        }

        if (phone.isEmpty()) {
            Toast.makeText(this, "Please enter phone number", Toast.LENGTH_SHORT).show()
            return false
        }

        if (hygieneItem == "Select Score") {
            Toast.makeText(this, "Please select oral hygiene score", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }
}
