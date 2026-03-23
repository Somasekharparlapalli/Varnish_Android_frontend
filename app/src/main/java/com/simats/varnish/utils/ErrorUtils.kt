package com.simats.varnish.utils

import android.widget.EditText
import org.json.JSONArray
import org.json.JSONObject

object ErrorUtils {

    /**
     * Parses FastAPI validation errors and sets the error on corresponding EditText views.
     * 
     * @param errorBody The JSON string containing the error.
     * @param viewMap A map of field names (from 'loc') to EditText views.
     * @param fallbackMessage A message to return if parsing fails.
     * @return A clean error message to display in a Toast, or null if all errors were bound to views.
     */
    fun parseAndShowErrors(
        errorBody: String?,
        viewMap: Map<String, EditText>,
        fallbackMessage: String = "An unknown error occurred"
    ): String {
        if (errorBody.isNullOrEmpty()) return fallbackMessage

        try {
            val errorJson = JSONObject(errorBody)
            
            if (errorJson.has("detail")) {
                val detail = errorJson.get("detail")
                
                // Case 1: detail is a JSON Array (FastAPI validation errors)
                if (detail is JSONArray) {
                    var firstCleanMessage: String? = null
                    
                    for (i in 0 until detail.length()) {
                        val errObj = detail.getJSONObject(i)
                        val locArray = errObj.optJSONArray("loc")
                        var msg = errObj.optString("msg", "")

                        // Clean up "Value error, " prefix from Pydantic 2 if present
                        if (msg.startsWith("Value error, ")) {
                            msg = msg.replace("Value error, ", "")
                        }

                        if (locArray != null && locArray.length() >= 2) {
                            val field = locArray.getString(1) // "email", "password", etc.
                            val view = viewMap[field]
                            
                            if (view != null) {
                                view.error = msg
                                view.requestFocus()
                            } else if (firstCleanMessage == null) {
                                firstCleanMessage = msg
                            }
                        } else if (firstCleanMessage == null) {
                            firstCleanMessage = msg
                        }
                    }
                    return firstCleanMessage ?: "Please correct the errors in the form."
                } 
                // Case 2: detail is a String (General backend error)
                else if (detail is String) {
                    return detail
                }
            } else if (errorJson.has("message")) {
                return errorJson.getString("message")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return fallbackMessage
    }
}
