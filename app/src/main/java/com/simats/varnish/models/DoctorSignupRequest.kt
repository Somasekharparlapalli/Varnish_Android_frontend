package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class DoctorSignupRequest(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("medicalLicenseNumber") val medicalLicenseNumber: String,
    @SerializedName("specialty") val specialty: String,
    @SerializedName("clinicName") val clinicName: String,
    @SerializedName("password") val password: String,
    @SerializedName("confirmPassword") val confirmPassword: String
)
