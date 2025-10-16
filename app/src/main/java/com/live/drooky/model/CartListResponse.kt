package com.live.drooky.model


import com.google.gson.annotations.SerializedName

data class CartListResponse(
    @SerializedName("body")
    val body: ArrayList<Body>? = null,
    @SerializedName("code")
    val code: Int? = null,
    @SerializedName("msg")
    val msg: String? = null,
    @SerializedName("success")
    val success: Int? = null
) {
    data class Body(
        @SerializedName("cartDetail")
        val cartDetail: ArrayList<CartDetail>? = null,
        @SerializedName("fname")
        val fname: String? = null,
        @SerializedName("lname")
        val lname: String? = null,
        @SerializedName("supplier_id")
        val supplierId: Int? = null,
        var isSelected: Boolean = false,
        var author_override: String? = null,
        var username: String? = null
    ) {
        data class CartDetail(
            @SerializedName("amount")
            val amount: Double? = null,
            @SerializedName("createdAt")
            val createdAt: String? = null,
            @SerializedName("id")
            val id: Int? = null,
            @SerializedName("image")
            val image: String? = null,
            @SerializedName("library")
            val library: Library? = null,
            @SerializedName("library_id")
            val libraryId: Int? = null,
            @SerializedName("print_setting")
            val printSetting: String? = null,
            @SerializedName("quality")
            val quality: Int? = null,
            @SerializedName("supplier_id")
            val supplierId: Int? = null,
            @SerializedName("updatedAt")
            val updatedAt: String? = null,
            @SerializedName("user_id")
            val userId: Int? = null,
            var isSelected: Boolean= false,
        ) {
            data class Library(
                @SerializedName("category_id")
                val categoryId: Int? = null,
                @SerializedName("createdAt")
                val createdAt: String? = null,
                @SerializedName("description")
                val description: String? = null,
                @SerializedName("gram")
                val gram: Int? = null,
                @SerializedName("id")
                val id: Int? = null,
                @SerializedName("is_visible")
                val isVisible: Int? = null,
                @SerializedName("library_images")
                val libraryImages: List<LibraryImage?>? = null,
                @SerializedName("license")
                val license: String? = null,
                @SerializedName("price")
                val price: String? = null,
                @SerializedName("print_material")
                val printMaterial: String? = null,
                @SerializedName("print_type")
                val printType: String? = null,
                @SerializedName("time")
                val time: String? = null,
                @SerializedName("title")
                val title: String? = null,
                @SerializedName("updatedAt")
                val updatedAt: String? = null,
                @SerializedName("user_id")
                val userId: Int? = null,
                val author_override: String? = null,
            ) {
                data class LibraryImage(
                    @SerializedName("createdAt")
                    val createdAt: String? = null,
                    @SerializedName("file_id")
                    val fileId: String? = null,
                    @SerializedName("id")
                    val id: Int? = null,
                    @SerializedName("is_primary")
                    val isPrimary: Int? = null,
                    @SerializedName("library_id")
                    val libraryId: Int? = null,
                    @SerializedName("updatedAt")
                    val updatedAt: String? = null
                )
            }
        }
    }
}