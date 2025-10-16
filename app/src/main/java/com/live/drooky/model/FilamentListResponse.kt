package com.live.drooky.model

data class FilamentListResponse(
    val body: List<Body>? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val brand: String? = null,
        val color: String? = null,
        val color2: String? = null,
        val color_description: String? = null,
        val createdAt: String? = null,
        val description: String? = null,
        val eur_price: String? = null,
        val id: Int? = null,
        val material_type: String? = null,
        val model_name: String? = null,
        val printer_type: String? = null,
        val transparency: String? = null,
        val updatedAt: String? = null,
        val usd_price: String? = null,
        val weight_g: String? = null
    )
}