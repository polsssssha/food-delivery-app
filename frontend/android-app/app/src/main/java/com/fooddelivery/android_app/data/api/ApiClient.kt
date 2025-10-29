package com.fooddelivery.android_app.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private const val AUTH_BASE_URL = "http://10.0.2.2:8080/"
    private const val MENU_BASE_URL = "http://10.0.2.2:8082/"
    private const val ORDER_BASE_URL = "http://10.0.2.2:8083/"

    private var authToken: String? = null

    private fun createOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                var request = chain.request()
                if (authToken != null) {
                    request = request.newBuilder()
                        .addHeader("Authorization", "Bearer $authToken")
                        .build()
                }
                chain.proceed(request)
            }
            .build()
    }

    private fun createRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private var _authService: AuthService? = null
    val authService: AuthService
        get() {
            if (_authService == null) {
                _authService = createRetrofit(AUTH_BASE_URL).create(AuthService::class.java)
            }
            return _authService!!
        }

    private var _menuService: MenuService? = null
    val menuService: MenuService
        get() {
            if (_menuService == null) {
                _menuService = createRetrofit(MENU_BASE_URL).create(MenuService::class.java)
            }
            return _menuService!!
        }

    private var _orderService: OrderService? = null
    val orderService: OrderService
        get() {
            if (_orderService == null) {
                _orderService = createRetrofit(ORDER_BASE_URL).create(OrderService::class.java)
            }
            return _orderService!!
        }

    fun updateToken(newToken: String?) {
        authToken = newToken
        _authService = null
        _menuService = null
        _orderService = null
    }
}