package com.simats.varnish

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "VarnishApp.db"
        private const val DATABASE_VERSION = 5 // Incremented for scans table

        const val TABLE_PATIENTS = "patients"
        const val COL_ID = "id"
        const val COL_PATIENT_ID = "patient_id"
        const val COL_NAME = "name"
        const val COL_AGE = "age"
        const val COL_GENDER = "gender"
        const val COL_PHONE = "phone"
        const val COL_MEDICAL_HISTORY = "medical_history"
        const val COL_ORAL_HYGIENE = "oral_hygiene"
        const val COL_STATUS = "status"
        const val COL_DATE_ADDED = "date_added"

        // Scans Table
        const val TABLE_SCANS = "scans"
        const val COL_SCAN_ID = "scan_id"
        const val COL_SCAN_PATIENT_ID = "scan_patient_id" // Link to TABLE_PATIENTS.COL_ID
        const val COL_IMAGE_PATH = "image_path"
        const val COL_CONDITION_TITLE = "condition_title"
        const val COL_CONDITION_DESC = "condition_desc"
        const val COL_SEVERITY = "severity"
        const val COL_RISK_LEVEL = "risk_level"
        const val COL_TOOTH_TYPE = "tooth_type"
        const val COL_AFFECTED_AREA = "affected_area"
        const val COL_CONFIDENCE = "confidence"
        const val COL_SCAN_DATE = "scan_date"
    }
    
    override fun onCreate(db: SQLiteDatabase) {
        val createPatientsTable = ("CREATE TABLE " + TABLE_PATIENTS + "("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PATIENT_ID + " TEXT,"
                + COL_NAME + " TEXT,"
                + COL_AGE + " TEXT,"
                + COL_GENDER + " TEXT,"
                + COL_PHONE + " TEXT,"
                + COL_MEDICAL_HISTORY + " TEXT,"
                + COL_ORAL_HYGIENE + " TEXT,"
                + COL_STATUS + " TEXT,"
                + COL_DATE_ADDED + " TEXT" + ")")
        db.execSQL(createPatientsTable)

        val createScansTable = ("CREATE TABLE " + TABLE_SCANS + "("
                + COL_SCAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_SCAN_PATIENT_ID + " INTEGER,"
                + COL_IMAGE_PATH + " TEXT,"
                + COL_CONDITION_TITLE + " TEXT,"
                + COL_CONDITION_DESC + " TEXT,"
                + COL_SEVERITY + " TEXT,"
                + COL_RISK_LEVEL + " TEXT,"
                + COL_TOOTH_TYPE + " TEXT,"
                + COL_AFFECTED_AREA + " TEXT,"
                + COL_CONFIDENCE + " TEXT,"
                + COL_SCAN_DATE + " TEXT" + ")")
        db.execSQL(createScansTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PATIENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SCANS")
        onCreate(db)
    }

    fun addScan(patientId: Long, imagePath: String, title: String, desc: String, 
                severity: String, risk: String, tooth: String, area: String, confidence: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_SCAN_PATIENT_ID, patientId)
        values.put(COL_IMAGE_PATH, imagePath)
        values.put(COL_CONDITION_TITLE, title)
        values.put(COL_CONDITION_DESC, desc)
        values.put(COL_SEVERITY, severity)
        values.put(COL_RISK_LEVEL, risk)
        values.put(COL_TOOTH_TYPE, tooth)
        values.put(COL_AFFECTED_AREA, area)
        values.put(COL_CONFIDENCE, confidence)
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        values.put(COL_SCAN_DATE, dateFormat.format(Date()))

        return db.insert(TABLE_SCANS, null, values)
    }

    fun getScansForPatient(patientId: Long): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_SCANS WHERE $COL_SCAN_PATIENT_ID = ? ORDER BY $COL_SCAN_ID DESC", 
            arrayOf(patientId.toString()))
    }

    fun getAllScans(): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_SCANS ORDER BY $COL_SCAN_ID DESC", null)
    }

    fun addPatient(patientId: String, name: String, age: String, gender: String, phone: String, 
                   medicalHistory: String, oralHygiene: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_PATIENT_ID, patientId)
        values.put(COL_NAME, name)
        values.put(COL_AGE, age)
        values.put(COL_GENDER, gender)
        values.put(COL_PHONE, phone)
        values.put(COL_MEDICAL_HISTORY, medicalHistory)
        values.put(COL_ORAL_HYGIENE, oralHygiene)
        values.put(COL_STATUS, "Active") // Default status
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = dateFormat.format(Date())
        values.put(COL_DATE_ADDED, date)

        // db.close() - Removed to avoid potential connection issues if helper reused
        return db.insert(TABLE_PATIENTS, null, values)
    }

    fun updatePatient(id: Long, name: String, age: String, gender: String, phone: String, 
                      medicalHistory: String, oralHygiene: String, patientId: String = ""): Int {
        val db = this.writableDatabase
        val values = ContentValues()
        if (patientId.isNotEmpty()) values.put(COL_PATIENT_ID, patientId)
        values.put(COL_NAME, name)
        values.put(COL_AGE, age)
        values.put(COL_GENDER, gender)
        values.put(COL_PHONE, phone)
        values.put(COL_MEDICAL_HISTORY, medicalHistory)
        values.put(COL_ORAL_HYGIENE, oralHygiene)
        
        return db.update(TABLE_PATIENTS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun upsertPatientByPatientId(patientId: String, name: String, age: String, gender: String, phone: String, 
                      medicalHistory: String, oralHygiene: String, status: String, dateAdded: String) {
        val db = this.writableDatabase
        
        // Check if patient exists
        val cursor = db.rawQuery("SELECT $COL_ID FROM $TABLE_PATIENTS WHERE $COL_PATIENT_ID = ?", arrayOf(patientId))
        val exists = cursor.moveToFirst()
        var existingId: Long = -1
        if (exists) {
            existingId = cursor.getLong(0)
        }
        cursor.close()

        val values = ContentValues()
        values.put(COL_PATIENT_ID, patientId)
        values.put(COL_NAME, name)
        values.put(COL_AGE, age)
        values.put(COL_GENDER, gender)
        values.put(COL_PHONE, phone)
        values.put(COL_MEDICAL_HISTORY, medicalHistory)
        values.put(COL_ORAL_HYGIENE, oralHygiene)
        values.put(COL_STATUS, status)
        values.put(COL_DATE_ADDED, dateAdded)

        if (exists) {
            db.update(TABLE_PATIENTS, values, "$COL_ID = ?", arrayOf(existingId.toString()))
        } else {
            db.insert(TABLE_PATIENTS, null, values)
        }
    }

    fun deletePatient(id: Long): Boolean {
        val db = this.writableDatabase
        val rowsAffected = db.delete(TABLE_PATIENTS, "$COL_ID = ?", arrayOf(id.toString()))
        return rowsAffected > 0
    }

    fun deleteScan(scanId: Long): Boolean {
        val db = this.writableDatabase
        val rowsAffected = db.delete(TABLE_SCANS, "$COL_SCAN_ID = ?", arrayOf(scanId.toString()))
        return rowsAffected > 0
    }

    fun removeDeletedRemotePatients(remotePatientIds: List<String>) {
        val db = this.writableDatabase
        if (remotePatientIds.isEmpty()) {
            db.delete(TABLE_PATIENTS, null, null)
        } else {
            val placeholders = remotePatientIds.joinToString(",") { "?" }
            db.delete(TABLE_PATIENTS, "$COL_PATIENT_ID NOT IN ($placeholders)", remotePatientIds.toTypedArray())
        }
    }

    fun getAllPatients(): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS ORDER BY $COL_ID DESC", null)
    }
    
    fun searchPatients(query: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $COL_NAME LIKE ? ORDER BY $COL_ID DESC", arrayOf("%$query%"))
    }
    
    fun getPatient(id: Long): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $COL_ID = ?", arrayOf(id.toString()))
    }
}
