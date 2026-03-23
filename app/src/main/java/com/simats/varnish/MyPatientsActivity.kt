package com.simats.varnish

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.simats.varnish.BaseActivity
import com.simats.varnish.PatientCardAdapter
import com.simats.varnish.models.PatientListResponse
import com.simats.varnish.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import androidx.activity.OnBackPressedCallback

class MyPatientsActivity : BaseActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PatientCardAdapter
    private val uiPatientList = mutableListOf<PatientUIModel>()
    private lateinit var btnDelete: ImageView
    private var currentFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_patients)

        dbHelper = DatabaseHelper(this)
        btnDelete = findViewById(R.id.btnDelete)

        setupHeader()
        setupSearch()
        setupStatsClick()
        setupBottomNavigation(R.id.nav_patients)
        
        btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::adapter.isInitialized && adapter.isSelectionMode) {
                    adapter.isSelectionMode = false
                    btnDelete.visibility = View.GONE
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
    }

    private fun showDeleteConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete Patients")
            .setMessage("Are you sure you want to delete ${adapter.selectedIds.size} patients?")
            .setPositiveButton("Delete") { _, _ -> deleteSelectedPatients() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteSelectedPatients() {
        val selectedIds = adapter.selectedIds.toList()
        var successCount = 0
        
        selectedIds.forEach { localId ->
            // 1. Delete Locally
            val deletedLocal = dbHelper.deletePatient(localId)
            
            // 2. Delete Remotely (Optional but Recommended)
            val patient = uiPatientList.find { it.id == localId }
            patient?.remoteId?.let { remoteId ->
                RetrofitClient.instance.deletePatient(remoteId).enqueue(object : Callback<com.simats.varnish.models.GenericResponse> {
                    override fun onResponse(call: Call<com.simats.varnish.models.GenericResponse>, response: retrofit2.Response<com.simats.varnish.models.GenericResponse>) {
                        if (response.isSuccessful) android.util.Log.d("Delete", "Deleted $remoteId from server")
                    }
                    override fun onFailure(call: Call<com.simats.varnish.models.GenericResponse>, t: Throwable) {
                        android.util.Log.e("Delete", "Failed to delete $remoteId from server")
                    }
                })
            }

            if (deletedLocal) successCount++
        }

        Toast.makeText(this, "Deleted $successCount patients", Toast.LENGTH_SHORT).show()
        adapter.isSelectionMode = false
        btnDelete.visibility = View.GONE
        loadLocalPatients()
    }

    override fun onResume() {
        super.onResume()
        loadPatients()
    }

    private fun setupHeader() {
        findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        findViewById<View>(R.id.btnAddNew).setOnClickListener {
            startActivity(Intent(this, AddPatientActivity::class.java))
        }
    }

    private var searchRunnable: Runnable? = null
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun setupSearch() {
        val etSearch = findViewById<EditText>(R.id.etSearch)

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchRunnable?.let { handler.removeCallbacks(it) }
                searchRunnable = Runnable { searchPatients(s.toString()) }
                handler.postDelayed(searchRunnable!!, 500)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun setupStatsClick() {
        findViewById<View>(R.id.cardTotal).setOnClickListener {
            filterPatients(null)
            highlightCard(R.id.cardTotal)
        }
        findViewById<View>(R.id.cardActive).setOnClickListener {
            filterPatients("Active")
            highlightCard(R.id.cardActive)
        }
        findViewById<View>(R.id.cardScheduled).setOnClickListener {
            filterPatients("Non Active")
            highlightCard(R.id.cardScheduled)
        }
        
        // Initial highlight
        highlightCard(R.id.cardTotal)
    }

    private fun filterPatients(status: String?) {
        currentFilter = status
        val filtered = when (status) {
            null -> uiPatientList
            "Non Active" -> uiPatientList.filter { it.status != "Active" }
            else -> uiPatientList.filter { it.status == status }
        }
        setupRecyclerView(filtered)
        findViewById<TextView>(R.id.tvListHeader).text = if (status == null) "Patient List (${filtered.size})" else "$status Patients (${filtered.size})"
    }

    private fun highlightCard(selectedId: Int) {
        val cards = listOf(R.id.cardTotal, R.id.cardActive, R.id.cardScheduled)
        cards.forEach { id ->
            val view = findViewById<View>(id)
            if (id == selectedId) {
                view.alpha = 1.0f
                view.elevation = dpToPx(8)
            } else {
                view.alpha = 0.85f
                view.elevation = dpToPx(2)
            }
        }
    }

    private fun dpToPx(dp: Int): Float {
        return dp * resources.displayMetrics.density
    }

    private fun loadPatients() {
        val doctorId = VarnishApplication.getDoctorId()

        if (doctorId.isNullOrBlank()) {
            RetrofitClient.instance.getPatients(null)
                .enqueue(object : Callback<PatientListResponse> {
                    override fun onResponse(call: Call<PatientListResponse>, response: Response<PatientListResponse>) {
                        handleSyncResponse(response)
                    }
                    override fun onFailure(call: Call<PatientListResponse>, t: Throwable) {
                        handleSyncFailure(t)
                    }
                })
            return
        }

        RetrofitClient.instance.getPatients(doctorId)
            .enqueue(object : Callback<PatientListResponse> {
                override fun onResponse(call: Call<PatientListResponse>, response: Response<PatientListResponse>) {
                    handleSyncResponse(response)
                }

                override fun onFailure(call: Call<PatientListResponse>, t: Throwable) {
                    handleSyncFailure(t)
                }
            })
    }

    private fun handleSyncResponse(response: Response<PatientListResponse>) {
        if (response.isSuccessful && response.body() != null) {
            val patientResponse = response.body()!!
            if (patientResponse.status) {
                val remotePatients = patientResponse.data
                val remoteIds = remotePatients.map { it.id }
                val doctorId = VarnishApplication.getDoctorId() ?: ""
                
                for (p in remotePatients) {
                    dbHelper.upsertPatientByPatientId(
                        doctorId = doctorId,
                        patientId = p.id,
                        name = p.full_name ?: "Unknown",
                        age = "${p.age ?: 0}", 
                        gender = p.gender ?: "Unknown",
                        phone = p.phone_number ?: "",
                        medicalHistory = p.medical_history ?: "None",
                        oralHygiene = p.oral_hygiene_score ?: "Unknown",
                        status = p.status ?: "Active",
                        dateAdded = p.dateAdded ?: "Just now"
                    )
                }
                dbHelper.removeDeletedRemotePatients(remoteIds) 
                loadLocalPatients()
            } else {
                Toast.makeText(this@MyPatientsActivity, patientResponse.message ?: "Sync error", Toast.LENGTH_SHORT).show()
                loadLocalPatients()
            }
        } else {
            loadLocalPatients()
        }
    }

    private fun handleSyncFailure(t: Throwable) {
        loadLocalPatients()
    }

    private fun loadLocalPatients() {
        uiPatientList.clear()
        val doctorId = VarnishApplication.getDoctorId() ?: ""
        val cursor = dbHelper.getAllPatients(doctorId)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID))
                val remoteId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
                val age = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AGE))
                val status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_STATUS))
                val date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE_ADDED))
                val phone = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PHONE))
                val gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GENDER))
                val medical = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEDICAL_HISTORY))
                val hygiene = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ORAL_HYGIENE))

                val initials = if (name.isNotEmpty()) name.take(2).uppercase() else "PT"

                uiPatientList.add(
                    PatientUIModel(
                        id, remoteId, name, "$age years", status, date, phone, initials,
                        R.color.blue_primary, gender, medical, hygiene
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        
        // Respect current filter if any
        if (currentFilter != null) {
            filterPatients(currentFilter)
        } else {
            setupRecyclerView(uiPatientList)
        }
        updateStats(uiPatientList)
    }

    private fun searchPatients(query: String) {
        if (query.isEmpty()) {
            loadPatients()
            return
        }

        val doctorId = VarnishApplication.getDoctorId()
        RetrofitClient.instance.searchPatients(query, doctorId)
            .enqueue(object : Callback<PatientListResponse> {
                override fun onResponse(call: Call<PatientListResponse>, response: Response<PatientListResponse>) {
                    if (response.isSuccessful && response.body()?.status == true) {
                        val remotePatients = response.body()!!.data
                        val filteredList = remotePatients.map { p ->
                            PatientUIModel(
                                id = 0L, // Temp
                                remoteId = p.id,
                                name = p.full_name ?: "Unknown",
                                age = "${p.age ?: 0} years",
                                status = p.status ?: "Active",
                                date = p.dateAdded ?: "Just now",
                                phone = p.phone_number ?: "",
                                initials = (p.full_name ?: "PT").take(2).uppercase(),
                                color = R.color.blue_primary,
                                gender = p.gender ?: "Unknown",
                                medicalHistory = p.medical_history ?: "None",
                                oralHygiene = p.oral_hygiene_score ?: "Unknown"
                            )
                        }
                        setupRecyclerView(filteredList)
                        updateStats(filteredList)
                    }
                }
                override fun onFailure(call: Call<PatientListResponse>, t: Throwable) {
                }
            })
    }

    private fun updateStats(items: List<PatientUIModel>) {
        val total = items.size
        val active = items.count { it.status == "Active" }
        val nonActive = items.count { it.status != "Active" }

        findViewById<TextView>(R.id.tvTotalCount).text = total.toString()
        findViewById<TextView>(R.id.tvActiveCount).text = active.toString()
        findViewById<TextView>(R.id.tvScheduledCount).text = nonActive.toString()
    }

    private fun setupRecyclerView(items: List<PatientUIModel>) {
        val recyclerView = findViewById<RecyclerView>(R.id.rvPatients)
        recyclerView.layoutManager = LinearLayoutManager(this)
        
        adapter = PatientCardAdapter(items, { patient ->
            val intent = Intent(this, PatientDetailsActivity::class.java)
            intent.putExtra("full_name", patient.name)
            intent.putExtra("age", patient.age.replace(" years", ""))
            intent.putExtra("gender", patient.gender)
            intent.putExtra("phone", patient.phone)
            intent.putExtra("oral_hygiene_score", patient.oralHygiene)
            intent.putExtra("PATIENT_ID", patient.id)
            startActivity(intent)
        }, { selectionCount ->
            btnDelete.visibility = if (selectionCount > 0) View.VISIBLE else View.GONE
        })
        
        recyclerView.adapter = adapter
        findViewById<TextView>(R.id.tvListHeader).text = "Patient List (${items.size})"
    }

    data class PatientUIModel(
        val id: Long,
        val remoteId: String,
        val name: String,
        val age: String,
        val status: String,
        val date: String,
        val phone: String,
        val initials: String,
        val color: Int,
        val gender: String,
        val medicalHistory: String,
        val oralHygiene: String
    )
}
