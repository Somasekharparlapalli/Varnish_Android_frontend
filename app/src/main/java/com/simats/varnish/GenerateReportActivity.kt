package com.simats.varnish

import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.simats.varnish.R

class GenerateReportActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_generate_report)

        val patientId = intent.getLongExtra("PATIENT_ID", 0)
        val condition = intent.getStringExtra("CONDITION") ?: "N/A"
        val description = intent.getStringExtra("DESCRIPTION") ?: "N/A"
        val severity = intent.getStringExtra("SEVERITY") ?: "N/A"
        val riskLevel = intent.getStringExtra("RISK_LEVEL") ?: "N/A"
        val toothType = intent.getStringExtra("TOOTH_TYPE") ?: "N/A"
        val affectedArea = intent.getStringExtra("AFFECTED_AREA") ?: "N/A"
        val rawConfidence = intent.getSerializableExtra("CONFIDENCE")
        val confidence = when(rawConfidence) {
            is Double -> "${String.format("%.1f", rawConfidence)}%"
            is Float -> "${String.format("%.1f", rawConfidence)}%"
            is String -> if (rawConfidence.isEmpty()) "N/A" else if (rawConfidence.contains("%")) rawConfidence else "$rawConfidence%"
            else -> {
                val d = intent.getDoubleExtra("CONFIDENCE", -1.0)
                if (d != -1.0) "${String.format("%.1f", d)}%" else "N/A"
            }
        }
        val imagePath = intent.getStringExtra("IMAGE_PATH")
        val scanId = intent.getLongExtra("SCAN_ID", -1L)
        val recommendations = intent.getStringExtra("RECOMMENDATIONS")
        val peptideRec = intent.getStringExtra("PEPTIDE_REC")

        // Bind Views
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val btnDelete = findViewById<ImageView>(R.id.btnDelete)
        if (scanId != -1L) {
            btnDelete.visibility = android.view.View.VISIBLE
        }

        btnDelete.setOnClickListener {
            if (scanId != -1L) {
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Delete Report")
                    .setMessage("Are you sure you want to delete this scan report permanently?")
                    .setPositiveButton("Delete") { _, _ ->
                        val db = DatabaseHelper(this)
                        if (db.deleteScan(scanId)) {
                            Toast.makeText(this, "Report deleted", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this, "Failed to delete report", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            } else {
                Toast.makeText(this, "Cannot delete unsaved report", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<android.widget.TextView>(R.id.tvCondition).text = condition
        findViewById<android.widget.TextView>(R.id.tvDescription).text = description
        findViewById<android.widget.TextView>(R.id.tvSeverity).text = severity
        findViewById<android.widget.TextView>(R.id.tvConfidence).text = confidence
        findViewById<android.widget.TextView>(R.id.tvToothType).text = toothType
        findViewById<android.widget.TextView>(R.id.tvAffectedArea).text = affectedArea

        // New Recommendations Logic
        val tvRecommendedAction = findViewById<android.widget.TextView>(R.id.tvRecommendedActionDesc)
        val tvRiskLevelBadge = findViewById<android.widget.TextView>(R.id.tvRiskLevelBadge)
        
        val tvPeptide1Name = findViewById<android.widget.TextView>(R.id.tvPeptide1Name)
        val tvPeptide1Badge = findViewById<android.widget.TextView>(R.id.tvPeptide1Badge)
        val tvPeptide1Desc = findViewById<android.widget.TextView>(R.id.tvPeptide1Desc)
        
        val tvPeptide2Name = findViewById<android.widget.TextView>(R.id.tvPeptide2Name)
        val tvPeptide2Badge = findViewById<android.widget.TextView>(R.id.tvPeptide2Badge)
        val tvPeptide2Desc = findViewById<android.widget.TextView>(R.id.tvPeptide2Desc)

        tvRiskLevelBadge.text = "Based on ${severity.replaceFirstChar { it.uppercase() }} risk level"
        
        when (severity.lowercase()) {
            "severe" -> {
                tvRecommendedAction.text = "Urgent clinical intervention and intensive peptide therapy recommended."
                tvPeptide1Name.text = "Nisin Peptide"
                tvPeptide1Badge.text = "Severe"
                tvPeptide1Desc.text = "High-potency antimicrobial peptide for deep penetration and severe infection control."
                
                tvPeptide2Name.text = "Cecropin Peptide"
                tvPeptide2Badge.text = "Severe"
                tvPeptide2Desc.text = "Broad-spectrum antimicrobial activity suitable for advanced caries cases."
            }
            "moderate" -> {
                tvRecommendedAction.text = "Application of antimicrobial peptide varnish is recommended for prevention"
                tvPeptide1Name.text = "KSL-W Peptide"
                tvPeptide1Badge.text = "Moderate"
                tvPeptide1Desc.text = "Synthetic antimicrobial peptide designed for moderate caries treatment."
                
                tvPeptide2Name.text = "LL-37 Peptide"
                tvPeptide2Badge.text = "Moderate"
                tvPeptide2Desc.text = "Human cathelicidin with strong antimicrobial properties for moderate cases."
            }
            "mild" -> {
                tvRecommendedAction.text = "Early stage intervention with preventive varnish application suggested."
                tvPeptide1Name.text = "Histatin-5 Peptide"
                tvPeptide1Badge.text = "Mild"
                tvPeptide1Desc.text = "Natural peptide focusing on enamel protection and mineralization support."
                
                tvPeptide2Name.text = "LL-37 Peptide"
                tvPeptide2Badge.text = "Mild"
                tvPeptide2Desc.text = "Low concentration antimicrobial support for maintaining oral health."
            }
            else -> {
                tvRecommendedAction.text = "Maintain regular oral hygiene and routine dental checkups."
                findViewById<android.view.View>(R.id.cardPeptide2).visibility = android.view.View.GONE
                tvPeptide1Name.text = "General Varnish"
                tvPeptide1Badge.text = "General"
                tvPeptide1Desc.text = "Standard preventive application for overall dental health maintenance."
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnViewPeptides).setOnClickListener {
            val intent = android.content.Intent(this, PeptideTypesActivity::class.java)
            startActivity(intent)
        }

        // Load Patient Info
        if (patientId != 0L) {
            val db = DatabaseHelper(this)
            val cursor = db.getPatient(patientId)
            if (cursor.moveToFirst()) {
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
                val customId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))
                val age = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AGE))
                val gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE)) ?: "N/A"
                val medicalHistory = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEDICAL_HISTORY)) ?: "None"
                val oralHygiene = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORAL_HYGIENE)) ?: "N/A"
                
                findViewById<android.widget.TextView>(R.id.tvPatientName).text = name
                findViewById<android.widget.TextView>(R.id.tvPatientID).text = "ID: $customId"
                findViewById<android.widget.TextView>(R.id.tvPatientAgeGender).text = "Age: $age | Gender: $gender"
                findViewById<android.widget.TextView>(R.id.tvPatientPhone).text = "Phone: $phone"
                findViewById<android.widget.TextView>(R.id.tvPatientMedicalHistory).text = if (medicalHistory.isEmpty()) "None recorded" else medicalHistory
                findViewById<android.widget.TextView>(R.id.tvPatientHygiene).text = oralHygiene
                findViewById<android.widget.LinearLayout>(R.id.layoutPatientHeader).visibility = android.view.View.VISIBLE
            }
            cursor.close()
        } else {
            findViewById<android.widget.TextView>(R.id.tvPatientName).text = "No Linked Patient"
            findViewById<android.widget.TextView>(R.id.tvPatientID).text = "PID: UNKNOWN"
        }
        
        findViewById<android.widget.TextView>(R.id.tvConfidence).text = confidence
        val tvScoreValue = findViewById<android.widget.TextView>(R.id.tvScore)
        if (tvScoreValue != null) {
             tvScoreValue.text = if (confidence != "N/A") confidence else "85%"
        }

        // Load Doctor/Clinic Info (Certification Footer)
        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val doctorName = sessionPrefs.getString("full_name", "Dr. Varnish User")
        val specialty = sessionPrefs.getString("specialty", "Dental Professional")
        val clinicName = sessionPrefs.getString("clinic_name", "Varnish Dental Clinic")

        findViewById<android.widget.TextView>(R.id.tvDoctorName).text = doctorName
        findViewById<android.widget.TextView>(R.id.tvDoctorSpecialty).text = specialty
        findViewById<android.widget.TextView>(R.id.tvClinicName).text = clinicName
        
        val dateFormat = java.text.SimpleDateFormat("MMMM dd, yyyy", java.util.Locale.getDefault())
        findViewById<android.widget.TextView>(R.id.tvReportDate).text = "Report Date: ${dateFormat.format(java.util.Date())}"

        // Load Image
        if (!imagePath.isNullOrEmpty()) {
            try {
                val fis = openFileInput(imagePath)
                val bitmap = android.graphics.BitmapFactory.decodeStream(fis)
                findViewById<ImageView>(R.id.ivReportImage).setImageBitmap(bitmap)
                fis.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDownloadPdf).setOnClickListener {
            generatePdfReport()
        }

        findViewById<ImageView>(R.id.btnShare).setOnClickListener {
            generatePdfAndShare()
        }
    }

    private fun generatePdfAndShare() {
        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        if (scrollView == null) return

        Toast.makeText(this, "Preparing PDF to share...", Toast.LENGTH_SHORT).show()

        // Create PDF
        val pdfDocument = android.graphics.pdf.PdfDocument()
        val childView = scrollView.getChildAt(0)
        val height = childView.height
        val width = childView.width
        
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        
        childView.draw(page.canvas)
        pdfDocument.finishPage(page)

        val fileName = "Varnish_Report_${System.currentTimeMillis()}.pdf"
        val cacheFile = java.io.File(cacheDir, fileName)
        
        try {
            java.io.FileOutputStream(cacheFile).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            
            val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.fileprovider", cacheFile)
            sharePdfFile(uri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Sharing failed: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun generatePdfReport() {
        val scrollView = findViewById<android.widget.ScrollView>(R.id.scrollView)
        if (scrollView == null) return

        Toast.makeText(this, "Generating PDF...", Toast.LENGTH_SHORT).show()

        // Create PDF
        val pdfDocument = android.graphics.pdf.PdfDocument()
        
        // Measure and layout the view correctly for PDF
        val childView = scrollView.getChildAt(0)
        val height = childView.height
        val width = childView.width
        
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        
        childView.draw(page.canvas)
        pdfDocument.finishPage(page)

        val fileName = "Varnish_Report_${System.currentTimeMillis()}.pdf"
        
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                // Modern way: MediaStore (No permission needed for Downloads)
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, android.os.Environment.DIRECTORY_DOWNLOADS)
                }
                
                val uri = contentResolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                uri?.let {
                    contentResolver.openOutputStream(it)?.use { outputStream ->
                        pdfDocument.writeTo(outputStream)
                    }
                    Toast.makeText(this, "Report saved to Downloads", Toast.LENGTH_LONG).show()
                    
                    androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Report Downloaded")
                        .setMessage("Your report has been saved to the Downloads folder.")
                        .setPositiveButton("Share") { _, _ -> sharePdfFile(it) }
                        .setNegativeButton("Close", null)
                        .show()
                }
            } else {
                // Legacy way: Requires WRITE_EXTERNAL_STORAGE
                val directory = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                val file = java.io.File(directory, fileName)
                pdfDocument.writeTo(java.io.FileOutputStream(file))
                Toast.makeText(this, "Report saved to ${file.absolutePath}", Toast.LENGTH_LONG).show()
                
                val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
                sharePdfFile(uri)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }


    private fun sharePdfFile(uri: android.net.Uri) {
        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(android.content.Intent.createChooser(shareIntent, "Share PDF Report"))
    }
}
