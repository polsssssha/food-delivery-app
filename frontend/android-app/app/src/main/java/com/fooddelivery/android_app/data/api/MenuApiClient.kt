package com.fooddelivery.android_app.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object MenuApiClient {
    private const val BASE_URL = "http://10.0.2.2:8082/"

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

    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(createOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private var _service: MenuService? = null

    val service: MenuService
        get() {
            if (_service == null) {
                _service = createRetrofit().create(MenuService::class.java)
            }
            return _service!!
        }

    fun updateToken(newToken: String?) {
        authToken = newToken
        _service = null
    }
}