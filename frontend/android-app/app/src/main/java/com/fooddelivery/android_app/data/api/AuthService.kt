package com.fooddelivery.android_app.data.api

import com.fooddelivery.android_app.data.model.AuthResponse
import com.fooddelivery.android_app.data.model.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>
}