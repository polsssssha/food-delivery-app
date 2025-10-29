package com.fooddelivery.android_app.util

import com.fooddelivery.android_app.data.api.MenuApiClient

object ApiInitializer {
    fun onAppStart(jwtManager: JwtManager) {
        val token = jwtManager.getToken()
        if (token != null) {
            // Восстанавливаем токен в MenuApiClient
            MenuApiClient.updateToken(token)
        }
    }
}