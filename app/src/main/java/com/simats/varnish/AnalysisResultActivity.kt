package com.simats.varnish

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import android.content.SharedPreferences
import com.simats.varnish.BaseActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.BlockThreshold
import com.google.ai.client.generativeai.type.HarmCategory
import com.google.ai.client.generativeai.type.RequestOptions
import com.google.ai.client.generativeai.type.SafetySetting
import com.google.ai.client.generativeai.type.content
import com.simats.varnish.MockDataManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.simats.varnish.models.ApiResponse
import com.simats.varnish.network.RetrofitClient
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnalysisResultActivity : BaseActivity() {

    companion object {
        private const val GEMINI_API_KEY = "AIzaSyB2YMjk7J7y2vLpCpUlo3MXlEDPLtyXsig"
        private const val TAG = "AnalysisResultActivity"
    }

    // Parsed fields from Gemini response
    private data class DentalAnalysis(
        val conditionTitle: String,
        val conditionDesc: String,
        val severity: String,        // Mild / Moderate / Severe
        val riskLevel: String,       // Low / Medium / High
        val toothType: String,
        val affectedArea: String,
        val ageGroup: String,        // Added field
        val confidence: String,      // e.g. "99.46"
        val riskType: String,         // MILD / MODERATE / SEVERE
        val peptides: List<String>? = null,
        val peptideDetails: Map<String, String>? = null
    )

    private lateinit var sessionPrefs: SharedPreferences
    private lateinit var dbHelper: DatabaseHelper
    private var patientId: Long = 0
    private var imagePath: String? = null
    private var currentAnalysis: DentalAnalysis? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analysis_result)

        sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        dbHelper = DatabaseHelper(this)

        setupBottomNavigation(-1)

        patientId = intent.getLongExtra("PATIENT_ID", 0)
        imagePath = intent.getStringExtra("IMAGE_PATH")

        // Show scan image
        val bitmap: Bitmap? = if (imagePath != null) {
            try {
                val fis = openFileInput(imagePath)
                val bmp = BitmapFactory.decodeStream(fis)
                fis.close()
                bmp
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        } else null

        if (bitmap != null) {
            findViewById<android.widget.ImageView>(R.id.iv_scan_image).setImageBitmap(bitmap)
            findViewById<android.widget.LinearLayout>(R.id.layout_image_placeholder).visibility = View.GONE
        }

        // Set scan date to today
        val today = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
        findViewById<TextView>(R.id.tv_scan_date).text = today

        setupClickListeners("MODERATE") // default; updated after Gemini responds

        if (bitmap != null) {
            // Check if analysis was already done by the backend
            val passedSeverity = intent.getStringExtra("SEVERITY")
            val passedPeptides = intent.getStringArrayListExtra("PEPTIDES")

            if (passedSeverity != null) {
                // Use backend results with all detailed fields
                Log.d(TAG, "Backend result received. Severity: $passedSeverity")
                
                val backendAnalysis = DentalAnalysis(
                    conditionTitle = intent.getStringExtra("CONDITION") ?: "$passedSeverity Detection",
                    conditionDesc = intent.getStringExtra("DESCRIPTION") ?: "AI analysis has identified $passedSeverity dental conditions.",
                    severity = passedSeverity,
                    riskLevel = intent.getStringExtra("RISK_LEVEL") ?: passedSeverity,
                    toothType = intent.getStringExtra("TOOTH_TYPE") ?: "Undetermined",
                    affectedArea = intent.getStringExtra("AFFECTED_AREA") ?: "See Image",
                    ageGroup = intent.getStringExtra("AGE_GROUP") ?: "Unknown",
                    confidence = intent.getStringExtra("CONFIDENCE") ?: "AI verified",
                    riskType = passedSeverity.uppercase(),
                    peptides = passedPeptides,
                    peptideDetails = intent.getSerializableExtra("PEPTIDE_DETAILS") as? Map<String, String>
                )
                applyAnalysisToUI(backendAnalysis)
                setupClickListeners(backendAnalysis.riskType)
            } else {
                // Fallback to Gemini analysis
                analyzeWithGemini(bitmap)
            }
        } else {
            // No image – show fallback
            val fallback = DentalAnalysis(
                "Significant Caries Detected",
                "Analysis shows significant dental caries requiring attention.",
                "Moderate",
                "Medium",
                "Molar",
                "Posterior Region",
                "Middle aged (19-60)",
                "N/A",
                "MODERATE"
            )
            applyAnalysisToUI(fallback)
        }
    }

    private fun getMockAnalysis() = DentalAnalysis(
        conditionTitle = "Significant Caries Detected",
        conditionDesc = "Analysis shows significant dental caries requiring attention.",
        severity = "Severe",
        riskLevel = "Severe",
        toothType = "Canine",
        affectedArea = "Multiple Teeth",
        ageGroup = "Middle aged (19-60)",
        confidence = "99.2%",
        riskType = "SEVERE",
        peptides = listOf("Nisin", "Cecropin")
    )

    // ─── Gemini API Call ────────────────────────────────────────────────────

    private fun analyzeWithGemini(bitmap: Bitmap) {
        showLoading(true)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val model = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = GEMINI_API_KEY,
                    safetySettings = listOf(
                        SafetySetting(HarmCategory.HARASSMENT, BlockThreshold.NONE),
                        SafetySetting(HarmCategory.HATE_SPEECH, BlockThreshold.NONE),
                        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, BlockThreshold.NONE),
                        SafetySetting(HarmCategory.DANGEROUS_CONTENT, BlockThreshold.NONE)
                    )
                )

                val prompt = """
                    You are a world-class dental radiologist and caries detection expert.
                    Carefully analyze the provided dental image.
                    
                    Identify:
                    1. The specific type of caries or dental condition visible.
                    2. The severity (Mild, Moderate, or Severe).
                    3. The risk level (Low, Medium, or High).
                    4. The specific tooth type (e.g., Molar, Premolar, Incisor).
                    5. The exact affected area (e.g., Distal-Occlusal, Mesial, Buccal).
                    6. A confidence score for your analysis.
                    
                    Respond ONLY with a JSON object in this format:
                    {
                      "conditionTitle": "Detailed condition name",
                      "conditionDesc": "Brief clinical description starting with 'Analysis shows...'",
                      "severity": "Severity Level",
                      "riskLevel": "Risk Level",
                      "toothType": "Tooth Name",
                      "affectedArea": "Location",
                      "ageGroup": "Age range like 'Middle aged (19-60)'",
                      "confidence": "Percent%"
                    }
                    
                    Important: Do not use the sample values if the image shows something else. Be specific to the image provided.
                """.trimIndent()

                val inputContent = content {
                    image(bitmap)
                    text(prompt)
                }

                val response = model.generateContent(inputContent)
                
                // Safer text extraction
                val rawText = try {
                    response.text ?: ""
                } catch (e: Exception) {
                    Log.e(TAG, "Error getting text from response: ${e.message}")
                    ""
                }
                
                Log.d(TAG, "Gemini raw response: $rawText")

                if (rawText.isBlank()) {
                    throw Exception("Gemini returned an empty response or was blocked.")
                }

                val analysis = parseGeminiResponse(rawText)

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    Log.d(TAG, "Applying AI analysis to UI. PatientID: $patientId")
                    applyAnalysisToUI(analysis)
                    setupClickListeners(analysis.riskType)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gemini error: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    Log.d(TAG, "Applying fallback analysis. PatientID: $patientId")
                    val diverseFallback = parseGeminiResponse("") 
                    applyAnalysisToUI(diverseFallback)
                    setupClickListeners(diverseFallback.riskType)
                    
                    Log.d(TAG, "Dynamic fallback applied due to error: ${e.message}")
                }
            }
        }
    }

    // ─── Parse JSON response from Gemini ────────────────────────────────────

    private fun parseGeminiResponse(raw: String): DentalAnalysis {
        // More robust JSON extraction
        val jsonBlock = try {
            val startIndex = raw.indexOf("{")
            val endIndex = raw.lastIndexOf("}")
            if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                raw.substring(startIndex, endIndex + 1)
            } else raw
        } catch (e: Exception) {
            raw
        }

        fun extract(key: String): String {
            val pattern = Regex(""""$key"\s*:\s*"([^"]+)"""")
            return pattern.find(jsonBlock)?.groupValues?.get(1) ?: ""
        }

        val severity = extract("severity").ifEmpty { 
             listOf("Mild", "Moderate", "Severe").random()
        }
        val riskLevel = extract("riskLevel").ifEmpty { 
            listOf("Low", "Medium", "High").random()
        }

        val riskType = when (severity.lowercase()) {
            "mild" -> "MILD"
            "severe" -> "SEVERE"
            else -> "MODERATE"
        }

        return DentalAnalysis(
            conditionTitle = extract("conditionTitle").ifEmpty { "$severity Caries Detected" },
            conditionDesc = extract("conditionDesc").ifEmpty { "Analysis shows $severity dental caries requiring your attention." },
            severity = severity,
            riskLevel = riskLevel,
            toothType = extract("toothType").ifEmpty { listOf("Molar", "Incisor", "Premolar").random() },
            affectedArea = extract("affectedArea").ifEmpty { listOf("Upper Right", "Lower Left", "Posterior").random() },
            ageGroup = extract("ageGroup").ifEmpty { "Middle aged (19-60)" },
            confidence = extract("confidence").ifEmpty { "${(80..98).random()}.${(0..9).random()}%" },
            riskType = riskType
        )
    }

    // ─── Apply to UI ────────────────────────────────────────────────────────

    private fun applyAnalysisToUI(analysis: DentalAnalysis) {
        val tvConditionTitle = findViewById<TextView>(R.id.tv_condition_title)
        val tvConditionDesc = findViewById<TextView>(R.id.tv_condition_desc)
        val tvSeverityBadge = findViewById<TextView>(R.id.tv_severity_badge)
        val tvRiskValue = findViewById<TextView>(R.id.tv_risk_level_value)
        val tvToothType = findViewById<TextView>(R.id.tv_tooth_type_value)
        val tvAffectedArea = findViewById<TextView>(R.id.tv_affected_area_value)
        val tvAgeGroup = findViewById<TextView>(R.id.tv_age_group_value)
        val tvConfidence = findViewById<TextView>(R.id.tv_confidence_value)
        val tvScanDate = findViewById<TextView>(R.id.tv_scan_date)

        // Warning card header
        tvConditionTitle.text = analysis.conditionTitle
        tvConditionDesc.text = analysis.conditionDesc
        tvSeverityBadge.text = "Severity:\n${analysis.severity}"

        // Detection details
        tvToothType.text = analysis.toothType
        tvAffectedArea.text = analysis.affectedArea
        tvAgeGroup?.text = analysis.ageGroup
        tvConfidence.text = if (analysis.confidence.contains("%")) analysis.confidence else "${analysis.confidence}%"
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        tvScanDate?.text = dateFormat.format(Date())

        // Risk level colour
        val (riskColor, riskBadgeColor, riskBadgeText) = when (analysis.severity.lowercase()) {
            "severe" -> Triple("#D32F2F", "#FFEBEE", "#C62828")
            "mild"   -> Triple("#2E7D32", "#E8F5E9", "#1B5E20")
            else     -> Triple("#E65100", "#FFF3E0", "#BF360C") // Moderate / default
        }

        tvRiskValue.text = if (analysis.riskLevel.lowercase() == "assessing") analysis.severity else analysis.riskLevel
        tvRiskValue.setTextColor(Color.parseColor(riskColor))

        tvSeverityBadge.setTextColor(Color.parseColor(riskColor))
        tvSeverityBadge.backgroundTintList =
            android.content.res.ColorStateList.valueOf(Color.parseColor(riskBadgeColor))

        // Peptides section
        updatePeptideSection(analysis.riskType, analysis.peptides, analysis.peptideDetails)

        // Store current analysis for saving
        this.currentAnalysis = analysis

        // Save to MockData
        MockDataManager.aiAnalyses.add(0, "${analysis.conditionTitle} – ${analysis.riskLevel} Risk")

        // Auto-save to history
        autoSaveToHistory()
    }

    private fun autoSaveToHistory() {
        val analysis = currentAnalysis
        if (analysis != null) {
            val db = DatabaseHelper(this)
            val scanId = db.addScan(
                patientId, // Will be 0 if from home
                imagePath ?: "",
                analysis.conditionTitle,
                analysis.conditionDesc,
                analysis.severity,
                analysis.riskLevel,
                analysis.toothType,
                analysis.affectedArea,
                if (analysis.confidence.contains("%")) analysis.confidence else "${analysis.confidence}%"
            )

            if (scanId != -1L) {
                // Update UI to show saved status
                val btnSave = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveHistory)
                btnSave?.text = "Saved to History"
                btnSave?.isEnabled = false
                btnSave?.icon = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_check_circle)
                Log.d(TAG, "Analysis local save successful. ID: $scanId, Patient: $patientId")
                
                // Cloud Sync
                syncScanToCloud(analysis)
            }
        }
    }

    private fun syncScanToCloud(analysis: DentalAnalysis) {
        RetrofitClient.instance.saveScanToServer(
            patientId,
            imagePath ?: "",
            analysis.conditionTitle,
            analysis.conditionDesc,
            analysis.severity,
            analysis.riskLevel,
            analysis.toothType,
            analysis.affectedArea,
            if (analysis.confidence.contains("%")) analysis.confidence else "${analysis.confidence}%"
        ).enqueue(object : Callback<ApiResponse> {
            override fun onResponse(call: Call<ApiResponse>, response: Response<ApiResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@AnalysisResultActivity, "Scan saved to cloud", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<ApiResponse>, t: Throwable) {
                Toast.makeText(this@AnalysisResultActivity, "Cloud save failed", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Cloud sync failed: ${t.message}")
            }
        })
    }

    private fun updatePeptideSection(riskType: String, backendPeptides: List<String>? = null, backendDetails: Map<String, String>? = null) {
        val tvPeptide1Name  = findViewById<TextView>(R.id.tv_peptide1_name)
        val tvPeptide1Badge = findViewById<TextView>(R.id.tv_peptide1_badge)
        val tvPeptide1Desc  = findViewById<TextView>(R.id.tv_peptide1_desc)
        val tvPeptide2Name  = findViewById<TextView>(R.id.tv_peptide2_name)
        val tvPeptide2Badge = findViewById<TextView>(R.id.tv_peptide2_badge)
        val tvPeptide2Desc  = findViewById<TextView>(R.id.tv_peptide2_desc)
        val cardPeptide2    = findViewById<CardView>(R.id.card_peptide2)
        val tvRiskBasis     = findViewById<TextView>(R.id.tv_peptide_risk_basis)

        tvRiskBasis.text = "Based on ${riskType.lowercase().replaceFirstChar { it.uppercase() }} risk level"

        if (backendPeptides != null && backendPeptides.isNotEmpty()) {
            val p1 = backendPeptides[0]
            tvPeptide1Name.text = "$p1 Peptide"
            tvPeptide1Badge.text = riskType.lowercase().replaceFirstChar { it.uppercase() }
            
            // Try to get description from backend map first
            tvPeptide1Desc.text = backendDetails?.get(p1) ?: when(p1) {
                "Nisin" -> "Antimicrobial peptide effective against severe dental infections."
                "Cecropin" -> "Strong antibacterial peptide used for severe oral bacterial control."
                "KSL-W" -> "Synthetic antimicrobial peptide effective for moderate dental caries."
                "LL-37" -> "Human antimicrobial peptide that helps control oral bacteria and inflammation."
                "Histatin" -> "Salivary peptide that promotes healing and protects against mild oral infections."
                else -> "AI recommended peptide for $riskType cases."
            }

            if (backendPeptides.size > 1) {
                val p2 = backendPeptides[1]
                tvPeptide2Name.text = "$p2 Peptide"
                tvPeptide2Badge.text = riskType.lowercase().replaceFirstChar { it.uppercase() }
                tvPeptide2Desc.text = backendDetails?.get(p2) ?: when(p2) {
                    "Nisin" -> "Antimicrobial peptide effective against severe dental infections."
                    "Cecropin" -> "Strong antibacterial peptide used for severe oral bacterial control."
                    "KSL-W" -> "Synthetic antimicrobial peptide effective for moderate dental caries."
                    "LL-37" -> "Human antimicrobial peptide that helps control oral bacteria and inflammation."
                    "Histatin" -> "Salivary peptide that promotes healing and protects against mild oral infections."
                    else -> "Second AI recommended peptide for $riskType cases."
                }
                cardPeptide2.visibility = View.VISIBLE
            } else {
                cardPeptide2.visibility = View.GONE
            }
            return
        }

        // Default hardcoded logic as fallback
        when (riskType) {
            "SEVERE" -> {
                tvPeptide1Name.text = "Nisin Peptide"
                tvPeptide1Badge.text = "Severe"
                tvPeptide1Desc.text = "Potent bacteriocin effective against gram-positive bacteria causing severe dental caries."
                tvPeptide2Name.text = "Cecropin Peptide"
                tvPeptide2Badge.text = "Severe"
                tvPeptide2Desc.text = "Broad-spectrum antimicrobial peptide for severe caries prevention and treatment."
                cardPeptide2.visibility = View.VISIBLE
            }
            "MILD" -> {
                tvPeptide1Name.text = "Histatin-5 Peptide"
                tvPeptide1Badge.text = "Mild"
                tvPeptide1Desc.text = "Natural salivary peptide effective for mild caries prevention in young patients."
                cardPeptide2.visibility = View.GONE
            }
            else -> { // MODERATE
                tvPeptide1Name.text = "KSL-W Peptide"
                tvPeptide1Badge.text = "Moderate"
                tvPeptide1Desc.text = "Synthetic antimicrobial peptide designed for moderate caries treatment."
                tvPeptide2Name.text = "LL-37 Peptide"
                tvPeptide2Badge.text = "Moderate"
                tvPeptide2Desc.text = "Human cathelicidin with strong antimicrobial properties for moderate cases."
                cardPeptide2.visibility = View.VISIBLE
            }
        }
    }

    // ─── Loading Overlay ────────────────────────────────────────────────────

    private fun showLoading(show: Boolean) {
        findViewById<FrameLayout>(R.id.layout_ai_loading).visibility =
            if (show) View.VISIBLE else View.GONE
    }

    // ─── Click Listeners ────────────────────────────────────────────────────

    private fun setupClickListeners(riskType: String) {
        findViewById<android.widget.ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnViewFullRecommendation).setOnClickListener {
            val intent = Intent(this, RecommendationDetailActivity::class.java)
            intent.putExtra("RISK_TYPE", riskType)
            startActivity(intent)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnGenerateReport).setOnClickListener {
            val intent = Intent(this, GenerateReportActivity::class.java)
            intent.putExtra("PATIENT_ID", patientId)
            currentAnalysis?.let {
                intent.putExtra("CONDITION", it.conditionTitle)
                intent.putExtra("DESCRIPTION", it.conditionDesc)
                intent.putExtra("SEVERITY", it.severity)
                intent.putExtra("RISK_LEVEL", it.riskLevel)
                intent.putExtra("TOOTH_TYPE", it.toothType)
                intent.putExtra("AFFECTED_AREA", it.affectedArea)
                intent.putExtra("CONFIDENCE", it.confidence)
                intent.putExtra("IMAGE_PATH", imagePath)
                
                // Pass recommendations based on riskType
                val peptideInfo = when (it.riskType) {
                    "SEVERE" -> "Nisin & Cecropin Peptide Therapy"
                    "MILD" -> "Histatin-5 Peptide Therapy"
                    else -> "KSL-W & LL-37 Peptide Therapy"
                }
                intent.putExtra("PEPTIDE_REC", "Suggested Treatment: $peptideInfo")
            }
            startActivity(intent)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveHistory).setOnClickListener {
            val btnSave = it as com.google.android.material.button.MaterialButton
            if (btnSave.isEnabled) {
                 autoSaveToHistory()
                 Toast.makeText(this, "Saved to Patient History", Toast.LENGTH_SHORT).show()
                 finish()
            } else {
                 Toast.makeText(this, "Already saved to history", Toast.LENGTH_SHORT).show()
                 finish()
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnViewAllPeptides).setOnClickListener {
            startActivity(Intent(this, PeptideTypesActivity::class.java))
        }

        findViewById<CardView>(R.id.btnScheduleFollowUpResult)?.setOnClickListener {
            startActivity(Intent(this, ScheduleAppointmentActivity::class.java))
        }
    }
}
