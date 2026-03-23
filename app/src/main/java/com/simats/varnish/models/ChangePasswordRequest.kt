package com.simats.varnish.models

import com.google.gson.annotations.SerializedName

data class ChangePasswordRequest(
    @SerializedName("id") val id: String,
    @SerializedName("old_password") val oldPassword: String,
    @SerializedName("new_password") val newPassword: String
)
