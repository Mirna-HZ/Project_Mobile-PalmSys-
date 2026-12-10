package com.example.mrn_nabati.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseApiClient {
    private const val BASE_URL = SupabaseKey.URL + "/rest/v1/"

    // true jika URL dan API key di SupabaseKey.kt sudah diisi
    val sudahDiatur: Boolean
        get() = SupabaseKey.URL.startsWith("https://") && SupabaseKey.API_KEY != "ISI_PUBLISHABLE_KEY"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val userApiService: UserApiService by lazy {
        retrofit.create(UserApiService::class.java)
    }

    val transaksiApiService: TransaksiApiService by lazy {
        retrofit.create(TransaksiApiService::class.java)
    }

    val kantongApiService: KantongApiService by lazy {
        retrofit.create(KantongApiService::class.java)
    }
}
