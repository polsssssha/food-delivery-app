package com.fooddelivery.android_app.data.api

import com.fooddelivery.android_app.data.model.MenuItemDto
import retrofit2.Response
import retrofit2.http.GET

interface MenuService {
    @GET("/api/menu")
    suspend fun getMenu(): Response<List<MenuItemDto>>
}