package com.fooddelivery.android_app.data.api

import com.fooddelivery.android_app.data.model.OrderRequest
import com.fooddelivery.android_app.data.model.OrderResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface OrderService {
    @POST("/api/orders")
    suspend fun createOrder(@Body request: OrderRequest): Response<OrderResponse>
}