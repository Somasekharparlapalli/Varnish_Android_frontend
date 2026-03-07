package com.simats.varnish

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.simats.varnish.MyPatientsActivity.PatientUIModel

class PatientCardAdapter(
    private val patientList: List<PatientUIModel>,
    private val onItemClick: (PatientUIModel) -> Unit
) : RecyclerView.Adapter<PatientCardAdapter.PatientViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_patient_card, parent, false)
        return PatientViewHolder(view)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patientList[position]
        holder.bind(patient)
        holder.itemView.setOnClickListener { onItemClick(patient) }
    }

    override fun getItemCount(): Int = patientList.size

    class PatientViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.tvPatientName)
        private val ageTextView: TextView = itemView.findViewById(R.id.tvPatientAge)
        private val statusTextView: TextView = itemView.findViewById(R.id.tvPatientStatus)
        private val dateTextView: TextView = itemView.findViewById(R.id.tvDate)
        private val initialsTextView: TextView = itemView.findViewById(R.id.tvInitials)

        fun bind(patient: PatientUIModel) {
            nameTextView.text = patient.name
            ageTextView.text = patient.age
            statusTextView.text = patient.status
            dateTextView.text = patient.date
            initialsTextView.text = patient.initials
        }
    }
}
