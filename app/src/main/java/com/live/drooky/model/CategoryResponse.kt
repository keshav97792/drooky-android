package com.live.drooky.model

data class CategoryResponse(
    val body: ArrayList<Body>? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val createdAt: String? = null,
        val id: Int? = null,
        val name: String? = null,
        val status: Int? = null,
        var isSelected: Boolean = false,
        val updatedAt: String? = null
    )
}