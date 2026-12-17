package com.example.mrn_nabati.Catat

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.R
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.model.TransaksiModel
import com.example.mrn_nabati.databinding.FragmentCatatBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch
import android.Manifest

class CatatFragment : Fragment() {
    private var _binding: FragmentCatatBinding? = null
    private val binding get() = _binding!!

    private var jenis = "Pemasukan"

    // Pertemuan 14: foto struk
    private var currentPhotoUri: Uri? = null
    private val cameraLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            currentPhotoUri?.let { uri ->
                binding.ivStruk.setImageURI(uri)
                Toast.makeText(
                    context, "Foto struk tersimpan di galeri",
                    Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) openCamera() else Toast.makeText(context, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
    }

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

        binding.btnFotoStruk.setOnClickListener {
            if (hasCameraPermission()) openCamera()
            else permissionLauncher.launch(
                Manifest.permission.CAMERA)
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
                    binding.ivStruk.setImageDrawable(null)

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
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
    }

    private fun openCamera() {
        val intent = Intent(
            MediaStore.ACTION_IMAGE_CAPTURE)
        currentPhotoUri = createGalleryPhotoUri()
        intent.putExtra(MediaStore.EXTRA_OUTPUT,
            currentPhotoUri)
        cameraLauncher.launch(intent)
    }

    // Foto disimpan ke galeri, folder Pictures/PalmSys
    private fun createGalleryPhotoUri(): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME,
                "STRUK_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/PalmSys")
        }
        return requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw RuntimeException("Gagal membuat URI MediaStore")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
