package com.fooddelivery.android_app.data.model

data class OrderResponse(
    val orderId: Long,
    val status: String,
    val total: Double
)