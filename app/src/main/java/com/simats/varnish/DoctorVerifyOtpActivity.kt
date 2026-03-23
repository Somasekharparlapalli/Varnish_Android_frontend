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

class DoctorVerifyOtpActivity : BaseActivity() {

    private lateinit var etOtp: EditText
    private lateinit var etNewPassword: EditText
    private lateinit var btnVerify: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_verify_otp)

        email = intent.getStringExtra("email") ?: ""

        etOtp = findViewById(R.id.etOtp)
        etNewPassword = findViewById(R.id.etNewPassword)
        btnVerify = findViewById(R.id.btnVerifyOtp)
        progressBar = findViewById(R.id.progressBar)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnVerify.setOnClickListener {
            val otp = etOtp.text.toString().trim()
            val newPassword = etNewPassword.text.toString().trim()

            if (otp.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            progressBar.visibility = View.VISIBLE
            btnVerify.isEnabled = false

            RetrofitClient.instance.verifyOtp(email, otp, newPassword)
                .enqueue(object : Callback<GenericResponse> {
                    override fun onResponse(call: Call<GenericResponse>, response: Response<GenericResponse>) {
                        progressBar.visibility = View.GONE
                        btnVerify.isEnabled = true

                        if (response.isSuccessful) {
                            val body = response.body()
                            Toast.makeText(this@DoctorVerifyOtpActivity, body?.message ?: "", Toast.LENGTH_SHORT).show()
                            if (body?.status == true) {
                                val intent = Intent(this@DoctorVerifyOtpActivity, DoctorLoginActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            val errorBody = response.errorBody()?.string()
                            val viewMap = mapOf(
                                "otp" to etOtp,
                                "new_password" to etNewPassword
                            )
                            val errorMessage = com.simats.varnish.utils.ErrorUtils.parseAndShowErrors(
                                errorBody,
                                viewMap,
                                "Verification failed"
                            )
                            Toast.makeText(this@DoctorVerifyOtpActivity, errorMessage, Toast.LENGTH_LONG).show()
                        }
                    }

                    override fun onFailure(call: Call<GenericResponse>, t: Throwable) {
                        progressBar.visibility = View.GONE
                        btnVerify.isEnabled = true
                        Toast.makeText(this@DoctorVerifyOtpActivity, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
                    }
                })
        }
    }
}
