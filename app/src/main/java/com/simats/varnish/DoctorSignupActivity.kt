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
    private lateinit var etSpecialty: EditText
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
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        tvSignIn = findViewById(R.id.tvSignIn)
        btnBack = findViewById(R.id.btnBack)
        ivTogglePassword = findViewById(R.id.ivTogglePassword)
        ivToggleConfirmPassword = findViewById(R.id.ivToggleConfirmPassword)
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
        val specialty = etSpecialty.text.toString().trim()
        val clinicName = etClinicName.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Basic Validation
        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || license.isEmpty() ||
            specialty.isEmpty() || clinicName.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length > 72) {
            Toast.makeText(this, "Password cannot be longer than 72 characters", Toast.LENGTH_SHORT).show()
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
                    var errorMessage = "An unknown error occurred."

                    if (errorBody != null) {
                        try {
                            val errorJson = JSONObject(errorBody)
                            if (errorJson.has("detail")) {
                                errorMessage = errorJson.getString("detail")
                            } else if (errorJson.has("message")) {
                                errorMessage = errorJson.getString("message")
                            }
                        } catch (e: Exception) {
                            if (response.code() >= 500) {
                                errorMessage = "Server error. Please try again later."
                            } else {
                                errorMessage = "Signup failed. Please check your details and try again."
                            }
                        }
                    } else {
                        if (response.code() >= 500) {
                            errorMessage = "Server error. Please try again later."
                        } else {
                            errorMessage = "Signup failed. Please check your details and try again."
                        }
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
