package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class ContentResponse(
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
        @SerializedName("termsContent")
        val termsContent: String? = null,
        @SerializedName("termsContentSup")
        val termsContentSup: String? = null,
        @SerializedName("dataProt")
        val dataProt: String? = null,
        @SerializedName("dataProtSup")
        val dataProtSup: String? = null
    )
}