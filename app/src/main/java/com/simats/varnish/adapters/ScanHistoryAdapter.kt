package com.simats.varnish.adapters

import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.simats.varnish.R
import com.simats.varnish.models.ScanResult

class ScanHistoryAdapter(

    private var scans: List<ScanResult>,
    private var isSelectionMode: Boolean = false,
    private val selectedIds: MutableSet<Long> = mutableSetOf(),
    private val onSelectionChanged: (Int) -> Unit = {},
    private val onItemClick: (ScanResult) -> Unit

) : RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val ivThumbnail: ImageView = view.findViewById(R.id.ivThumbnail)
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvSeverity: TextView = view.findViewById(R.id.tvSeverity)
        val tvConfidence: TextView = view.findViewById(R.id.tvConfidence)
        val viewRiskIndicator: View = view.findViewById(R.id.viewRiskIndicator)
        val cbSelect: CheckBox = view.findViewById(R.id.cbSelect)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_scan_history_row, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount(): Int = scans.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val scan = scans[position]

        holder.tvTitle.text = scan.conditionTitle
        holder.tvDate.text = scan.scanDate
        holder.tvSeverity.text = "${scan.severity} Severity"
        holder.tvConfidence.text = "${scan.confidence}%"

        val color = when (scan.severity.lowercase()) {
            "severe" -> "#D32F2F"
            "moderate" -> "#F57C00"
            else -> "#2E7D32"
        }

        holder.viewRiskIndicator.setBackgroundColor(Color.parseColor(color))
        holder.tvConfidence.setTextColor(Color.parseColor(color))

        if (scan.imagePath.isNotEmpty()) {
            val context = holder.itemView.context
            val localFile = java.io.File(context.filesDir, scan.imagePath)
            
            val imageUrl = if (localFile.exists()) {
                localFile
            } else {
                com.simats.varnish.network.RetrofitClient.BASE_URL + "uploads/" + scan.imagePath
            }

            com.bumptech.glide.Glide.with(context)
                .load(imageUrl)
                .placeholder(R.drawable.ic_description)
                .error(R.drawable.ic_description)
                .centerCrop()
                .into(holder.ivThumbnail)
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_description)
        }

        holder.cbSelect.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
        holder.cbSelect.isChecked = selectedIds.contains(scan.id)

        holder.itemView.setOnClickListener {

            if (isSelectionMode) {
                toggleSelection(scan.id)
            } else {
                onItemClick(scan)
            }
        }

        holder.itemView.setOnLongClickListener {

            if (!isSelectionMode) {
                isSelectionMode = true
                toggleSelection(scan.id)
                notifyDataSetChanged()
                true
            } else false
        }

        holder.cbSelect.setOnClickListener {
            toggleSelection(scan.id)
        }
    }

    private fun toggleSelection(id: Long) {

        if (selectedIds.contains(id)) {
            selectedIds.remove(id)
        } else {
            selectedIds.add(id)
        }

        onSelectionChanged(selectedIds.size)
        notifyDataSetChanged()
    }

    fun getSelectedIds(): List<Long> = selectedIds.toList()

    fun exitSelectionMode() {
        isSelectionMode = false
        selectedIds.clear()
        notifyDataSetChanged()
    }

    fun updateData(newScans: List<ScanResult>) {
        scans = newScans
        notifyDataSetChanged()
    }
}