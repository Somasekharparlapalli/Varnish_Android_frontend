package com.simats.varnish

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class DownloadedReportsActivity : BaseActivity() {

    private lateinit var rvReports: RecyclerView
    private lateinit var emptyState: LinearLayout
    private val reportsList = mutableListOf<PdfReport>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloaded_reports)

        rvReports = findViewById(R.id.rvDownloadedReports)
        emptyState = findViewById(R.id.emptyState)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        rvReports.layoutManager = LinearLayoutManager(this)
        
        loadDownloadedReports()
    }

    private fun loadDownloadedReports() {
        reportsList.clear()
        
        val projection = arrayOf(
            MediaStore.Downloads._ID,
            MediaStore.Downloads.DISPLAY_NAME,
            MediaStore.Downloads.SIZE,
            MediaStore.Downloads.DATE_ADDED
        )

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Downloads.EXTERNAL_CONTENT_URI
        } else {
            MediaStore.Files.getContentUri("external")
        }

        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.Downloads.DISPLAY_NAME} LIKE ? OR ${MediaStore.Downloads.DISPLAY_NAME} LIKE ?"
        } else {
            "_display_name LIKE ? OR _display_name LIKE ?"
        }
        val selectionArgs = arrayOf("Varnish_Report_%.pdf", "Consolidated_Reports_%.pdf")
        val sortOrder = "${MediaStore.Downloads.DATE_ADDED} DESC"

        try {
            contentResolver.query(collection, projection, selection, selectionArgs, sortOrder)?.use { cursor ->
                val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
                val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
                val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
                val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                    val size = cursor.getLong(sizeColumn)
                    val date = cursor.getLong(dateColumn)
                    
                    val contentUri = Uri.withAppendedPath(collection, id.toString())
                    
                    reportsList.add(PdfReport(name, contentUri, size, date * 1000))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (reportsList.isEmpty()) {
            emptyState.visibility = View.VISIBLE
            rvReports.visibility = View.GONE
        } else {
            emptyState.visibility = View.GONE
            rvReports.visibility = View.VISIBLE
            rvReports.adapter = ReportsAdapter(reportsList) { report ->
                openPdf(report.uri)
            }
        }
    }

    private fun openPdf(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(this, "No app found to open PDF", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    data class PdfReport(val name: String, val uri: Uri, val size: Long, val timestamp: Long)

    inner class ReportsAdapter(
        private val items: List<PdfReport>,
        private val onItemClick: (PdfReport) -> Unit
    ) : RecyclerView.Adapter<ReportsAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvName: TextView = view.findViewById(R.id.tvReportName)
            val tvDetails: TextView = view.findViewById(R.id.tvReportDetails)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_downloaded_report, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvName.text = item.name
            
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.timestamp))
            val sizeKb = item.size / 1024
            holder.tvDetails.text = "$dateStr • ${sizeKb} KB"
            
            holder.itemView.setOnClickListener { onItemClick(item) }
        }

        override fun getItemCount() = items.size
    }
}
