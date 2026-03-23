package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class ScanResponse(
    @SerializedName("scan_id")
    val scanId: Long? = 0,

    @SerializedName("Age Group")
    val ageGroup: String?,
    
    @SerializedName("Risk Level")
    val riskLevel: String?,
    
    @SerializedName("Tooth Type")
    val toothType: String?,
    
    @SerializedName("Affected Area")
    val affectedArea: String?,
    
    @SerializedName("Confidence")
    val confidence: String?,
    
    @SerializedName("Scan Date")
    val scanDate: String?,
    
    @SerializedName("Recommended Peptides")
    val recommendedPeptides: List<String>?,
    
    @SerializedName("condition_title")
    val conditionTitle: String? = "Caries Detection",
    
    @SerializedName("condition_description")
    val conditionDesc: String? = "Analysis shows signs of dental caries activity.",
    
    @SerializedName("peptide_details")
    val peptideDetails: Map<String, String>? = null
)

// Restored ScanResult class for database and history compatibility
data class ScanResult(
    val id: Long = 0,
    val patientId: Long = 0,
    val imagePath: String = "",
    val remoteScanId: Long = 0,
    
    @SerializedName("condition_title")
    val conditionTitle: String = "",
    
    @SerializedName("condition_description")
    val conditionDesc: String = "",
    
    @SerializedName("severity")
    val severity: String = "",
    
    @SerializedName("risk_level")
    val riskLevel: String = "",
    
    @SerializedName("tooth_type")
    val toothType: String = "",
    
    @SerializedName("affected_area")
    val affectedArea: String = "",
    
    @SerializedName("confidence")
    val confidence: Double = 0.0,
    
    @SerializedName("scan_date")
    val scanDate: String = "",
    
    @SerializedName("age_group")
    val ageGroup: String = "Adult"
)