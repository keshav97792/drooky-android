package com.live.drooky.model

import java.io.Serializable

data class LibraryDetailResponse(
    val body: Body? = null,
    val code: Int? = null,
    val msg: String? = null,
    val success: Int? = null
):Serializable {
    data class Body(
        val category_id: Int? = null,
        val createdAt: String? = null,
        val description: String? = null,
        val fname: String? = null,
        val username: String? = null,
        val folder: ArrayList<Folder>? = null,
        val gram: String? = null,
        val id: Int? = null,
        var isLike: Int? = null,
        val is_visible: Int? = null,
        val license: String? = null,
        val lname: String? = null,
        val price: String? = null,
        val print_material: String? = null,
        val print_type: String? = null,
        val time: String? = null,
        val title: String? = null,
        var totalLikes: Long? = null,
        val updatedAt: String? = null,
        val user_id: Int? = null,
        val author_override: String? = null,
    ):Serializable {
        data class Folder(
            val files: ArrayList<File>? = null,
            val folder_name: String? = null,
            var isSelected: Boolean = false,
            val id: Int? = null
        ):Serializable {
            data class File(
                val bucket: String? = null,
                val file_id: String? = null,
                val mime_type: String? = null,
                val original_name: String? = null,
                val price: String? = null,
                val sha256: Any? = null,
                val storage_key: String? = null,
                val time: String? = null,
                val visibility: String? = null
            ):Serializable
        }
    }
}