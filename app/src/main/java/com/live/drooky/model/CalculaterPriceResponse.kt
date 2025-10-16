package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class CalculaterPriceResponse(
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
        @SerializedName("basePrice")
        val basePrice: Double? = null,
        @SerializedName("tax_rate")
        val taxRate: Int? = null,
        @SerializedName("totalPrice")
        val totalPrice: Double? = null,
        @SerializedName("shippingFee")
        val shippingFee: Double? = null
    )
}