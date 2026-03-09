package com.simats.varnish

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.varnish.MyPatientsActivity.PatientUIModel

class PatientCardAdapter(
    private var patientList: List<PatientUIModel>,
    private val onItemClick: (PatientUIModel) -> Unit,
    private val onSelectionChanged: (Int) -> Unit = {}
) : RecyclerView.Adapter<PatientCardAdapter.PatientViewHolder>() {

    var isSelectionMode = false
        set(value) {
            field = value
            if (!value) selectedIds.clear()
            notifyDataSetChanged()
        }
    val selectedIds = mutableSetOf<Long>()

    fun updateData(newList: List<PatientUIModel>) {
        this.patientList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient_card, parent, false)
        return PatientViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patientList[position]
        holder.bind(patient, isSelectionMode, selectedIds.contains(patient.id))
        
        holder.itemView.setOnClickListener {
            if (isSelectionMode) {
                toggleSelection(patient.id)
            } else {
                onItemClick(patient)
            }
        }

        holder.itemView.setOnLongClickListener {
            if (!isSelectionMode) {
                isSelectionMode = true
                toggleSelection(patient.id)
                true
            } else false
        }
    }

    private fun toggleSelection(id: Long) {
        if (selectedIds.contains(id)) {
            selectedIds.remove(id)
        } else {
            selectedIds.add(id)
        }
        notifyDataSetChanged()
        onSelectionChanged(selectedIds.size)
    }

    override fun getItemCount(): Int = patientList.size

    class PatientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tvPatientName)
        private val ageTextView: TextView = itemView.findViewById(R.id.tvPatientAge)
        private val statusTextView: TextView = itemView.findViewById(R.id.tvPatientStatus)
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val initialsTextView: TextView = itemView.findViewById(R.id.tvInitials)
        private val checkBox: android.widget.CheckBox = itemView.findViewById(R.id.cbSelect)

        fun bind(patient: PatientUIModel, isSelectionMode: Boolean, isSelected: Boolean) {
            nameTextView.text = patient.name
            ageTextView.text = patient.age
            statusTextView.text = patient.status
            dateTextView.text = patient.date
            initialsTextView.text = patient.initials
            
            checkBox.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            checkBox.isChecked = isSelected
        }
    }
}
