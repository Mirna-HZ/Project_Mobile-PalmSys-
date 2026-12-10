package com.example.mrn_nabati.Catat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.R
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.model.TransaksiModel
import com.example.mrn_nabati.databinding.FragmentCatatBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class CatatFragment : Fragment() {
    private var _binding: FragmentCatatBinding? = null
    private val binding get() = _binding!!

    private var jenis = "Pemasukan"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCatatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Catat Transaksi"
        }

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
                simpanTransaksi(TransaksiModel(jenis = jenis, nominal = nominal, keterangan = keterangan))
            }
        }
    }

    // CREATE: tambah data ke tabel transaksi
    private fun simpanTransaksi(transaksi: TransaksiModel) {
        if (!SupabaseApiClient.sudahDiatur) {
            Toast.makeText(requireContext(), "URL dan API key Supabase belum diisi", Toast.LENGTH_LONG).show()
            return
        }

        binding.btnSimpan.isEnabled = false
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseApiClient.transaksiApiService.tambahTransaksi(transaksi)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
                    binding.inputNominal.text.clear()
                    binding.inputKeterangan.text.clear()

                    // Pindah ke Beranda supaya transaksi baru langsung terlihat
                    val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)
                    bottomNav.selectedItemId = R.id.beranda
                } else {
                    Toast.makeText(requireContext(), "Gagal menyimpan (kode ${response.code()})", Toast.LENGTH_SHORT).show()
                    binding.btnSimpan.isEnabled = true
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
                binding.btnSimpan.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
