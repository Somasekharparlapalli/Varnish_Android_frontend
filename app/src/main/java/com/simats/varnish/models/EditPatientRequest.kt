package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class EditPatientRequest(
    val full_name: String,
    val age: Int,
    val gender: String,
    val phone_number: String,
    val medical_history: String?,
    val oral_hygiene_score: String
)
