package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class LoginResponse(
    val status: Boolean,
    val message: String,
    @SerializedName("data") val data: DoctorData?
)

data class DoctorData(
    @SerializedName("id") val doctorId: String,
    @SerializedName("full_name") val fullName: String,
    val email: String,
    val specialty: String,
    @SerializedName("clinic_name") val clinicName: String?,
    @SerializedName("profile_image") val profileImage: String?
)
