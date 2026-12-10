package com.example.mrn_nabati.data.api

import com.example.mrn_nabati.data.model.TransaksiModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

// REST API tabel mobile.transaksi
// GET memakai header Accept-Profile, POST/PATCH/DELETE memakai Content-Profile (sesuai materi)
interface TransaksiApiService {

    // GET -> ambil semua transaksi, yang terbaru di atas
    @Headers("Accept-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @GET("transaksi?order=id.desc")
    suspend fun getTransaksi(): List<TransaksiModel>

    // POST -> tambah transaksi
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @POST("transaksi")
    suspend fun tambahTransaksi(@Body transaksi: TransaksiModel): Response<Unit>

    // PATCH -> ubah transaksi, id diisi "eq.<id>" (contoh "eq.3" artinya id sama dengan 3)
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @PATCH("transaksi")
    suspend fun ubahTransaksi(@Query("id") id: String, @Body transaksi: TransaksiModel): Response<Unit>

    // DELETE -> hapus transaksi dengan id "eq.<id>"
    @Headers("Content-Profile: mobile", "apikey: " + SupabaseKey.API_KEY)
    @DELETE("transaksi")
    suspend fun hapusTransaksi(@Query("id") id: String): Response<Unit>
}
