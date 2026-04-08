package com.simats.varnish

import android.Manifest
import android.content.Intent
import android.util.Log
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.simats.varnish.BaseActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.simats.varnish.databinding.ActivityScanTeethBinding
import com.simats.varnish.models.ScanResponse
import com.simats.varnish.network.RetrofitClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.widget.AdapterView
import android.widget.ArrayAdapter
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class ScanTeethActivity : BaseActivity() {

    private lateinit var binding: ActivityScanTeethBinding
    private var capturedBitmap: Bitmap? = null
    private var patientId: Long = 0
    private var patientRemoteId: String = ""

    // 📷 CAMERA
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                capturedBitmap = it
                binding.ivPreviewPlaceholder.setImageBitmap(it)
                binding.layoutPlaceholder.visibility = android.view.View.GONE
            }
        }

    // 🖼 GALLERY
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {

                val bitmap =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        val source =
                            ImageDecoder.createSource(contentResolver, uri)
                        ImageDecoder.decodeBitmap(source)
                    } else {
                        @Suppress("DEPRECATION")
                        MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    }

                capturedBitmap = bitmap
                binding.ivPreviewPlaceholder.setImageBitmap(bitmap)
                binding.layoutPlaceholder.visibility = android.view.View.GONE
            }
        }

    // 🔐 CAMERA PERMISSION
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) cameraLauncher.launch(null)
            else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityScanTeethBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation(-1)

        patientId = intent.getLongExtra("PATIENT_ID", 0)
        setupPatientSpinner()

        // 📷 Capture
        binding.btnCapture.setOnClickListener {
            openCamera()
        }

        // 🖼 Upload
        binding.btnUpload.setOnClickListener {
            galleryLauncher.launch("image/*")
        }

        // 🤖 Analyze
        binding.btnAnalyze.setOnClickListener {
            if (patientId == 0L) {
                Toast.makeText(this, "Please select a patient to continue.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (capturedBitmap == null) {
                Toast.makeText(this, "Capture or upload image first", Toast.LENGTH_SHORT).show()
            } else {
                verifyTeeth(capturedBitmap!!)
            }
        }
    }

    private fun openCamera() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            cameraLauncher.launch(null)
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // 🤖 MLKit Teeth Detection
    private fun verifyTeeth(bitmap: Bitmap) {

        binding.tvAnalyzeText.text = "Checking teeth..."

        val image = InputImage.fromBitmap(bitmap, 0)

        val labeler =
            ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

        labeler.process(image)
            .addOnSuccessListener { labels ->

                var detected = false

                for (label in labels) {
                    val labelText = label.text.lowercase()
                    Log.d("ScanTeeth", "Label: ${label.text}, Confidence: ${label.confidence}")
                    
                    // Allow strictly teeth, jaw, or mouth items using contains
                    if (labelText.contains("tooth") || labelText.contains("teeth") || 
                        labelText.contains("mouth") || labelText.contains("jaw")) {
                        if (label.confidence > 0.50) {
                            detected = true
                            break
                        }
                    }
                }

                if (detected) {

                    uploadImage(bitmap)

                } else {

                    binding.tvAnalyzeText.text = "Run AI Analysis"

                    Toast.makeText(
                        this,
                        "Please upload a clear teeth image",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "Image verification failed",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    // 🚀 Upload Image to FastAPI
    private fun uploadImage(bitmap: Bitmap) {

        binding.tvAnalyzeText.text = "Uploading & analyzing..."

        try {

            val file = File(cacheDir, "scan.jpg")

            val bos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bos)

            val fos = FileOutputStream(file)
            fos.write(bos.toByteArray())
            fos.close()

            val requestFile =
                file.asRequestBody("image/*".toMediaTypeOrNull())

            val body =
                MultipartBody.Part.createFormData(
                    "file", // 🔥 Match backend parameter name: "file"
                    file.name,
                    requestFile
                )

            val patientIdBody = 
                patientRemoteId.toRequestBody("text/plain".toMediaTypeOrNull())

            val call = RetrofitClient.instance.uploadScan(body, patientIdBody)

            call.enqueue(object : Callback<ScanResponse> {

                override fun onResponse(
                    call: Call<ScanResponse>,
                    response: Response<ScanResponse>
                ) {

                    if (response.isSuccessful) {

                        // Save the image locally so AnalysisResultActivity can load it
                        val fileName = "captured_scan_${System.currentTimeMillis()}.jpg"
                        try {
                            val fos = openFileOutput(fileName, MODE_PRIVATE)
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                            fos.close()
                        } catch (e: Exception) { e.printStackTrace() }

                        val result = response.body()
                        val scanData = result 
                        
                        val intent = Intent(
                            this@ScanTeethActivity,
                            AnalysisResultActivity::class.java
                        )

                        // Pass the local image path
                        intent.putExtra("IMAGE_PATH", fileName)
                        intent.putExtra("PATIENT_ID", patientId)
                        intent.putExtra("PATIENT_REMOTE_ID", patientRemoteId)
                        intent.putExtra("REMOTE_SCAN_ID", result?.scanId ?: 0L)
                        
                        // Pass specific AI results
                        Log.d("ScanTeethActivity", "Passing scan results to intent: ${scanData?.toothType}")
                        
                        intent.putExtra("CONDITION", scanData?.conditionTitle ?: "AI Detection Result")
                        intent.putExtra("DESCRIPTION", scanData?.conditionDesc ?: "The AI model has processed the scan for ${scanData?.riskLevel}")
                        intent.putExtra("SEVERITY", scanData?.riskLevel ?: "Moderate")
                        intent.putExtra("RISK_LEVEL", scanData?.riskLevel ?: "Assessing")
                        intent.putExtra("TOOTH_TYPE", scanData?.toothType ?: "Detecting...")
                        intent.putExtra("AFFECTED_AREA", scanData?.affectedArea ?: "Scanning area...")
                        intent.putExtra("AGE_GROUP", scanData?.ageGroup ?: "Middle aged (19-60)")
                        intent.putExtra("CONFIDENCE", scanData?.confidence ?: "Calculating...")
                        
                        // Pass Peptides
                        intent.putStringArrayListExtra(
                            "PEPTIDES",
                            ArrayList(result?.recommendedPeptides ?: listOf())
                        )
                        
                        // Pass Peptide Details from Backend
                        result?.peptideDetails?.let {
                            intent.putExtra("PEPTIDE_DETAILS", HashMap(it))
                        }

                        startActivity(intent)

                    } else {
                        binding.tvAnalyzeText.text = "Run AI Analysis"
                        val errorBody = response.errorBody()?.string()
                        var errorMessage = "Unknown error"
                        
                        try {
                            val errorJson = org.json.JSONObject(errorBody)
                            if (errorJson.has("detail")) {
                                errorMessage = errorJson.getString("detail")
                            } else {
                                errorMessage = errorBody ?: "Unknown error"
                            }
                        } catch (e: Exception) {
                            errorMessage = errorBody ?: "Unknown error"
                        }

                        Toast.makeText(
                            this@ScanTeethActivity,
                            errorMessage,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<ScanResponse>,
                    t: Throwable
                ) {
                    binding.tvAnalyzeText.text = "Run AI Analysis"
                    Toast.makeText(
                        this@ScanTeethActivity,
                        "Connection failed: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Upload failed: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun setupPatientSpinner() {
        val db = DatabaseHelper(this)
        val doctorId = VarnishApplication.getDoctorId() ?: ""
        val cursor = db.getAllPatients(doctorId)
        val patients = ArrayList<String>()
        val idMap = HashMap<Int, Long>()
        val remoteIdMap = HashMap<Int, String>()
        
        patients.add("— Select Patient —")
        idMap[0] = 0L
        remoteIdMap[0] = "0"
        
        var selectedPosition = 0
        var index = 1
        
        if (cursor.moveToFirst()) {
            do {
                val dbId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID))
                val remoteId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PATIENT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
                
                patients.add(name)
                idMap[index] = dbId
                remoteIdMap[index] = remoteId
                
                if (patientId != 0L && dbId == patientId) {
                    selectedPosition = index
                    patientRemoteId = remoteId
                }
                index++
            } while (cursor.moveToNext())
        }
        cursor.close()

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, patients)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPatient.adapter = adapter
        
        if (selectedPosition > 0) {
            binding.spinnerPatient.setSelection(selectedPosition)
            binding.layoutWarning.visibility = android.view.View.GONE
        }

        binding.spinnerPatient.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                patientId = idMap[position] ?: 0L
                patientRemoteId = remoteIdMap[position] ?: "0"
                binding.layoutWarning.visibility = if (patientId == 0L) android.view.View.VISIBLE else android.view.View.GONE
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }
}