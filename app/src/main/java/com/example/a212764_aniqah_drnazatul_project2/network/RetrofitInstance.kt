package com.example.a212764_aniqah_drnazatul_project2.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    // Biarkan fail ni fokus untuk MockAPI sahaja, sebab data cuaca dah diuruskan oleh WeatherRetrofitInstance!
    private const val MOCK_API_BASE_URL = "https://6a2d7fbe2edd4cb330d13ab6.mockapi.io/api/v1/"

    val trailApi: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(MOCK_API_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}