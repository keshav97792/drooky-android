package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class ImpressionModel(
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
        @SerializedName("id")
        val id: Int? = null,
        @SerializedName("imp")
        val imp: String? = null,
        @SerializedName("impSup")
        val impSup: String? = null
    )
}