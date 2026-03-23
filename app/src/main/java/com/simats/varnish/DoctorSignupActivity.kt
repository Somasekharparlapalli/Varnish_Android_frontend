package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.simats.varnish.models.DoctorSignupRequest
import com.simats.varnish.models.SignupResponse
import com.simats.varnish.network.RetrofitClient
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DoctorSignupActivity : BaseActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etLicense: EditText
    private lateinit var etSpecialty: android.widget.Spinner
    private lateinit var etClinicName: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnCreateAccount: AppCompatButton
    private lateinit var tvSignIn: TextView
    private lateinit var btnBack: android.widget.ImageView

    private lateinit var ivTogglePassword: android.widget.ImageView
    private lateinit var ivToggleConfirmPassword: android.widget.ImageView
    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_signup)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        etName = findViewById(R.id.etName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etLicense = findViewById(R.id.etLicense)
        etSpecialty = findViewById(R.id.etSpecialty)
        etClinicName = findViewById(R.id.etClinicName)

        val specialties = arrayOf("Select specialty", "General Dentistry", "Orthodontics", "Pediatric Dentistry", "Periodontics", "Endodontics", "Oral Surgery")
        val adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, specialties)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        etSpecialty.adapter = adapter
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        tvSignIn = findViewById(R.id.tvSignIn)
        btnBack = findViewById(R.id.btnBack)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword)

        // Only allow alphabets and spaces in Full Name
        val nameFilter = android.text.InputFilter { source, start, end, _, _, _ ->
            for (i in start until end) {
                if (!Character.isLetter(source[i]) && source[i] != ' ') {
                    return@InputFilter ""
                }
            }
            null
        }
        etName.filters = arrayOf(nameFilter)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        tvSignIn.setOnClickListener {
            finish() // Go back to Login
        }

        btnCreateAccount.setOnClickListener {
            handleSignup()
        }

        ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            togglePasswordVisibility(etPassword, ivTogglePassword, isPasswordVisible)
        }

        ivToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            togglePasswordVisibility(etConfirmPassword, ivToggleConfirmPassword, isConfirmPasswordVisible)
        }
    }

    private fun togglePasswordVisibility(editText: EditText, imageView: android.widget.ImageView, isVisible: Boolean) {
        if (isVisible) {
            editText.transformationMethod = android.text.method.HideReturnsTransformationMethod.getInstance()
            imageView.setImageResource(R.drawable.ic_visibility_off)
        } else {
            editText.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
            imageView.setImageResource(R.drawable.ic_visibility)
        }
        editText.setSelection(editText.text.length)
    }

    private fun handleSignup() {
        val name = etName.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val license = etLicense.text.toString().trim()
        val specialty = etSpecialty.selectedItem.toString()
        val clinicName = etClinicName.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Basic Validation
        if (name.length < 3) {
            Toast.makeText(this, "Full name must be at least 3 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (!name.matches(Regex("^[A-Za-z\\s]+$"))) {
            Toast.makeText(this, "Full name must contain only alphabets", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
            return
        }

        if (!phone.matches(Regex("^[0-9]{10}$"))) {
            Toast.makeText(this, "Phone must be 10 digits", Toast.LENGTH_SHORT).show()
            return
        }

        if (!license.matches(Regex("^[A-Za-z0-9]{5,15}$"))) {
            Toast.makeText(this, "Invalid medical license number", Toast.LENGTH_SHORT).show()
            return
        }

        if (specialty == "Select specialty") {
            Toast.makeText(this, "Please select your specialty", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 8) {
            Toast.makeText(this, "Password must be at least 8 characters", Toast.LENGTH_SHORT).show()
            return
        }

        if (!password.contains(Regex("[A-Z]"))) {
            Toast.makeText(this, "Password must contain uppercase letter", Toast.LENGTH_SHORT).show()
            return
        }

        if (!password.contains(Regex("[a-z]"))) {
            Toast.makeText(this, "Password must contain lowercase letter", Toast.LENGTH_SHORT).show()
            return
        }

        if (!password.contains(Regex("[0-9]"))) {
            Toast.makeText(this, "Password must contain number", Toast.LENGTH_SHORT).show()
            return
        }

        if (!password.contains(Regex("[!@#\$%^&*]"))) {
            Toast.makeText(this, "Password must contain special character", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        val signupRequest = DoctorSignupRequest(
            fullName = name,
            email = email,
            phone = phone,
            medicalLicenseNumber = license,
            specialty = specialty,
            clinicName = clinicName,
            password = password,
            confirmPassword = confirmPassword
        )

        android.util.Log.d("SignupDebug", "Sending Request: $signupRequest")

        RetrofitClient.instance.signupDoctor(signupRequest).enqueue(object : Callback<SignupResponse> {
            override fun onResponse(call: Call<SignupResponse>, response: Response<SignupResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val signupResponse = response.body()!!
                    if (signupResponse.status) {
                        Toast.makeText(this@DoctorSignupActivity, signupResponse.message, Toast.LENGTH_LONG).show()
                        finish() // Return to Login
                    } else {
                        Toast.makeText(this@DoctorSignupActivity, signupResponse.message, Toast.LENGTH_LONG).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val viewMap = mapOf(
                        "fullName" to etName,
                        "email" to etEmail,
                        "phone" to etPhone,
                        "medicalLicenseNumber" to etLicense,
                        "clinicName" to etClinicName,
                        "password" to etPassword,
                        "confirmPassword" to etConfirmPassword
                    )
                    var errorMessage = com.simats.varnish.utils.ErrorUtils.parseAndShowErrors(
                        errorBody,
                        viewMap,
                        "Signup failed. Please check your details and try again."
                    )

                    if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later."
                    }

                    Toast.makeText(this@DoctorSignupActivity, errorMessage, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<SignupResponse>, t: Throwable) {
                android.util.Log.e("SignupDebug", "Network Failure: ${t.message}", t)
                Toast.makeText(this@DoctorSignupActivity, "Network error. Please check your connection and try again.", Toast.LENGTH_LONG).show()
            }
        })
    }
}
