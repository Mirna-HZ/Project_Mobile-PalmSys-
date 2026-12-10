package com.example.mrn_nabati.Kantong

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.model.KantongModel
import com.example.mrn_nabati.databinding.ActivityFormKantongBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Satu form untuk CREATE (tanpa id) dan UPDATE / DELETE (ada id)
class FormKantongActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormKantongBinding
    private var idKantong = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFormKantongBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Jika ada id, berarti mode ubah: isi form dengan data lama
        idKantong = intent.getLongExtra("id", 0L)
        if (idKantong != 0L) {
            binding.toolbar.title = "Ubah Kantong"
            binding.inputNama.setText(intent.getStringExtra("nama") ?: "")
            binding.inputKeterangan.setText(intent.getStringExtra("keterangan") ?: "")
            binding.inputSaldo.setText(intent.getLongExtra("saldo", 0L).toString())
            binding.btnSimpan.text = "Simpan Perubahan"
            binding.btnHapus.visibility = View.VISIBLE
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.inputNama.text.toString().trim()
            val keterangan = binding.inputKeterangan.text.toString().trim()
            val saldo = binding.inputSaldo.text.toString().toLongOrNull()

            if (nama.isEmpty()) {
                binding.inputNama.error = "Nama kantong belum diisi"
            } else if (saldo == null) {
                binding.inputSaldo.error = "Saldo belum diisi"
            } else {
                val kantong = KantongModel(nama = nama, keterangan = keterangan, saldo = saldo)
                if (idKantong == 0L) tambahKantong(kantong) else ubahKantong(kantong)
            }
        }

        binding.btnHapus.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Kantong")
                .setMessage("Yakin ingin menghapus kantong ini?")
                .setPositiveButton("Hapus") { _, _ -> hapusKantong() }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    // CREATE: tambah data ke tabel kantong
    private fun tambahKantong(kantong: KantongModel) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.kantongApiService.tambahKantong(kantong)
                tampilkanHasil(response.isSuccessful, "Kantong berhasil ditambahkan", response.code())
            } catch (e: Exception) {
                Toast.makeText(this@FormKantongActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // UPDATE: ubah data kantong dengan id = eq.<id>
    private fun ubahKantong(kantong: KantongModel) {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.kantongApiService.ubahKantong("eq.$idKantong", kantong)
                tampilkanHasil(response.isSuccessful, "Kantong berhasil diubah", response.code())
            } catch (e: Exception) {
                Toast.makeText(this@FormKantongActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // DELETE: hapus data kantong dengan id = eq.<id>
    private fun hapusKantong() {
        lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.kantongApiService.hapusKantong("eq.$idKantong")
                tampilkanHasil(response.isSuccessful, "Kantong berhasil dihapus", response.code())
            } catch (e: Exception) {
                Toast.makeText(this@FormKantongActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tampilkanHasil(berhasil: Boolean, pesan: String, kode: Int) {
        if (berhasil) {
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Gagal (kode $kode)", Toast.LENGTH_SHORT).show()
        }
    }
}
