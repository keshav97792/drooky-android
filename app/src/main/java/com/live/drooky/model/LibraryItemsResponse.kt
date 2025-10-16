package com.live.drooky.model

data class LibraryItemsResponse(
    val body: ArrayList<Body>? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
) {
    data class Body(
        val category_id: Int? = null,
        val createdAt: String? = null,
        val description: String? = null,
        val gram: Int? = null,
        val id: Int? = null,
        var isLike: Int? = null,
        val is_visible: Int? = null,
        val library_images: List<LibraryImage>? = null,
        val folder: List<LibraryDetailResponse.Body.Folder>? = null,
        val license: String? = null,
        val price: String? = null,
        val print_material: String? = null,
        val print_type: String? = null,
        val time: String? = null,
        val title: String? = null,
        var totalLikes: Int? = null,
        val updatedAt: String? = null,
        val user_id: Int? = null
    ) {
        data class LibraryImage(
            val createdAt: String? = null,
            val file: File? = null,
            val file_id: String? = null,
            val id: Int? = null,
            val is_primary: Int? = null,
            val library_id: Int? = null,
            val updatedAt: String? = null
        ) {
            data class File(
                val bucket: String? = null,
                val createdAt: String? = null,
                val id: String? = null,
                val mime_type: String? = null,
                val original_name: String? = null,
                val price: String? = null,
                val sha256: Any? = null,
                val size_bytes: Int? = null,
                val storage_key: String? = null,
                val time: String? = null,
                val updatedAt: String? = null,
                val user_id: Int? = null,
                val visibility: String? = null
            )
        }

    }
}