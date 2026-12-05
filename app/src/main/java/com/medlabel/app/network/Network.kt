package com.medlabel.app.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object Network {
    private const val BASE_URL = "https://api.fda.gov/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    val api: MedLabelApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MedLabelApi::class.java)
    }
}