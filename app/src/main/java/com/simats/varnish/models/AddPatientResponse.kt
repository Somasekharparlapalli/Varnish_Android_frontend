package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class AddPatientResponse(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("patient_id") val patientId: String? = null
)
