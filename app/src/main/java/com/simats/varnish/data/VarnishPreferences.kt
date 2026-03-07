package com.simats.varnish.data

import android.content.Context
import android.content.SharedPreferences

class VarnishPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) {
        prefs.edit().putString("auth_token", token).apply()
    }

    fun getAuthToken(): String? {
        return prefs.getString("auth_token", null)
    }

    fun saveDoctorId(id: String) {
        prefs.edit().putString("doctor_id", id).apply()
    }

    fun getDoctorId(): String? {
        return prefs.getString("doctor_id", null)
    }
}
