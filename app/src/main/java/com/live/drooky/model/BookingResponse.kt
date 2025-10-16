package com.live.drooky.model

data class BookingResponse(
    val body: Body? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val address: String? = null,
        val amount: String? = null,
        val base_amount: String? = null,
        val color: String? = null,
        val createdAt: CreatedAt? = null,
        val discount_price: String? = null,
        val facets: String? = null,
        val height: String? = null,
        val id: Int? = null,
        val image: String? = null,
        val infill: String? = null,
        val infill_pattern: String? = null,
        val lat: String? = null,
        val layer_height: String? = null,
        val length: String? = null,
        val lng: String? = null,
        val perimters: String? = null,
        val print_material: String? = null,
        val print_quantity: String? = null,
        val printer_type: String? = null,
        val solid_layer_bottom: String? = null,
        val solid_layer_top: String? = null,
        val updatedAt: UpdatedAt? = null,
        val user_id: Int? = null,
        val voucher_code: String? = null,
        val weight: String? = null
    ) {
        data class CreatedAt(
            val `val`: String? = null
        )

        data class UpdatedAt(
            val `val`: String? = null
        )
    }
}