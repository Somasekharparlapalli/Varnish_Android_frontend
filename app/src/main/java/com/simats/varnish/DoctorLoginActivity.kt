package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.models.DoctorLoginRequest
import com.simats.varnish.models.LoginResponse
import com.simats.varnish.network.RetrofitClient
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.autofill.AutofillManager

class DoctorLoginActivity : BaseActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnSignIn: Button
    private lateinit var tvForgotPassword: TextView
    private lateinit var tvSignUp: TextView
    private lateinit var btnBack: ImageView
    private lateinit var ivTogglePasswordVisibility: ImageView
    private var isPasswordVisible = false

    private lateinit var progressBar: android.widget.ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_login)

        initViews()
        setupListeners()
        checkRememberMe()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnSignIn = findViewById(R.id.btnSignIn)
        tvForgotPassword = findViewById(R.id.tvForgotPassword)
        tvSignUp = findViewById(R.id.tvSignUp)
        ivTogglePasswordVisibility = findViewById(R.id.ivTogglePasswordVisibility)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun checkRememberMe() {
        val sharedPreferences = getSharedPreferences("DoctorLoginPrefs", MODE_PRIVATE)
        val isRemembered = sharedPreferences.getBoolean("isRemembered", false)
        if (isRemembered) {
            val email = sharedPreferences.getString("email", "")
            val password = sharedPreferences.getString("password", "")
            etEmail.setText(email)
            etPassword.setText(password)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        btnSignIn.setOnClickListener {
            handleLogin()
        }

        tvSignUp.setOnClickListener {
             startActivity(Intent(this, DoctorSignupActivity::class.java))
        }

        tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, DoctorForgotPasswordActivity::class.java))
        }

        ivTogglePasswordVisibility.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                // Show Password
                etPassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivTogglePasswordVisibility.setImageResource(R.drawable.ic_visibility_off)
            } else {
                // Hide Password
                etPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                ivTogglePasswordVisibility.setImageResource(R.drawable.ic_visibility)
            }
            // Move cursor to the end
            // Move cursor to the end
            etPassword.setSelection(etPassword.text.length)
        }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                handleLogin()
                true
            } else {
                false
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = android.view.View.VISIBLE
            btnSignIn.isEnabled = false
            etEmail.isEnabled = false
            etPassword.isEnabled = false
            tvSignUp.isEnabled = false
            tvForgotPassword.isEnabled = false
        } else {
            progressBar.visibility = android.view.View.GONE
            btnSignIn.isEnabled = true
            etEmail.isEnabled = true
            etPassword.isEnabled = true
            tvSignUp.isEnabled = true
            tvForgotPassword.isEnabled = true
        }
    }

    private fun handleLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$")
        if (!email.matches(emailRegex)) {
            Toast.makeText(this, "Please enter a valid email", Toast.LENGTH_SHORT).show()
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

        showLoading(true)

        // Clear existing session
        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply()

        val request = DoctorLoginRequest(email, password)
        RetrofitClient.instance.loginDoctor(request).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                showLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    if (loginResponse.status) {
                        Toast.makeText(this@DoctorLoginActivity, "Login Successful! Welcome ${loginResponse.data?.fullName}", Toast.LENGTH_SHORT).show()
                        
                        // Save session for app usage (independent of Remember Me)
                        // Save complete doctor session
                        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
                        val editor = sessionPrefs.edit()

                        editor.putBoolean("isLoggedIn", true)
                        editor.putString("doctor_id", loginResponse.data?.doctorId)
                        editor.putString("full_name", loginResponse.data?.fullName)
                        editor.putString("email", loginResponse.data?.email)
                        editor.putString("specialty", loginResponse.data?.specialty)
                        editor.putString("clinic_name", loginResponse.data?.clinicName)
                        editor.putString("profile_image", loginResponse.data?.profileImage)

                        editor.apply()

                        // Notify Autofill Manager of successful login (Google Password Manager)
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            val autofillManager = getSystemService(AutofillManager::class.java)
                            autofillManager?.commit()
                        }

                        navigateToHome()
                    } else {
                        Toast.makeText(this@DoctorLoginActivity, loginResponse.message, Toast.LENGTH_LONG).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    val viewMap = mapOf(
                        "email" to etEmail,
                        "password" to etPassword
                    )
                    var errorMessage = com.simats.varnish.utils.ErrorUtils.parseAndShowErrors(
                        errorBody,
                        viewMap,
                        "Login failed. Please check your details and try again."
                    )

                    if (response.code() >= 500) {
                        errorMessage = "Server error. Please try again later."
                    }

                    Toast.makeText(this@DoctorLoginActivity, errorMessage, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                 showLoading(false)
                 Toast.makeText(this@DoctorLoginActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun navigateToHome() {
        val intent = Intent(this@DoctorLoginActivity, DoctorHomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}
