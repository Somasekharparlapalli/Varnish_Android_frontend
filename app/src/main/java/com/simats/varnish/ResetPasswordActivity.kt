package com.simats.varnish

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.models.GenericResponse
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ResetPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reset_password)

        val email = intent.getStringExtra("email")
        
        val etOtp = findViewById<EditText>(R.id.etOtp)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val btnReset = findViewById<Button>(R.id.btnResetPassword)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        btnReset.setOnClickListener {
            val token = etOtp.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()

            if (token.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (newPassword.isEmpty()) {
                Toast.makeText(this, "Enter new password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (email.isNullOrEmpty()) {
                Toast.makeText(this, "Could not reset password. Email is missing.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            RetrofitClient.instance.verifyOtp(email, token, newPassword)
                .enqueue(object : Callback<GenericResponse> {

                    override fun onResponse(
                        call: Call<GenericResponse>,
                        response: Response<GenericResponse>
                    ) {
                        if (response.isSuccessful &&
                            response.body()?.status == true) {

                            Toast.makeText(
                                this@ResetPasswordActivity,
                                "Password Reset Successful",
                                Toast.LENGTH_LONG
                            ).show()

                            finish()

                        } else {
                            Toast.makeText(
                                this@ResetPasswordActivity,
                                response.body()?.message ?: "Error",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                        Toast.makeText(
                            this@ResetPasswordActivity,
                            "Server Error: ${t.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                })
        }
    }
}
