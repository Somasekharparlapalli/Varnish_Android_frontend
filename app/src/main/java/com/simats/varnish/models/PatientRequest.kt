package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class PatientRequest(
    @SerializedName("patient_id") val patientId: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("age") val age: Int,
    @SerializedName("gender") val gender: String,
    @SerializedName("phone_number") val phone_number: String,
    @SerializedName("medical_history") val medicalHistory: String?,
    @SerializedName("oral_hygiene_score") val oralHygieneScore: String,
    @SerializedName("doctor_id") val doctorId: String
)
