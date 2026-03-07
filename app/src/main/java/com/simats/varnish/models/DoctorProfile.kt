package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class DoctorProfile(
    @SerializedName("id") val id: Int,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("licenseNumber") val licenseNumber: String,
    @SerializedName("specialty") val specialty: String,
    @SerializedName("profileImage") val profileImage: String?,
    @SerializedName("bio") val bio: String?
)
