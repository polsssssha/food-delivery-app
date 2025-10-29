package com.fooddelivery.android_app.data.model

import com.google.gson.annotations.SerializedName

data class OrderItemDto(
    @SerializedName("menuItemId") val menuItemId: Long,
    @SerializedName("quantity") val quantity: Int
)