package com.simats.varnish

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.simats.varnish.models.ProfileResponse
import com.simats.varnish.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import com.bumptech.glide.Glide

class EditProfileActivity : BaseActivity() {

    private lateinit var etFullName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPhone: EditText
    private lateinit var etSpecialty: EditText
    private lateinit var etClinicName: EditText
    private lateinit var etBio: EditText
    private lateinit var ivProfile: ImageView
    private lateinit var ivProfileIcon: ImageView

    private var selectedImageUri: Uri? = null
    private var currentDoctorId: String = ""

    private var currentLicenseNumber: String = ""

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            ivProfile.setImageURI(it)
            ivProfileIcon.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        setupUI()

        // Get data sent from ProfileActivity
        val intent = intent
        val fullNameFromIntent = intent.getStringExtra("fullName")
        val emailFromIntent = intent.getStringExtra("email")
        val phoneFromIntent = intent.getStringExtra("phone")
        val specialtyFromIntent = intent.getStringExtra("specialty")

        // Set these values to EditTexts
        etFullName.setText(fullNameFromIntent)
        etEmail.setText(emailFromIntent)
        etPhone.setText(phoneFromIntent)
        etSpecialty.setText(specialtyFromIntent)
        etClinicName.setText(intent.getStringExtra("clinicName"))

        // Pre-load ID from session as backup
        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        currentDoctorId = sessionPrefs.getString("doctor_id", "") ?: ""

        fetchProfile()
        setupBottomNavigation(-1)
    }

    private fun fetchProfile() {
        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val email = sessionPrefs.getString("email", "") ?: ""

        if (email.isNotEmpty()) {
            RetrofitClient.instance.getDoctorProfile(email).enqueue(object : Callback<ProfileResponse> {
                override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val profile = response.body()!!.data
                        if (profile != null) {
                            currentDoctorId = profile.id ?: ""

                            etFullName.setText(profile.fullName)
                            etEmail.setText(profile.email)
                            etPhone.setText(profile.phone)
                            etSpecialty.setText(profile.specialty)
                            etClinicName.setText(profile.clinicName ?: "")
                            etBio.setText(profile.bio ?: "")
                            currentLicenseNumber = profile.licenseNumber ?: ""

                            profile.profileImage?.let { imageUrl ->
                                Glide.with(this@EditProfileActivity)
                                    .load(imageUrl)
                                    .into(ivProfile)
                                ivProfileIcon.visibility = View.GONE
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    Toast.makeText(this@EditProfileActivity, "Failed to load profile", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }

    private fun setupUI() {
        ivProfile = findViewById(R.id.ivProfile)
        ivProfileIcon = findViewById(R.id.ivProfileIcon)
        etFullName = findViewById(R.id.etFullName)
        etEmail = findViewById(R.id.etEmail)
        etPhone = findViewById(R.id.etPhone)
        etSpecialty = findViewById(R.id.etSpecialty)
        etClinicName = findViewById(R.id.etClinicName)
        etBio = findViewById(R.id.etBio)

        etEmail.isEnabled = false

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCancel).setOnClickListener { finish() }

        val changePhotoListener = View.OnClickListener {
            pickImageLauncher.launch("image/*")
        }
        findViewById<TextView>(R.id.tvChangePhoto).setOnClickListener(changePhotoListener)
        ivProfile.setOnClickListener(changePhotoListener)
        ivProfileIcon.setOnClickListener(changePhotoListener)
        findViewById<View>(R.id.btnEditPhotoPencil).setOnClickListener(changePhotoListener)

        findViewById<View>(R.id.btnSave).setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val specialty = etSpecialty.text.toString().trim()
            val clinicName = etClinicName.text.toString().trim()
            val bio = etBio.text.toString().trim()
            val email = etEmail.text.toString().trim()

            if (fullName.isEmpty()) {
                Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show()
            } else {
                updateProfile(currentDoctorId, fullName, email, phone, specialty, clinicName, bio, selectedImageUri)
            }
        }
    }

    private fun updateProfile(id: String, fullName: String, email: String, phone: String, specialty: String, clinicName: String, bio: String, imageUri: Uri?) {
        val idPart = createPartFromString(id.toString())
        val namePart = createPartFromString(fullName)
        val emailPart = createPartFromString(email)
        val phonePart = createPartFromString(phone)
        val specialtyPart = createPartFromString(specialty)
        val clinicPart = createPartFromString(clinicName)
        val bioPart = createPartFromString(bio)

        var imagePart: MultipartBody.Part? = null
        imageUri?.let { uri ->
            val file = getFileFromUri(uri)
            if (file != null) {
                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                imagePart = MultipartBody.Part.createFormData("profile_image", file.name, requestFile)
            }
        }

        RetrofitClient.instance.updateDoctorProfile(idPart, namePart, emailPart, phonePart, specialtyPart, clinicPart, bioPart, imagePart)
            .enqueue(object : Callback<ProfileResponse> {
                override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val result = response.body()!!
                        Toast.makeText(this@EditProfileActivity, result.message, Toast.LENGTH_SHORT).show()
                        if (result.status) {
                            finish()
                        }
                    } else {
                        Toast.makeText(this@EditProfileActivity, "Update Failed", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                    Toast.makeText(this@EditProfileActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun createPartFromString(text: String): RequestBody {
        return text.toRequestBody("text/plain".toMediaTypeOrNull())
    }

    private fun getFileFromUri(uri: Uri): File? {
        val contentResolver = applicationContext.contentResolver
        val tempFile = File.createTempFile("temp_image", ".jpg", cacheDir)
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(tempFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}
