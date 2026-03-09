
package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    val status: Boolean,
    val message: String,
    val data: ProfileData?
)

data class ProfileData(
    @SerializedName("id") val id: String?,
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("phone_number") val phone: String?,
    @SerializedName("license_number") val licenseNumber: String?,
    @SerializedName("specialty") val specialty: String?,
    @SerializedName("clinic_name") val clinicName: String?,
    @SerializedName("profile_image") val profileImage: String?,
    @SerializedName("bio") val bio: String?,
    @SerializedName("created_at") val createdAt: String?
)
