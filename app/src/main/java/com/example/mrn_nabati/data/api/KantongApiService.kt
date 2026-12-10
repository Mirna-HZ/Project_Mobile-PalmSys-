package com.example.mrn_nabati.data.api

import com.example.mrn_nabati.data.model.KantongModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// REST API tabel mobile.kantong
interface KantongApiService {

    // GET -> ambil semua kantong
    @Headers("Accept-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @GET("kantong?order=id.asc")
    suspend fun getKantong(): List<KantongModel>

    // POST -> tambah kantong
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @POST("kantong")
    suspend fun tambahKantong(@Body kantong: KantongModel): Response<Unit>

    // PATCH -> ubah kantong dengan id "eq.<id>"
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @PATCH("kantong")
    suspend fun ubahKantong(@Query("id") id: String, @Body kantong: KantongModel): Response<Unit>

    // DELETE -> hapus kantong dengan id "eq.<id>"
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @DELETE("kantong")
    suspend fun hapusKantong(@Query("id") id: String): Response<Unit>
}
