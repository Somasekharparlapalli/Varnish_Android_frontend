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
    private lateinit var ivCheckNumber: ImageView
    
    private lateinit var tvCheckLength: TextView
    private lateinit var tvCheckUppercase: TextView
    private lateinit var tvCheckNumber: TextView
    
    private var isLengthValid = false
    private var isUppercaseValid = false
    private var isNumberValid = false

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
        ivCheckNumber = findViewById(R.id.ivCheckNumber)
        
        tvCheckLength = findViewById(R.id.tvCheckLength)
        tvCheckUppercase = findViewById(R.id.tvCheckUppercase)
        tvCheckNumber = findViewById(R.id.tvCheckNumber)
        
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        findViewById<AppCompatButton>(R.id.btnUpdate).setOnClickListener {
            attemptUpdate()
        }
    }

    private fun setupListeners() {
        etNew.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validatePassword(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun validatePassword(password: String) {
        // Requirement 1: At least 6 characters
        isLengthValid = password.length >= 6
        updateRequirementUI(ivCheckLength, tvCheckLength, isLengthValid)

        // Requirement 2: One uppercase letter
        isUppercaseValid = password.any { it.isUpperCase() }
        updateRequirementUI(ivCheckUppercase, tvCheckUppercase, isUppercaseValid)

        // Requirement 3: One number
        isNumberValid = password.any { it.isDigit() }
        updateRequirementUI(ivCheckNumber, tvCheckNumber, isNumberValid)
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

        if (!isLengthValid || !isUppercaseValid || !isNumberValid) {
            Toast.makeText(this, "Please meet all password requirements", Toast.LENGTH_SHORT).show()
            return
        }

        if (newPass != confirm) {
            etConfirm.error = "Passwords do not match"
            etConfirm.requestFocus()
            return
        }

        // Simulate successful update
        Toast.makeText(this, "Password updated successfully", Toast.LENGTH_SHORT).show()
        finish()
    }
}
