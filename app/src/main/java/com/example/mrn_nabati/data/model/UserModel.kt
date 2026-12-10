package com.example.mrn_nabati.data.model

// Satu baris di tabel mobile.users
data class UserModel(
    val id: Long? = null,
    val nama: String,
    val email: String,
    val username: String,
    val created_at: String? = null
)
