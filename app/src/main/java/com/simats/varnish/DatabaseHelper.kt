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
        private const val DATABASE_VERSION = 8 // Incremented for doctor comments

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
        const val COL_DOCTOR_COMMENTS = "doctor_comments"

        const val COL_DOCTOR_ID = "doctor_id"
        const val COL_REMOTE_SCAN_ID = "remote_scan_id"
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
                + COL_DATE_ADDED + " TEXT,"
                + COL_DOCTOR_ID + " TEXT" + ")")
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
                + COL_SCAN_DATE + " TEXT,"
                + COL_DOCTOR_COMMENTS + " TEXT,"
                + COL_REMOTE_SCAN_ID + " INTEGER" + ")")
        db.execSQL(createScansTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PATIENTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SCANS")
        onCreate(db)
    }

    fun addScan(patientId: Long, imagePath: String, title: String, desc: String, 
                severity: String, risk: String, tooth: String, area: String, confidence: String, remoteScanId: Long, doctorComments: String? = null): Long {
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
        values.put(COL_REMOTE_SCAN_ID, remoteScanId)
        values.put(COL_DOCTOR_COMMENTS, doctorComments)
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
        values.put(COL_SCAN_DATE, dateFormat.format(Date()))

        return db.insert(TABLE_SCANS, null, values)
    }

    fun getScansForPatient(patientId: Long): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_SCANS WHERE $COL_SCAN_PATIENT_ID = ? ORDER BY $COL_SCAN_ID DESC", 
            arrayOf(patientId.toString()))
    }

    fun getAllScans(doctorId: String): Cursor {
        val db = this.readableDatabase
        val query = """
            SELECT $TABLE_SCANS.* FROM $TABLE_SCANS 
            INNER JOIN $TABLE_PATIENTS 
            ON $TABLE_SCANS.$COL_SCAN_PATIENT_ID = $TABLE_PATIENTS.$COL_ID 
            WHERE $TABLE_PATIENTS.$COL_DOCTOR_ID = ?
            ORDER BY $TABLE_SCANS.$COL_SCAN_ID DESC
        """.trimIndent()
        return db.rawQuery(query, arrayOf(doctorId))
    }

    fun addPatient(doctorId: String, patientId: String, name: String, age: String, gender: String, phone: String, 
                   medicalHistory: String, oralHygiene: String): Long {
        val db = this.writableDatabase
        val values = ContentValues()
        values.put(COL_DOCTOR_ID, doctorId)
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

    fun upsertPatientByPatientId(doctorId: String, patientId: String, name: String, age: String, gender: String, phone: String, 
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
        values.put(COL_DOCTOR_ID, doctorId)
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

    fun removeDeletedRemoteScans(remoteScanIds: List<Long>, doctorId: String) {
        val db = this.writableDatabase
        if (remoteScanIds.isEmpty()) {
            val query = "DELETE FROM $TABLE_SCANS WHERE $COL_SCAN_PATIENT_ID IN (SELECT $COL_ID FROM $TABLE_PATIENTS WHERE $COL_DOCTOR_ID = ?)"
            db.execSQL(query, arrayOf(doctorId))
        } else {
            val placeholders = remoteScanIds.joinToString(",") { "?" }
            val query = """
                DELETE FROM $TABLE_SCANS 
                WHERE $COL_REMOTE_SCAN_ID NOT IN ($placeholders) 
                AND $COL_SCAN_PATIENT_ID IN (SELECT $COL_ID FROM $TABLE_PATIENTS WHERE $COL_DOCTOR_ID = ?)
            """.trimIndent()
            val args = (remoteScanIds.map { it.toString() } + doctorId).toTypedArray()
            db.execSQL(query, args)
        }
    }

    fun getAllPatients(doctorId: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $COL_DOCTOR_ID = ? ORDER BY $COL_ID DESC", arrayOf(doctorId))
    }
    
    fun searchPatients(query: String, doctorId: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $COL_NAME LIKE ? AND $COL_DOCTOR_ID = ? ORDER BY $COL_ID DESC", arrayOf("%$query%", doctorId))
    }
    
    fun getPatient(id: Long): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_PATIENTS WHERE $COL_ID = ?", arrayOf(id.toString()))
    }

    fun getPatientIdByRemoteId(remoteId: String): Long {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT $COL_ID FROM $TABLE_PATIENTS WHERE $COL_PATIENT_ID = ?", arrayOf(remoteId))
        var id = -1L
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0)
        }
        cursor.close()
        return id
    }

    fun upsertScan(remoteScanId: Long, patientId: Long, imagePath: String, title: String, desc: String, 
                   severity: String, risk: String, tooth: String, area: String, confidence: String, date: String, doctorComments: String? = null): Long {
        val db = this.writableDatabase
        
        // Check if scan exists by remoteScanId
        val cursor = db.rawQuery("SELECT $COL_SCAN_ID FROM $TABLE_SCANS WHERE $COL_REMOTE_SCAN_ID = ?", arrayOf(remoteScanId.toString()))
        val exists = cursor.moveToFirst()
        var existingId = -1L
        if (exists) existingId = cursor.getLong(0)
        cursor.close()

        val values = ContentValues().apply {
            put(COL_SCAN_PATIENT_ID, patientId)
            put(COL_IMAGE_PATH, imagePath)
            put(COL_CONDITION_TITLE, title)
            put(COL_CONDITION_DESC, desc)
            put(COL_SEVERITY, severity)
            put(COL_RISK_LEVEL, risk)
            put(COL_TOOTH_TYPE, tooth)
            put(COL_AFFECTED_AREA, area)
            put(COL_CONFIDENCE, confidence)
            put(COL_SCAN_DATE, date)
            put(COL_REMOTE_SCAN_ID, remoteScanId)
            put(COL_DOCTOR_COMMENTS, doctorComments)
        }

        if (exists) {
            db.update(TABLE_SCANS, values, "$COL_SCAN_ID = ?", arrayOf(existingId.toString()))
            return existingId
        } else {
            return db.insert(TABLE_SCANS, null, values)
        }
    }

}
