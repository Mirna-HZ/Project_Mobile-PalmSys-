package com.example.mrn_nabati.data

import java.util.Locale

// Mengubah angka menjadi teks rupiah, contoh 3780000 -> "Rp3.780.000"
fun formatRupiah(nominal: Long): String {
    return "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", nominal)
}

// Mengubah created_at dari Supabase, contoh "2026-12-10T08:15:00" -> "10 Des 2026"
fun formatTanggal(createdAt: String?): String {
    if (createdAt == null || createdAt.length < 10) return ""
    val bulan = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
    val tahun = createdAt.substring(0, 4)
    val indeksBulan = createdAt.substring(5, 7).toIntOrNull() ?: return createdAt.take(10)
    val hari = createdAt.substring(8, 10).toIntOrNull() ?: return createdAt.take(10)
    return "$hari ${bulan[indeksBulan - 1]} $tahun"
}
