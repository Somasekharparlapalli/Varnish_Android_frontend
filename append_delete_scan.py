with open(r'c:\Users\somasekhar reddy\AndroidStudioProjects\varnish\app\src\main\java\com\simats\varnish\models\ApiService.kt', 'r', encoding='utf-8') as f:
    lines = f.readlines()

for i in range(len(lines) - 1, -1, -1):
    if '}' in lines[i]:
        insert_index = i
        break

new_code = """    @DELETE("delete_scan/{scan_id}")
    fun deleteScan(
        @Path("scan_id") scanId: Long
    ): Call<GenericResponse>
"""

lines.insert(insert_index, new_code)

with open(r'c:\Users\somasekhar reddy\AndroidStudioProjects\varnish\app\src\main\java\com\simats\varnish\models\ApiService.kt', 'w', encoding='utf-8') as f:
    f.writelines(lines)

print("Appended deleteScan endpoint successfully.")
