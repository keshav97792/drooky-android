package com.live.drooky.model

data class DiscountResponse(
    val body: Body? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val createdAt: String? = null,
        val description: String? = null,
        val discount_percentage: String? = null,
        val id: Int? = null,
        val maximum_discount: String? = null,
        val notes: String? = null,
        val person_count: Int? = null,
        val remaining_person_count: Int? = null,
        val special_rules: String? = null,
        val updatedAt: String? = null,
        val voucher_code: String? = null
    )
}