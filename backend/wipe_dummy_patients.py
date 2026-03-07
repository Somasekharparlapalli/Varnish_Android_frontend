import mysql.connector

def wipe_patients():
    try:
        conn = mysql.connector.connect(
            host="localhost",
            user="root",
            password="",
            database="peptides_db"
        )
        cursor = conn.cursor()
        cursor.execute("TRUNCATE TABLE patients")
        conn.commit()
        print("Successfully wiped all patients from the backend.")
    except Exception as e:
        print(f"Error: {e}")
    finally:
        if 'cursor' in locals() and cursor:
            cursor.close()
        if 'conn' in locals() and conn:
            conn.close()

if __name__ == "__main__":
    wipe_patients()
