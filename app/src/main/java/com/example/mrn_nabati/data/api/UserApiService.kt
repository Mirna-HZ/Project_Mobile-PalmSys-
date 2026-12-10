package com.example.mrn_nabati.data.api

import com.example.mrn_nabati.data.model.UserModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

// REST API tabel mobile.users
interface UserApiService {

    // POST -> tambah user baru (fitur Register)
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @POST("users")
    suspend fun tambahUser(@Body user: UserModel): Response<Unit>
}
