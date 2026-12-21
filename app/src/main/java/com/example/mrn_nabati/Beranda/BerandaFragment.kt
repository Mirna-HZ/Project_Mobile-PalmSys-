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
import com.example.mrn_nabati.data.model.TransaksiModel
import com.google.android.material.tabs.TabLayout
import com.example.mrn_nabati.data.formatRupiah
import com.example.mrn_nabati.data.formatTanggal
import com.example.mrn_nabati.databinding.BottomSheetTransaksiBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class BerandaFragment : Fragment() {
    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!

    // Pertemuan 15: menyimpan semua transaksi dari Supabase sebelum disaring tab
    private var semuaTransaksi: List<TransaksiModel> = listOf()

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

        binding.tabAktivitas.addTab(binding.tabAktivitas.newTab().setText("Semua"))
        binding.tabAktivitas.addTab(binding.tabAktivitas.newTab().setText("Pemasukan"))
        binding.tabAktivitas.addTab(binding.tabAktivitas.newTab().setText("Pengeluaran"))

        binding.tabAktivitas.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tampilkanDaftar()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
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
                semuaTransaksi = SupabaseApiClient.transaksiApiService.getTransaksi()
                tampilkanDaftar()
            } catch (e: Exception) {
                Log.e("Supabase", "Gagal memuat transaksi", e)
                Toast.makeText(requireContext(), "Gagal memuat transaksi: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Pertemuan 15: menampilkan transaksi sesuai tab yang dipilih
    private fun tampilkanDaftar() {
        val daftar = when (binding.tabAktivitas.selectedTabPosition) {
            1 -> semuaTransaksi.filter { it.jenis == "Pemasukan" }
            2 -> semuaTransaksi.filter { it.jenis == "Pengeluaran" }
            else -> semuaTransaksi
        }

        val adapter = TransaksiAdapter(daftar) { selectedItem ->
            // Pertemuan 15: ketuk transaksi -> muncul Bottom Sheet detail
            tampilkanBottomSheet(selectedItem)
        }
        binding.rvAktivitas.adapter = adapter
    }

    // Pertemuan 15: Bottom Sheet berisi detail transaksi
    private fun tampilkanBottomSheet(item: TransaksiModel) {
        val dialog = BottomSheetDialog(requireContext())
        val sheetBinding = BottomSheetTransaksiBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        sheetBinding.textJenisSheet.text = item.jenis
        sheetBinding.textNominalSheet.text = formatRupiah(item.nominal)
        sheetBinding.textKeteranganSheet.text = item.keterangan ?: "-"
        sheetBinding.textTanggalSheet.text = formatTanggal(item.created_at)

        sheetBinding.btnTutupSheet.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnUbahSheet.setOnClickListener {
            dialog.dismiss()
            val intent = Intent(requireContext(), FormTransaksiActivity::class.java)
            intent.putExtra("id", item.id ?: 0L)
            intent.putExtra("jenis", item.jenis)
            intent.putExtra("nominal", item.nominal)
            intent.putExtra("keterangan", item.keterangan)
            startActivity(intent)
        }

        dialog.show()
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
