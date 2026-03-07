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

class MyPatientsActivity : BaseActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: PatientCardAdapter
    private val uiPatientList = mutableListOf<PatientUIModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_patients)

        dbHelper = DatabaseHelper(this)

        setupHeader()
        setupSearch()
        setupBottomNavigation(R.id.nav_patients)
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

    private fun loadPatients() {
        val doctorId = VarnishApplication.getDoctorId()?.toIntOrNull()

        if (doctorId == null) {
            loadLocalPatients()
            return
        }

        RetrofitClient.instance.getPatients(doctorId)
            .enqueue(object : Callback<PatientListResponse> {
                override fun onResponse(call: Call<PatientListResponse>, response: Response<PatientListResponse>) {
                    if (response.isSuccessful && response.body() != null) {
                        val patientResponse = response.body()!!
                        if (patientResponse.status) {
                            val remotePatients = patientResponse.data
                            val remoteIds = mutableListOf<String>()
                            for (p in remotePatients) {
                                remoteIds.add(p.id)
                                dbHelper.upsertPatientByPatientId(
                                    patientId = p.id,
                                    name = p.full_name ?: "Unknown",
                                    age = "${p.age}", 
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
                            loadLocalPatients()
                        }
                    } else {
                        loadLocalPatients()
                    }
                }

                override fun onFailure(call: Call<PatientListResponse>, t: Throwable) {
                    loadLocalPatients()
                }
            })
    }

    private fun loadLocalPatients() {
        uiPatientList.clear()
        val cursor = dbHelper.getAllPatients()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID))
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
                        id, name, "$age years", status, date, phone, initials,
                        R.color.blue_primary, gender, medical, hygiene
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        setupRecyclerView(uiPatientList)
        updateStats(uiPatientList)
    }

    private fun searchPatients(query: String) {
        if (query.isEmpty()) {
            loadPatients()
            return
        }

        RetrofitClient.instance.searchPatients(query)
            .enqueue(object : Callback<PatientListResponse> {
                override fun onResponse(call: Call<PatientListResponse>, response: Response<PatientListResponse>) {
                    if (response.isSuccessful && response.body()?.status == true) {
                        val remotePatients = response.body()!!.data
                        val filteredList = remotePatients.map { p ->
                            PatientUIModel(
                                id = p.id.toLongOrNull() ?: 0L,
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
                    Toast.makeText(this@MyPatientsActivity, "Network error", Toast.LENGTH_SHORT).show()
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
        adapter = PatientCardAdapter(items) { patient ->
            val intent = Intent(this, PatientDetailsActivity::class.java)
            intent.putExtra("full_name", patient.name)
            intent.putExtra("age", patient.age.replace(" years", ""))
            intent.putExtra("gender", patient.gender)
            intent.putExtra("phone", patient.phone)
            intent.putExtra("oral_hygiene_score", patient.oralHygiene)
            intent.putExtra("PATIENT_ID", patient.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter
        findViewById<TextView>(R.id.tvListHeader).text = "Patient List (${items.size})"
    }

    data class PatientUIModel(
        val id: Long,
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
