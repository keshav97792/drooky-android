package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class NearBySupplierResponse(
    @SerializedName("body")
    val body: List<Body?>? = null,
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("success")
    val success: Int? = null
) {
    data class Body(
        @SerializedName("authKey")
        val authKey: String? = null,
        @SerializedName("business_permit")
        val businessPermit: String? = null,
        @SerializedName("city")
        val city: String? = null,
        @SerializedName("country")
        val country: String? = null,
        @SerializedName("countryCode")
        val countryCode: Int? = null,
        @SerializedName("createdAt")
        val createdAt: String? = null,
        @SerializedName("customerId")
        val customerId: Any? = null,
        @SerializedName("deviceToken")
        val deviceToken: String? = null,
        @SerializedName("deviceType")
        val deviceType: Int? = null,
        @SerializedName("distance")
        val distance: Double? = null,
        @SerializedName("dob")
        val dob: String? = null,
        @SerializedName("email")
        val email: String? = null,
        @SerializedName("fname")
        val fname: String? = null,
        @SerializedName("forgotPassword")
        val forgotPassword: String? = null,
        @SerializedName("house_number")
        val houseNumber: String? = null,
        @SerializedName("id")
        val id: Int? = null,
        @SerializedName("image")
        val image: String? = null,
        @SerializedName("image_ids")
        val imageIds: String? = null,
        @SerializedName("isAdminVerify")
        val isAdminVerify: Int? = null,
        @SerializedName("is_organization_enable")
        val isOrganizationEnable: Int? = null,
        @SerializedName("isStripeConnectApproved")
        val isStripeConnectApproved: Int? = null,
        @SerializedName("isStripeConnected")
        val isStripeConnected: Int? = null,
        @SerializedName("isVerify")
        val isVerify: Int? = null,
        @SerializedName("lat")
        val lat: String? = null,
        @SerializedName("lname")
        val lname: String? = null,
        @SerializedName("lng")
        val lng: String? = null,
        @SerializedName("location")
        val location: String? = null,
        @SerializedName("login")
        val login: String? = null,
        @SerializedName("login_attempt")
        val loginAttempt: Int? = null,
        @SerializedName("login_failed")
        val loginFailed: Int? = null,
        @SerializedName("notificationEnable")
        val notificationEnable: Int? = null,
        @SerializedName("notificationStatus")
        val notificationStatus: Int? = null,
        @SerializedName("organization")
        val organization: Any? = null,
        @SerializedName("otp")
        val otp: Int? = null,
        @SerializedName("password")
        val password: String? = null,
        @SerializedName("phone")
        val phone: String? = null,
        @SerializedName("radius")
        val radius: Int? = null,
        @SerializedName("socialId")
        val socialId: String? = null,
        @SerializedName("socialType")
        val socialType: Int? = null,
        @SerializedName("state")
        val state: String? = null,
        @SerializedName("status")
        val status: Int? = null,
        @SerializedName("streetname")
        val streetname: String? = null,
        @SerializedName("stripeConnectId")
        val stripeConnectId: Any? = null,
        @SerializedName("subscribeToNews")
        val subscribeToNews: String? = null,
        @SerializedName("type")
        val type: Int? = null,
        @SerializedName("upAt")
        val upAt: Int? = null,
        @SerializedName("updatedAt")
        val updatedAt: String? = null,
        @SerializedName("zipcode")
        val zipcode: String? = null
    )
}