package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class ScanListResponse(
    val status: Boolean = false,
    val count: Int = 0,
    val data: List<ScanModelRemote> = listOf()
)

data class ScanModelRemote(
    val id: Long = 0,
    @SerializedName("patient_id") val patientId: String = "",
    @SerializedName("image_path") val imagePath: String = "",
    @SerializedName("condition_type") val conditionType: String = "",
    @SerializedName("severity") val severity: String = "",
    @SerializedName("risk") val risk: String = "",
    @SerializedName("tooth_type") val toothType: String = "",
    @SerializedName("recommendation") val recommendation: String = "",
    @SerializedName("confidence") val confidence: String = "0.0%",
    @SerializedName("affected_area") val affectedArea: String = "",
    @SerializedName("scan_date") val scanDate: String = ""
)
