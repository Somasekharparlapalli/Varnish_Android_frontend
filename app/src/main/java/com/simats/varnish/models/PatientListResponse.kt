package com.simats.varnish.models

data class PatientListResponse(
    val status: Boolean,
    val count: Int,
    val data: List<PatientResponseItem>,
    val message: String? = null
)

data class PatientResponseItem(
    val id: String,
    val full_name: String?,
    val age: Int?,
    val gender: String?,
    val phone_number: String?,
    val medical_history: String?,
    val oral_hygiene_score: String?,
    val status: String?,
    val dateAdded: String?
)
