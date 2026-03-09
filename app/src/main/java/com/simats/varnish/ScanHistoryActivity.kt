package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.simats.varnish.models.ScanHistoryItem
import com.simats.varnish.models.ScanResult
import com.simats.varnish.adapters.ScanHistoryAdapter
import com.simats.varnish.DatabaseHelper


class ScanHistoryActivity : BaseActivity() {

    private var patientId: Long = 0
    private var allScans: List<ScanResult> = listOf()
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var scanAdapter: ScanHistoryAdapter
    private lateinit var btnDelete: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scan_history)

        setupBottomNavigation(R.id.nav_reports)

        patientId = intent.getLongExtra("PATIENT_ID", 0)

        btnDelete = findViewById(R.id.btnDelete)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            if (::scanAdapter.isInitialized && scanAdapter.getSelectedIds().isNotEmpty()) {
                exitSelection()
            } else {
                onBackPressed()
            }
        }

        btnDelete.setOnClickListener {
            deleteSelectedScans()
        }

        findViewById<FloatingActionButton>(R.id.fabChat).setOnClickListener {
            Toast.makeText(this, "AI Chat Assistant", Toast.LENGTH_SHORT).show()
        }

        loadScanHistory()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        // AI Banner / Recent AI Analyses
        findViewById<android.view.View>(R.id.cardAiBanner)?.setOnClickListener {
            filterList(allScans)
        }

        // Stats Cards
        findViewById<android.view.View>(R.id.cardTotal).setOnClickListener { 
            filterList(allScans)
        }
        findViewById<android.view.View>(R.id.cardSevere).setOnClickListener { filterBySeverity("severe") }
        findViewById<android.view.View>(R.id.cardModerate).setOnClickListener { filterBySeverity("moderate") }
        findViewById<android.view.View>(R.id.cardMild).setOnClickListener { filterBySeverity("mild") }

        // View All Scans Button
        findViewById<android.view.View>(R.id.tvViewAllScans).setOnClickListener { 
            loadScanHistory()
        }

        findViewById<android.view.View>(R.id.btnDownloadReports).setOnClickListener {
            if (allScans.isEmpty()) {
                Toast.makeText(this, "No reports to download", Toast.LENGTH_SHORT).show()
            } else {
                generateBatchPdf(allScans)
            }
        }

        findViewById<android.view.View>(R.id.btnViewDownloaded).setOnClickListener {
            startActivity(Intent(this, DownloadedReportsActivity::class.java))
        }
    }

    private fun loadScanHistory() {

        val db = DatabaseHelper(this)

        val cursor = if (patientId != 0L) {
            db.getScansForPatient(patientId)
        } else {
            db.getAllScans()
        }

        val scans = mutableListOf<ScanResult>()

        if (cursor.moveToFirst()) {
            do {

                scans.add(
                    ScanResult(
                        cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCAN_ID)),
                        cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCAN_PATIENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_IMAGE_PATH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONDITION_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONDITION_DESC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SEVERITY)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_RISK_LEVEL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOOTH_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AFFECTED_AREA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CONFIDENCE)).replace("%", "").toDoubleOrNull() ?: 0.0,
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_SCAN_DATE))
                    )
                )

            } while (cursor.moveToNext())
        }

        cursor.close()

        allScans = scans

        updateStats()

        val autoFilter = intent.getStringExtra("FILTER_SEVERITY")
        if (autoFilter != null) {
            val filtered = scans.filter { it.severity.lowercase() == autoFilter.lowercase() }
            setupRecyclerView(filtered)
        } else {
            setupRecyclerView(allScans)
        }
    }

    private fun updateStats() {

        val mildCount = allScans.count { it.severity.lowercase() == "mild" }
        val moderateCount = allScans.count { it.severity.lowercase() == "moderate" }
        val severeCount = allScans.count { it.severity.lowercase() == "severe" }

        findViewById<android.widget.TextView>(R.id.tvTotalScans).text = allScans.size.toString()
        findViewById<android.widget.TextView>(R.id.tvMildCount).text = mildCount.toString()
        findViewById<android.widget.TextView>(R.id.tvModerateCount).text = moderateCount.toString()
        findViewById<android.widget.TextView>(R.id.tvSevereCount).text = severeCount.toString()
    }

    private fun filterBySeverity(severity: String) {

        val filtered = allScans.filter {
            it.severity.lowercase() == severity.lowercase()
        }

        if (filtered.isEmpty()) {
            Toast.makeText(this, "No $severity cases found", Toast.LENGTH_SHORT).show()
        }

        filterList(filtered)
    }

    private fun setupRecyclerView(scans: List<ScanResult>) {

        val recyclerView = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvScans)

        recyclerView.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(this)

        scanAdapter =
            ScanHistoryAdapter(
                scans = scans,
                onSelectionChanged = { count ->

                    btnDelete.visibility =
                        if (count > 0) android.view.View.VISIBLE
                        else android.view.View.GONE

                }
            ) { scan ->

                val reportIntent =
                    Intent(this@ScanHistoryActivity, GenerateReportActivity::class.java)

                reportIntent.putExtra("PATIENT_ID", scan.patientId)
                reportIntent.putExtra("CONDITION", scan.conditionTitle)
                reportIntent.putExtra("DESCRIPTION", scan.conditionDesc)
                reportIntent.putExtra("SEVERITY", scan.severity)
                reportIntent.putExtra("RISK_LEVEL", scan.riskLevel)
                reportIntent.putExtra("TOOTH_TYPE", scan.toothType)
                reportIntent.putExtra("AFFECTED_AREA", scan.affectedArea)
                reportIntent.putExtra("CONFIDENCE", scan.confidence)
                reportIntent.putExtra("IMAGE_PATH", scan.imagePath)
                reportIntent.putExtra("SCAN_ID", scan.id)

                startActivity(reportIntent)
            }

        recyclerView.adapter = scanAdapter
    }

    private fun filterList(filteredScans: List<ScanResult>) {

        if (::scanAdapter.isInitialized) {
            scanAdapter.updateData(filteredScans)
        }
    }

    private fun deleteSelectedScans() {

        val selectedIds = scanAdapter.getSelectedIds()

        if (selectedIds.isEmpty()) return

        val db = DatabaseHelper(this)

        var deletedCount = 0

        selectedIds.forEach { id ->

            if (db.deleteScan(id)) {
                deletedCount++
            }
        }

        if (deletedCount > 0) {

            Toast.makeText(this, "$deletedCount scans deleted", Toast.LENGTH_SHORT).show()

            exitSelection()

            loadScanHistory()

        } else {

            Toast.makeText(this, "Failed to delete scans", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exitSelection() {

        scanAdapter.exitSelectionMode()

        btnDelete.visibility = android.view.View.GONE
    }

    private fun generateBatchPdf(scans: List<ScanResult>) {

        Toast.makeText(this, "Generating Consolidated Report...", Toast.LENGTH_SHORT).show()

        val pdfDocument = android.graphics.pdf.PdfDocument()

        val titlePaint = android.graphics.Paint().apply {
            textSize = 24f
            isFakeBoldText = true
        }

        val textPaint = android.graphics.Paint().apply {
            textSize = 14f
        }

        val pageInfo =
            android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()

        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        // Header
        canvas.drawText("VARNISH - PATIENT SCAN HISTORY", 50f, 50f, titlePaint)
        
        var headerOffset = 80f
        if (patientId != 0L) {
            val db = DatabaseHelper(this)
            val pCursor = db.getPatient(patientId)
            if (pCursor.moveToFirst()) {
                val pName = pCursor.getString(pCursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
                val pId = pCursor.getString(pCursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))
                val pAge = pCursor.getString(pCursor.getColumnIndexOrThrow(DatabaseHelper.COL_AGE))
                val pGender = pCursor.getString(pCursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER))
                val pPhone = pCursor.getString(pCursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE)) ?: "N/A"
                
                canvas.drawText("PATIENT DETAILS", 50f, headerOffset, titlePaint.apply { textSize = 16f })
                headerOffset += 25f
                canvas.drawText("Name: $pName", 50f, headerOffset, textPaint)
                canvas.drawText("Patient ID: $pId", 300f, headerOffset, textPaint)
                headerOffset += 20f
                canvas.drawText("Age: $pAge", 50f, headerOffset, textPaint)
                canvas.drawText("Gender: $pGender", 150f, headerOffset, textPaint)
                canvas.drawText("Phone: $pPhone", 300f, headerOffset, textPaint)
                headerOffset += 30f
                
                // Reset title paint for subsequent headers
                titlePaint.textSize = 24f 
            }
            pCursor.close()
        }

        canvas.drawText("REPORT SUMMARY", 50f, headerOffset, titlePaint.apply { textSize = 16f })
        headerOffset += 25f
        canvas.drawText("Total Scans: ${scans.size}", 50f, headerOffset, textPaint)
        headerOffset += 20f
        
        canvas.drawText(
            "Generated on: ${
                java.text.SimpleDateFormat(
                    "dd MMM yyyy HH:mm",
                    java.util.Locale.getDefault()
                ).format(java.util.Date())
            }",
            50f,
            headerOffset,
            textPaint
        )
        
        val sessionPrefs = getSharedPreferences("UserSession", MODE_PRIVATE)
        val docName = sessionPrefs.getString("full_name", "Doctor")
        val clinic = sessionPrefs.getString("clinic_name", "Varnish Dental")
        canvas.drawText("Certified by: Dr. $docName ($clinic)", 50f, headerOffset + 25f, textPaint)

        var yPos = headerOffset + 70f

        scans.forEachIndexed { index, scan: ScanResult ->

            if (yPos > 750) return@forEachIndexed

            canvas.drawText(
                "${index + 1}. ${scan.scanDate} - ${scan.conditionTitle}",
                50f,
                yPos,
                textPaint
            )

            canvas.drawText(
                "Severity: ${scan.severity} | Confidence: ${String.format("%.1f", scan.confidence)}%",
                50f,
                yPos + 20f,
                textPaint
            )

            yPos += 50f
        }

        pdfDocument.finishPage(page)

        val fileName = "Consolidated_Reports_${System.currentTimeMillis()}.pdf"

        try {

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {

                val values = android.content.ContentValues().apply {

                    put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)

                    put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "application/pdf")

                    put(
                        android.provider.MediaStore.MediaColumns.RELATIVE_PATH,
                        android.os.Environment.DIRECTORY_DOWNLOADS
                    )
                }

                val uri =
                    contentResolver.insert(
                        android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        values
                    )

                uri?.let {

                    contentResolver.openOutputStream(it)?.use { outputStream ->

                        pdfDocument.writeTo(outputStream)
                    }

                    Toast.makeText(this, "Batch report saved to Downloads", Toast.LENGTH_LONG).show()
                }

            } else {

                val directory =
                    android.os.Environment.getExternalStoragePublicDirectory(
                        android.os.Environment.DIRECTORY_DOWNLOADS
                    )

                val file = java.io.File(directory, fileName)

                pdfDocument.writeTo(java.io.FileOutputStream(file))

                Toast.makeText(this, "Batch report saved to Downloads", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {

            e.printStackTrace()

            Toast.makeText(this, "Failed to generate batch report", Toast.LENGTH_SHORT).show()

        } finally {

            pdfDocument.close()
        }
    }
}