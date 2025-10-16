package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class ResentOtpResponse(
    @SerializedName("body")
    val body: Body? = null,
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("success")
    val success: Int? = null
) {
    class Body
}