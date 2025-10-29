package com.fooddelivery.android_app.data.model

data class AuthResponse(
    val token: String,
    val email: String,
    val role: String
)