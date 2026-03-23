package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import com.bumptech.glide.Glide
import com.simats.varnish.models.ProfileResponse
import com.simats.varnish.models.ProfileData
import com.simats.varnish.network.RetrofitClient
import android.content.SharedPreferences
import android.net.Uri
import android.widget.ImageView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import de.hdodenhof.circleimageview.CircleImageView

class ProfileActivity : BaseActivity() {

    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvSpecialty: TextView
    private lateinit var tvSpecialtyInfo: TextView
    private lateinit var tvLicense: TextView
    private lateinit var tvBio: TextView
    private lateinit var ivProfileImage: CircleImageView
    private lateinit var sessionPrefs: SharedPreferences

    private val TAG = "ProfileActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)

        tvSpecialtyInfo = findViewById(R.id.tvSpecialtyInfo)
        tvName = findViewById(R.id.tvProfileName)
        tvEmail = findViewById(R.id.tvEmail)
        tvPhone = findViewById(R.id.tvPhone)
        tvSpecialty = findViewById(R.id.tvProfileRole)
        tvLicense = findViewById(R.id.tvLicense)
        tvBio = findViewById(R.id.tvBio)
        ivProfileImage = findViewById(R.id.ivProfileImage)

        setupBottomNavigation(R.id.nav_profile)
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        loadSessionProfile()
        fetchProfile()
    }

    private fun loadSessionProfile() {
        tvName.text = sessionPrefs.getString("full_name", "Doctor Name")
        tvEmail.text = "Email: ${sessionPrefs.getString("email", "Email Not Available")}"
        tvPhone.text = "Phone Number: ${sessionPrefs.getString("doctor_phone", "Phone Not Available")}"
        tvSpecialty.text = sessionPrefs.getString("specialty", "Specialty Not Available")
        tvSpecialtyInfo.text = "Specialty: ${sessionPrefs.getString("specialty", "Not Available")}"
        tvLicense.text = "License: ${sessionPrefs.getString("medical_license", "Not Available")}"
        val clinicName = sessionPrefs.getString("clinic_name", "Varnish Dental Clinic")
        tvBio.text = "Clinic: $clinicName\n\nBio: ${sessionPrefs.getString("bio", "No bio provided.")}"

        val imagePath = sessionPrefs.getString("profile_image", "")
        if (!imagePath.isNullOrEmpty()) {
            val imageUrl = if (imagePath.startsWith("http")) imagePath else "${RetrofitClient.BASE_URL}$imagePath"
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_user_profile)
                .error(R.drawable.ic_user_profile)
                .into(ivProfileImage)
        } else {
            ivProfileImage.setImageResource(R.drawable.ic_user_profile)
        }
    }

    private fun fetchProfile() {
        val email = sessionPrefs.getString("email", "") ?: return
        if (email.isEmpty()) return

        RetrofitClient.instance.getDoctorProfile(email).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                if (response.isSuccessful) {
                    val profileData = response.body()?.data
                    profileData?.let {
                        updateProfileUI(it)
                        saveProfileToSession(it)
                    }
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                Log.e(TAG, "Error fetching profile", t)
            }
        })
    }

    private fun updateProfileUI(doctor: ProfileData) {
        tvName.text = doctor.fullName ?: "No Name"
        tvEmail.text = "Email: ${doctor.email ?: "No Email"}"
        tvPhone.text = "Phone Number: ${doctor.phone ?: "No Phone"}"
        tvSpecialty.text = doctor.specialty ?: "No Specialty"
        tvSpecialtyInfo.text = "Specialty: ${doctor.specialty ?: "Not Available"}"
        tvLicense.text = "License: ${doctor.licenseNumber ?: "Not Available"}"
        val clinicName = doctor.clinicName ?: "Varnish Dental Clinic"
        tvBio.text = "Clinic: $clinicName\n\nBio: ${doctor.bio ?: "No bio provided."}"

        if (!doctor.profileImage.isNullOrEmpty()) {
            val imageUrl = if (doctor.profileImage.startsWith("http")) doctor.profileImage else "${RetrofitClient.BASE_URL}${doctor.profileImage}"
            Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_user_profile)
                .error(R.drawable.ic_user_profile)
                .into(ivProfileImage)
        }
    }

    private fun saveProfileToSession(doctor: ProfileData) {
        val editor = sessionPrefs.edit()
        editor.putString("doctor_id", doctor.id)
        editor.putString("full_name", doctor.fullName)
        editor.putString("email", doctor.email)
        editor.putString("doctor_phone", doctor.phone)
        editor.putString("specialty", doctor.specialty)
        editor.putString("clinic_name", doctor.clinicName)
        editor.putString("medical_license", doctor.licenseNumber)
        editor.putString("bio", doctor.bio)
        editor.putString("profile_image", doctor.profileImage)
        editor.apply()
    }

    private fun setupButtons() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<View>(R.id.btnEditProfile).setOnClickListener {
            navigateToEditProfile()
        }

        findViewById<View>(R.id.btnEditProfileImage).setOnClickListener {
            navigateToEditProfile()
        }

        findViewById<View>(R.id.btnSignOut).setOnClickListener {
            signOut()
        }
    }

    private fun navigateToEditProfile() {
        val intent = Intent(this, EditProfileActivity::class.java)
        intent.putExtra("fullName", tvName.text.toString())
        intent.putExtra("email", tvEmail.text.toString())
        intent.putExtra("phone", tvPhone.text.toString())
        intent.putExtra("specialty", tvSpecialty.text.toString())
        intent.putExtra("clinicName", sessionPrefs.getString("clinic_name", ""))
        startActivity(intent)
    }

    private fun signOut() {
        val editor = sessionPrefs.edit()
        editor.clear()
        editor.apply()
        
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, DoctorLoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
