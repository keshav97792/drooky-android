package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class KeysResponse(
    @SerializedName("body")
    val body: String? = null,
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("success")
    val success: Int? = null
)