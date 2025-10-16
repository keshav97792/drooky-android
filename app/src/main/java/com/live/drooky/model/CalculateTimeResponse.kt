package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class CalculateTimeResponse(
    @SerializedName("body")
    val body: Body? = null,
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("success")
    val success: Int? = null
) {
    data class Body(
        @SerializedName("predictPrintTime")
        val predictPrintTime: Double? = null
    )
}