package com.simats.varnish

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton

class ChangePasswordActivity : BaseActivity() {

    private lateinit var etCurrent: EditText
    private lateinit var etNew: EditText
    private lateinit var etConfirm: EditText
    
    private lateinit var ivCheckLength: ImageView
    private lateinit var ivCheckUppercase: ImageView
    private lateinit var ivCheckLowercase: ImageView
    private lateinit var ivCheckNumber: ImageView
    private lateinit var ivCheckSpecial: ImageView
    
    private lateinit var tvCheckLength: TextView
    private lateinit var tvCheckUppercase: TextView
    private lateinit var tvCheckLowercase: TextView
    private lateinit var tvCheckNumber: TextView
    private lateinit var tvCheckSpecial: TextView
    
    private var isLengthValid = false
    private var isUppercaseValid = false
    private var isLowercaseValid = false
    private var isNumberValid = false
    private var isSpecialValid = false
    


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_change_password)

        initViews()
        setupListeners()
        setupBottomNavigation(-1)
    }

    private fun initViews() {
        etCurrent = findViewById(R.id.etCurrent)
        etNew = findViewById(R.id.etNew)
        etConfirm = findViewById(R.id.etConfirm)
        
        ivCheckLength = findViewById(R.id.ivCheckLength)
        ivCheckUppercase = findViewById(R.id.ivCheckUppercase)
        ivCheckLowercase = findViewById(R.id.ivCheckLowercase)
        ivCheckNumber = findViewById(R.id.ivCheckNumber)
        ivCheckSpecial = findViewById(R.id.ivCheckSpecial)
        
        tvCheckLength = findViewById(R.id.tvCheckLength)
        tvCheckUppercase = findViewById(R.id.tvCheckUppercase)
        tvCheckLowercase = findViewById(R.id.tvCheckLowercase)
        tvCheckNumber = findViewById(R.id.tvCheckNumber)
        tvCheckSpecial = findViewById(R.id.tvCheckSpecial)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        findViewById<AppCompatButton>(R.id.btnUpdate).setOnClickListener {
            attemptUpdate()
        }
    }

    private fun setupListeners() {
        val textWatcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validatePassword(etNew.text.toString())
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        }
        etNew.addTextChangedListener(textWatcher)
    }

    private fun validatePassword(password: String) {
        isLengthValid = password.length >= 8
        updateRequirementUI(ivCheckLength, tvCheckLength, isLengthValid)

        isUppercaseValid = password.any { it.isUpperCase() }
        updateRequirementUI(ivCheckUppercase, tvCheckUppercase, isUppercaseValid)

        isLowercaseValid = password.any { it.isLowerCase() }
        updateRequirementUI(ivCheckLowercase, tvCheckLowercase, isLowercaseValid)

        isNumberValid = password.any { it.isDigit() }
        updateRequirementUI(ivCheckNumber, tvCheckNumber, isNumberValid)

        isSpecialValid = password.any { !it.isLetterOrDigit() }
        updateRequirementUI(ivCheckSpecial, tvCheckSpecial, isSpecialValid)
    }

    private fun updateRequirementUI(imageView: ImageView, textView: TextView, isValid: Boolean) {
        if (isValid) {
            imageView.setImageResource(R.drawable.ic_check_circle_green)
            textView.setTextColor(android.graphics.Color.parseColor("#4CAF50"))
        } else {
            imageView.setImageResource(R.drawable.bg_circle_grey_outline)
            textView.setTextColor(android.graphics.Color.parseColor("#757575"))
        }
    }

    private fun attemptUpdate() {
        val current = etCurrent.text.toString()
        val newPass = etNew.text.toString()
        val confirm = etConfirm.text.toString()

        if (current.isEmpty()) {
            etCurrent.error = "Current password required"
            etCurrent.requestFocus()
            return
        }

        if (!isLengthValid || !isUppercaseValid || !isLowercaseValid || !isNumberValid || !isSpecialValid) {
            Toast.makeText(this, "Please meet all password requirements", Toast.LENGTH_SHORT).show()
            return
        }

        if (current == newPass) {
            etNew.error = "New password must be different from current password"
            etNew.requestFocus()
            return
        }



        if (newPass != confirm) {
            etConfirm.error = "Passwords do not match"
            etConfirm.requestFocus()
            return
        }

        val prefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val docId = prefs.getString("doctor_id", "") ?: ""
        
        if (docId.isEmpty()) {
            Toast.makeText(this, "Session expired, please log in again", Toast.LENGTH_SHORT).show()
            return
        }

        val request = com.simats.varnish.models.ChangePasswordRequest(docId, current, newPass)
        com.simats.varnish.network.RetrofitClient.instance.changePassword(request)
            .enqueue(object : retrofit2.Callback<com.simats.varnish.models.GenericResponse> {
                override fun onResponse(call: retrofit2.Call<com.simats.varnish.models.GenericResponse>, response: retrofit2.Response<com.simats.varnish.models.GenericResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val result = response.body()!!
                        Toast.makeText(this@ChangePasswordActivity, result.message, Toast.LENGTH_SHORT).show()
                        if (result.status) {
                            finish()
                        }
                    } else {
                        Toast.makeText(this@ChangePasswordActivity, "Update Failed: Incorrect current password or error", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: retrofit2.Call<com.simats.varnish.models.GenericResponse>, t: Throwable) {
                    Toast.makeText(this@ChangePasswordActivity, "Network error", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
