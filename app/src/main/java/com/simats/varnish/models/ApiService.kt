package com.simats.varnish.models

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // ===================== AUTH =====================

    @POST("register")
    fun signupDoctor(
        @Body request: DoctorSignupRequest
    ): Call<SignupResponse>

    @POST("login")
    fun loginDoctor(
        @Body request: DoctorLoginRequest
    ): Call<LoginResponse>

    @FormUrlEncoded
    @POST("forgot-password")
    fun forgotPassword(
        @Field("email") email: String
    ): Call<GenericResponse>

    @FormUrlEncoded
    @POST("verify-otp")
    fun verifyOtp(
        @Field("email") email: String,
        @Field("otp") otp: String,
        @Field("new_password") newPassword: String
    ): Call<GenericResponse>

    @POST("change_password")
    fun changePassword(
        @Body request: ChangePasswordRequest
    ): Call<GenericResponse>

    // ===================== PROFILE =====================

    @FormUrlEncoded
    @POST("get_doctor_profile")
    fun getDoctorProfile(
        @Field("email") email: String
    ): Call<ProfileResponse>

    @Multipart
    @POST("update_doctor_profile")
    fun updateDoctorProfile(
        @Part("id") id: RequestBody,
        @Part("full_name") fullName: RequestBody,
        @Part("email") email: RequestBody,
        @Part("phone_number") phone: RequestBody,
        @Part("specialty") specialty: RequestBody,
        @Part("clinic_name") clinicName: RequestBody,
        @Part("bio") bio: RequestBody? = null,
        @Part("medical_license_number") license: RequestBody? = null,
        @Part profile_image: MultipartBody.Part?
    ): Call<ProfileResponse>

    @Multipart
    @POST("doctors/upload-profile-image/")
    fun uploadProfileImage(
        @Part("email") email: RequestBody,
        @Part file: MultipartBody.Part
    ): Call<UploadImageResponse>

    // ===================== PATIENT =====================

    @POST("add_patient")
    fun addPatient(
        @Body request: PatientRequest
    ): Call<AddPatientResponse>

    // ✅ FIXED: Correct response model
    @PUT("edit_patient/{patient_id}")
    fun updatePatient(
        @Path("patient_id") patientId: String,
        @Body request: EditPatientRequest
    ): Call<ApiResponse>

    @GET("patients")
    fun getPatients(
        @Query("doctor_id") doctorId: String? = null
    ): Call<PatientListResponse>

    @DELETE("delete_patient/{patient_id}")
    fun deletePatient(
        @Path("patient_id") patientId: String
    ): Call<GenericResponse>

    @GET("search_patient")
    fun searchPatients(
        @Query("query") query: String,
        @Query("doctor_id") doctorId: String? = null
    ): Call<PatientListResponse>

    // ===================== SCAN =====================

    @Multipart
    @POST("scan")
    fun uploadScan(
        @Part file: MultipartBody.Part,
        @Part("patient_id") patientId: okhttp3.RequestBody?
    ): Call<ScanResponse>

    @FormUrlEncoded
    @POST("save_scan")
    fun saveScanToServer(
        @Field("patient_id") patientId: String,
        @Field("image_path") imagePath: String,
        @Field("condition_title") conditionTitle: String,
        @Field("condition_desc") conditionDesc: String,
        @Field("severity") severity: String,
        @Field("risk_level") riskLevel: String,
        @Field("tooth_type") toothType: String,
        @Field("affected_area") affectedArea: String,
        @Field("confidence") confidence: String,
        @Field("doctor_comments") doctorComments: String? = null
    ): Call<ApiResponse>
    @DELETE("delete_scan/{scan_id}")
    fun deleteScan(
        @Path("scan_id") scanId: Long
    ): Call<GenericResponse>
    @GET("scans")
    fun getScans(
        @Query("doctor_id") doctorId: String? = null
    ): Call<ScanListResponse>
}