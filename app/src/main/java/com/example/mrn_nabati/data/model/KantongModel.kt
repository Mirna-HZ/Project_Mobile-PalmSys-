package com.example.mrn_nabati.data.model

// Satu baris di tabel mobile.kantong
data class KantongModel(
    val id: Long? = null,
    val nama: String,
    val keterangan: String?,
    val saldo: Long,
    val created_at: String? = null
)
