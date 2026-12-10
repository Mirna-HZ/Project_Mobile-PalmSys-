package com.example.mrn_nabati.Beranda

import android.content.Context.MODE_PRIVATE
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
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mrn_nabati.ProfilActivity
import com.example.mrn_nabati.R
import com.example.mrn_nabati.WebViewActivity
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.databinding.FragmentBerandaBinding
import com.example.mrn_nabati.transaksi.FormTransaksiActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.apply {
            title = "Beranda"
        }

        val sharedPref = requireContext().getSharedPreferences("user_pref", MODE_PRIVATE)
        binding.textHalo.text = "Halo, " + sharedPref.getString("username", "")

        // --- Menu grid ---
        binding.btnMenuCatat.setOnClickListener { pindahTab(R.id.catat) }
        binding.btnMenuKantong.setOnClickListener { pindahTab(R.id.kantong) }
        binding.btnMenuStatistik.setOnClickListener { pindahTab(R.id.statistik) }
        binding.btnMenuAkun.setOnClickListener { pindahTab(R.id.akun) }

        binding.btnMenuGapki.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        binding.btnMenuProfil.setOnClickListener {
            startActivity(Intent(requireContext(), ProfilActivity::class.java))
        }

        binding.rvAktivitas.layoutManager = LinearLayoutManager(requireContext())
    }

    // Data dimuat ulang setiap halaman tampil, supaya hasil tambah/ubah/hapus langsung terlihat
    override fun onResume() {
        super.onResume()
        loadTransaksi()
    }

    // READ: ambil data tabel transaksi dari Supabase
    private fun loadTransaksi() {
        if (!SupabaseApiClient.sudahDiatur) return

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val transaksiList = SupabaseApiClient.transaksiApiService.getTransaksi()

                val adapter = TransaksiAdapter(transaksiList) { selectedItem ->
                    // Ketuk transaksi -> buka form ubah / hapus
                    val intent = Intent(requireContext(), FormTransaksiActivity::class.java)
                    intent.putExtra("id", selectedItem.id ?: 0L)
                    intent.putExtra("jenis", selectedItem.jenis)
                    intent.putExtra("nominal", selectedItem.nominal)
                    intent.putExtra("keterangan", selectedItem.keterangan)
                    startActivity(intent)
                }
                binding.rvAktivitas.adapter = adapter
            } catch (e: Exception) {
                Log.e("Supabase", "Gagal memuat transaksi", e)
                Toast.makeText(requireContext(), "Gagal memuat transaksi: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Memilih menu di Bottom Navigation supaya fragment ikut berganti
    private fun pindahTab(idMenu: Int) {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)
        bottomNav.selectedItemId = idMenu
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
