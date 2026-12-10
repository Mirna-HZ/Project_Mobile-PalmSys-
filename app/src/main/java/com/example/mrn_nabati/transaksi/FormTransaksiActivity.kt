package com.example.mrn_nabati.transaksi

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.model.TransaksiModel
import com.example.mrn_nabati.databinding.ActivityFormTransaksiBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Halaman UPDATE dan DELETE untuk satu transaksi
class FormTransaksiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormTransaksiBinding
    private var idTransaksi = 0L
    private var jenis = "Pemasukan"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormTransaksiBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Data transaksi terbawa dari Beranda
        idTransaksi = intent.getLongExtra("id", 0L)
        jenis = intent.getStringExtra("jenis") ?: "Pemasukan"
        binding.textJenis.text = "Dipilih: $jenis"
        binding.inputNominal.setText(intent.getLongExtra("nominal", 0L).toString())
        binding.inputKeterangan.setText(intent.getStringExtra("keterangan") ?: "")

        binding.btnPemasukan.setOnClickListener {
            jenis = "Pemasukan"
            binding.textJenis.text = "Dipilih: Pemasukan"
        }

        binding.btnPengeluaran.setOnClickListener {
            jenis = "Pengeluaran"
            binding.textJenis.text = "Dipilih: Pengeluaran"
        }

        binding.btnSimpan.setOnClickListener {
            val nominal = binding.inputNominal.text.toString().toLongOrNull()
            val keterangan = binding.inputKeterangan.text.toString().trim()

            if (nominal == null || nominal <= 0) {
                binding.inputNominal.error = "Nominal belum diisi"
            } else if (keterangan.isEmpty()) {
                binding.inputKeterangan.error = "Keterangan belum diisi"
            } else {
                ubahTransaksi(TransaksiModel(jenis = jenis, nominal = nominal, keterangan = keterangan))
            }
        }

        binding.btnHapus.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Transaksi")
                .setMessage("Yakin ingin menghapus transaksi ini?")
                .setPositiveButton("Hapus") { _, _ -> hapusTransaksi() }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    // UPDATE: ubah data transaksi dengan id = eq.<id>
    private fun ubahTransaksi(transaksi: TransaksiModel) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.transaksiApiService.ubahTransaksi("eq.$idTransaksi", transaksi)
                if (response.isSuccessful) {
                    Toast.makeText(this@FormTransaksiActivity, "Transaksi berhasil diubah", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@FormTransaksiActivity, "Gagal mengubah (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@FormTransaksiActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // DELETE: hapus data transaksi dengan id = eq.<id>
    private fun hapusTransaksi() {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.transaksiApiService.hapusTransaksi("eq.$idTransaksi")
                if (response.isSuccessful) {
                    Toast.makeText(this@FormTransaksiActivity, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@FormTransaksiActivity, "Gagal menghapus (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@FormTransaksiActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
