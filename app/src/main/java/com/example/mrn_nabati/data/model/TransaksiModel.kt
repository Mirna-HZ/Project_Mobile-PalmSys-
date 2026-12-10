package com.example.mrn_nabati.data.model

// Satu baris di tabel mobile.transaksi
data class TransaksiModel(
    val id: Long? = null,
    val jenis: String,          // "Pemasukan" atau "Pengeluaran"
    val nominal: Long,
    val keterangan: String?,
    val created_at: String? = null
)
