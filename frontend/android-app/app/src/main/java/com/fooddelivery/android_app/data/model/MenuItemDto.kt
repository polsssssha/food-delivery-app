package com.fooddelivery.android_app.data.model

data class MenuItemDto(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Double,
    val category: String,
    val available: Boolean
)