package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class PatientResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("data") val data: List<Patient>
)

data class Patient(
    @SerializedName("id") val id: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("age") val age: Int,
    @SerializedName("gender") val gender: String,
    @SerializedName("phone_number") val phone: String,
    @SerializedName("oral_hygiene_score") val oralHygieneScore: String?,
    // Keeping other fields as nullable/optional to avoid breaking other parts if backend sends them or if app uses them locally
    @SerializedName("medical_history") val medicalHistory: String? = null,
    @SerializedName("status") val status: String? = "Active",
    @SerializedName("created_at") val dateAdded: String? = null
)
