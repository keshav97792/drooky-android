package com.live.drooky.model

import java.io.Serializable

data class BookingHistoryResponse(
    val body: List<Body>? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
):Serializable {
    data class Body(
        val accept_at: Int? = null,
        val address: String? = null,
        val amount: String? = null,
        val base_amount: String? = null,
        val color: String? = null,
        val completed_at: String? = null,
        val courier: String? = null,
        val createdAt: String? = null,
        val delivery_service: String? = null,
        val discount_price: String? = null,
        val facets: String? = null,
        val height: String? = null,
        val id: Int? = null,
        val order_id: String? = null,
        val image: String? = null,
        val infill: String? = null,
        val infill_pattern: String? = null,
        val is_pay: Int? = null,
        val is_rate: Int? = null,
        val lat: String? = null,
        val layer_height: String? = null,
        val length: String? = null,
        val lng: String? = null,
        val notes: String? = null,
        val perimters: String? = null,
        val print_material: String? = null,
        val print_quality: String? = null,
        val print_quantity: String? = null,
        val printer_id: Int? = null,
        val printer_type: String? = null,
        val solid_layer_bottom: String? = null,
        val solid_layer_top: String? = null,
        val status: Int? = null,
        val supplierImage: String? = null,
        val supplierLastname: String? = null,
        val supplierOrganization: String? = null,
        val supplier_id: Int? = null,
        val supplier_is_organization_enable: Int? = null,
        val supplier_service: String? = null,
        val supplierfirstName: String? = null,
        val tracking: String? = null,
        val updatedAt: String? = null,
        val userAddress: Any? = null,
        val userImage: String? = null,
        val userLastname: String? = null,
        val user_id: Int? = null,
        val userfirstName: String? = null,
        val users_printer: UsersPrinter? = null,
        val voucher_code: String? = null,
        val weight: String? = null
    ):Serializable {
        data class UsersPrinter(
            val brand: String? = null,
            val createdAt: String? = null,
            val height: String? = null,
            val id: Int? = null,
            val length: String? = null,
            val model: String? = null,
            val name: String? = null,
            val status: Int? = null,
            val type: String? = null,
            val updatedAt: String? = null,
            val user_id: Int? = null,
            val weight: String? = null
        ):Serializable
    }
}