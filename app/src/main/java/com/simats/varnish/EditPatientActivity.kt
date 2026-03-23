package com.simats.varnish

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.models.ApiResponse
import com.simats.varnish.models.EditPatientRequest
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditPatientActivity : BaseActivity() {

    private var patientId: Long = -1
    private var currentCustomPatientId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_patient)

        setupHeader()
        setupSpinners()
        loadPatientData()
        setupUpdateButton()
    }

    private fun setupHeader() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupSpinners() {

        val genderSpinner = findViewById<Spinner>(R.id.spGender)
        val genderOptions = listOf("Select Gender", "Male", "Female", "Other")
        val genderAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, genderOptions)
        genderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        genderSpinner.adapter = genderAdapter

        val hygieneSpinner = findViewById<Spinner>(R.id.spOralHygiene)
        val hygieneOptions = listOf("Select Score", "Excellent", "Good", "Fair", "Poor")
        val hygieneAdapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_item, hygieneOptions)
        hygieneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        hygieneSpinner.adapter = hygieneAdapter
    }

    private fun loadPatientData() {

        patientId = intent.getLongExtra("PATIENT_ID", -1)

        if (patientId == -1L) {
            Toast.makeText(this, "Error loading patient", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val dbHelper = DatabaseHelper(this)
        val cursor = dbHelper.getPatient(patientId)

        if (cursor.moveToFirst()) {

            currentCustomPatientId =
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))

            findViewById<EditText>(R.id.etPatientId)
                .setText(currentCustomPatientId)

            findViewById<EditText>(R.id.etName)
                .setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)))

            findViewById<EditText>(R.id.etAge)
                .setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AGE)))

            findViewById<EditText>(R.id.etPhone)
                .setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE)))

            findViewById<EditText>(R.id.etMedicalHistory)
                .setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEDICAL_HISTORY)))

            val gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER))
            val genderSpinner = findViewById<Spinner>(R.id.spGender)
            val genderOptions = listOf("Select Gender", "Male", "Female", "Other")
            val genderIndex = genderOptions.indexOf(gender)
            if (genderIndex >= 0) genderSpinner.setSelection(genderIndex)

            val hygiene = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORAL_HYGIENE))
            val hygieneSpinner = findViewById<Spinner>(R.id.spOralHygiene)
            val hygieneOptions = listOf("Select Score", "Excellent", "Good", "Fair", "Poor")
            val hygieneIndex = hygieneOptions.indexOf(hygiene)
            if (hygieneIndex >= 0) hygieneSpinner.setSelection(hygieneIndex)
        }

        cursor.close()
    }

    private fun setupUpdateButton() {

        findViewById<Button>(R.id.btnUpdate).setOnClickListener {

            if (!validateInputs()) return@setOnClickListener

            val name = findViewById<EditText>(R.id.etName).text.toString().trim()
            val age = findViewById<EditText>(R.id.etAge).text.toString().trim()
            val phone = findViewById<EditText>(R.id.etPhone).text.toString().trim()
            val medicalHistory = findViewById<EditText>(R.id.etMedicalHistory).text.toString().trim()
            val gender = findViewById<Spinner>(R.id.spGender).selectedItem.toString()
            val oralHygiene = findViewById<Spinner>(R.id.spOralHygiene).selectedItem.toString()

            val dbHelper = DatabaseHelper(this)
            val rows = dbHelper.updatePatient(
                patientId,
                name,
                age,
                gender,
                phone,
                medicalHistory,
                oralHygiene,
                currentCustomPatientId
            )

            if (rows > 0) {
                syncUpdatedPatientWithServer(
                    name,
                    age,
                    gender,
                    phone,
                    medicalHistory,
                    oralHygiene
                )
            } else {
                Toast.makeText(this, "Local update failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun syncUpdatedPatientWithServer(
        name: String,
        age: String,
        gender: String,
        phone: String,
        medicalHistory: String,
        oralHygiene: String
    ) {

        // ✅ EXACT MATCH WITH BACKEND ENUM (NO LOWERCASE)
        val request = EditPatientRequest(
            full_name = name,
            age = age.toInt(),
            gender = gender,
            phone_number = phone,
            medical_history = if (medicalHistory.isEmpty()) null else medicalHistory,
            oral_hygiene_score = oralHygiene
        )

        Log.d("EDIT_REQUEST", request.toString())

        val loading = ProgressBar(this)
        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(loading)
            .setCancelable(false)
            .create()
        dialog.show()

        RetrofitClient.instance
            .updatePatient(currentCustomPatientId, request)
            .enqueue(object : Callback<ApiResponse> {

                override fun onResponse(
                    call: Call<ApiResponse>,
                    response: Response<ApiResponse>
                ) {
                    dialog.dismiss()

                    if (response.isSuccessful && response.body()?.status == true) {

                        Toast.makeText(
                            this@EditPatientActivity,
                            "Patient Updated Successfully",
                            Toast.LENGTH_SHORT
                        ).show()

                        setResult(RESULT_OK)
                        finish()

                    } else {
                        val errorBody = response.errorBody()?.string()
                        val viewMap = mapOf(
                            "full_name" to findViewById<EditText>(R.id.etName),
                            "age" to findViewById<EditText>(R.id.etAge),
                            "phone_number" to findViewById<EditText>(R.id.etPhone),
                            "medical_history" to findViewById<EditText>(R.id.etMedicalHistory)
                        )
                        val errorMessage = com.simats.varnish.utils.ErrorUtils.parseAndShowErrors(
                            errorBody,
                            viewMap,
                            "Update failed"
                        )
                        showErrorDialog("Server Error", errorMessage)
                    }
                }

                override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                    dialog.dismiss()
                    Toast.makeText(
                        this@EditPatientActivity,
                        "Updated locally. Network error.",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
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

        val name = findViewById<EditText>(R.id.etName).text.toString().trim()
        val age = findViewById<EditText>(R.id.etAge).text.toString().trim()
        val phone = findViewById<EditText>(R.id.etPhone).text.toString().trim()
        val gender = findViewById<Spinner>(R.id.spGender).selectedItem.toString()
        val hygiene = findViewById<Spinner>(R.id.spOralHygiene).selectedItem.toString()

        if (name.isEmpty()) {
            Toast.makeText(this, "Enter full name", Toast.LENGTH_SHORT).show()
            return false
        }

        if (age.isEmpty()) {
            Toast.makeText(this, "Enter age", Toast.LENGTH_SHORT).show()
            return false
        }

        if (phone.length != 10) {
            Toast.makeText(this, "Phone must be 10 digits", Toast.LENGTH_SHORT).show()
            return false
        }

        if (gender == "Select Gender") {
            Toast.makeText(this, "Select gender", Toast.LENGTH_SHORT).show()
            return false
        }

        if (hygiene == "Select Score") {
            Toast.makeText(this, "Select oral hygiene score", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }
}