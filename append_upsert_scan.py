import re

path = r'c:\Users\somasekhar reddy\AndroidStudioProjects\varnish\app\src\main\java\com\simats\varnish\DatabaseHelper.kt'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

upsert_code = """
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
                   severity: String, risk: String, tooth: String, area: String, confidence: String, date: String): Long {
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
        }

        if (exists) {
            db.update(TABLE_SCANS, values, "$COL_SCAN_ID = ?", arrayOf(existingId.toString()))
            return existingId
        } else {
            return db.insert(TABLE_SCANS, null, values)
        }
    }
"""

if "fun getPatientIdByRemoteId" not in content:
    # Append inside class closing brace
    # Find the last closing brace
    match = re.search(r'}\s*$', content)
    if match:
        content = content[:match.start()] + upsert_code + "\n}\n"

with open(path, 'w', encoding='utf-8') as f:
    f.write(content)

print("Upsert Scan methods appended successfully.")
