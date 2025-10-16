package com.live.drooky.model

import java.io.Serializable

data class MyAddressResponse(
    val body: List<Body>? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
):Serializable {
    data class Body(
        val address: String? = null,
        val city: String? = null,
        val country: String? = null,
        val createdAt: String? = null,
        val house_number: String? = null,
        val id: Int? = null,
        val lat: String? = null,
        val lng: String? = null,
        val make_default: Int? = null,
        val postal_code: String? = null,
        val street_name: String? = null,
        val updatedAt: String? = null,
        val user_id: Int? = null
    ):Serializable
}