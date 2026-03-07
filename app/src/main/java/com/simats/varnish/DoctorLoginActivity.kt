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

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length > 72) {
            Toast.makeText(this, "Password cannot be longer than 72 characters", Toast.LENGTH_SHORT).show()
            return
        }

        // Basic Email Validation
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
             Toast.makeText(this, "Invalid Email Format", Toast.LENGTH_SHORT).show()
             return
        }

        showLoading(true)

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

                        editor.apply()


                        androidx.appcompat.app.AlertDialog.Builder(this@DoctorLoginActivity)
                            .setTitle("Save Login Details")
                            .setMessage("Do you want to save your email and password for next time?")
                            .setPositiveButton("Yes") { _, _ ->
                                val sharedPreferences = getSharedPreferences("DoctorLoginPrefs", MODE_PRIVATE)
                                val editor = sharedPreferences.edit()
                                editor.putBoolean("isRemembered", true)
                                editor.putString("email", email)
                                editor.putString("password", password)
                                editor.apply()
                                navigateToHome()
                            }
                            .setNegativeButton("No") { _, _ ->
                                val sharedPreferences = getSharedPreferences("DoctorLoginPrefs", MODE_PRIVATE)
                                val editor = sharedPreferences.edit()
                                editor.clear()
                                editor.apply()
                                navigateToHome()
                            }
                            .setCancelable(false)
                            .show()
                    } else {
                        Toast.makeText(this@DoctorLoginActivity, loginResponse.message, Toast.LENGTH_LONG).show()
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
                                errorMessage = "Login failed. Please check your details and try again."
                            }
                        }
                    } else {
                        if (response.code() >= 500) {
                            errorMessage = "Server error. Please try again later."
                        } else {
                            errorMessage = "Login failed. Please check your details and try again."
                        }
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
        finishAffinity()
    }
}
