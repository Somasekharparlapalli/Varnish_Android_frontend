package com.simats.varnish.models

data class ScanHistoryItem(

    val id: Long,

    val conditionTitle: String,

    val severity: String,

    val confidence: String,

    val scanDate: String,

    val imagePath: String
)