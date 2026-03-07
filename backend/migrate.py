"""
Run this script once to add missing columns to the database.
Usage: python migrate.py
"""
import mysql.connector

conn = mysql.connector.connect(
    host="localhost",
    user="root",
    password="",
    database="peptides_db"
)
cursor = conn.cursor()

migrations = [
    ("ALTER TABLE patients ADD COLUMN doctor_id INT NULL",          "patients.doctor_id"),
    ("ALTER TABLE doctors  ADD COLUMN bio TEXT NULL",               "doctors.bio"),
    ("ALTER TABLE doctors  ADD COLUMN profile_image VARCHAR(255) NULL", "doctors.profile_image"),
]

for sql, label in migrations:
    try:
        cursor.execute(sql)
        print(f"[OK]      Added column: {label}")
    except mysql.connector.errors.DatabaseError as e:
        if "Duplicate column name" in str(e) or "already exists" in str(e).lower():
            print(f"[SKIP]    Column already exists: {label}")
        else:
            print(f"[ERROR]   {label}: {e}")

conn.commit()
cursor.close()
conn.close()
print("\nMigration finished.")
