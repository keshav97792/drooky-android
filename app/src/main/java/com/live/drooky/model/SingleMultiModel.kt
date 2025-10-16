package com.live.drooky.model

data class SingleMultiModel(
    var printType: String? = null,
    var printMaterial: String? = null,
    var color: String? = null,
    var list: ArrayList<FilamentListResponse.Body> = ArrayList()
)
