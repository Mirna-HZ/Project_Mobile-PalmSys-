package com.example.mrn_nabati.Kantong

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.formatRupiah
import com.example.mrn_nabati.databinding.FragmentKantongBinding
import kotlinx.coroutines.launch

class KantongFragment : Fragment() {
    private var _binding: FragmentKantongBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentKantongBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Kantong"
        }

        // CREATE: buka form kosong
        binding.btnTambahKantong.setOnClickListener {
            startActivity(Intent(requireContext(), FormKantongActivity::class.java))
        }
    }

    // Data dimuat ulang setiap halaman tampil, supaya hasil tambah/ubah/hapus langsung terlihat
    override fun onResume() {
        super.onResume()
        loadKantong()
    }

    // READ: ambil data tabel kantong dari Supabase lalu tampilkan di ListView
    private fun loadKantong() {
        if (!SupabaseApiClient.sudahDiatur) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val kantongList = SupabaseApiClient.kantongApiService.getKantong()

                binding.listKantong.adapter = KantongAdapter(requireContext(), kantongList)
                binding.textTotal.text = formatRupiah(kantongList.sumOf { it.saldo })

                // Ketuk kantong -> buka form ubah / hapus
                binding.listKantong.setOnItemClickListener { _, _, position, _ ->
                    val kantong = kantongList[position]
                    val intent = Intent(requireContext(), FormKantongActivity::class.java)
                    intent.putExtra("id", kantong.id ?: 0L)
                    intent.putExtra("nama", kantong.nama)
                    intent.putExtra("keterangan", kantong.keterangan)
                    intent.putExtra("saldo", kantong.saldo)
                    startActivity(intent)
                }
            } catch (e: Exception) {
                Log.e("Supabase", "Gagal memuat kantong", e)
                Toast.makeText(requireContext(), "Gagal memuat kantong: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
