package com.example.rmp_zd7_v8_savitsin

import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// Интерфейс для получения случайного изображения через API
interface FurnitureApi {
    @GET("200/300")
    suspend fun getRandomImage(): Response<Unit>
}

// Клиент для работы с API
object ApiClient {
    val api: FurnitureApi = Retrofit.Builder()
        .baseUrl("https://picsum.photos/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FurnitureApi::class.java)
}