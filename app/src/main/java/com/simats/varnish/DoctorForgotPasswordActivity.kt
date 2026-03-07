package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.models.GenericResponse
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DoctorForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSend: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_forgot_password)

        etEmail = findViewById(R.id.etEmail)
        btnSend = findViewById(R.id.btnSendResetLink)
        progressBar = findViewById(R.id.progressBar)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnSend.setOnClickListener {
            val email = etEmail.text.toString().trim()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            btnSend.isEnabled = false

            RetrofitClient.instance.forgotPassword(email)
                .enqueue(object : Callback<GenericResponse> {
                    override fun onResponse(
                        call: Call<GenericResponse>,
                        response: Response<GenericResponse>
                    ) {
                        progressBar.visibility = View.GONE
                        btnSend.isEnabled = true

                        if (response.isSuccessful) {
                            val body = response.body()
                            Toast.makeText(
                                this@DoctorForgotPasswordActivity,
                                body?.message ?: "Unknown response",
                                Toast.LENGTH_SHORT
                            ).show()

                            if (body?.status == true) {
                                val intent = Intent(
                                    this@DoctorForgotPasswordActivity,
                                    DoctorVerifyOtpActivity::class.java
                                )
                                intent.putExtra("email", email)
                                startActivity(intent)
                            }
                        } else {
                            Toast.makeText(
                                this@DoctorForgotPasswordActivity,
                                "API Error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnSend.isEnabled = true
                        Toast.makeText(
                            this@DoctorForgotPasswordActivity,
                            "Network Error: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}
