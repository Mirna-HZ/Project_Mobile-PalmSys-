package com.example.mrn_nabati

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mrn_nabati.data.api.SupabaseApiClient
import com.example.mrn_nabati.data.model.UserModel
import com.example.mrn_nabati.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Email terbawa dari halaman input email
        val email = intent.getStringExtra("email") ?: ""
        binding.etEmail.setText(email)

        binding.btnDaftar.setOnClickListener {
            val nama = binding.etNama.text.toString().trim()
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            if (nama.isEmpty()) {
                binding.etNama.error = "Nama wajib diisi"
            } else if (username.isEmpty()) {
                binding.etUsername.error = "Username wajib diisi"
            } else if (username.contains(" ")) {
                binding.etUsername.error = "Username tidak boleh mengandung spasi"
            } else if (password.isEmpty()) {
                binding.etPassword.error = "Password wajib diisi"
            } else if (password.length < 6) {
                binding.etPassword.error = "Password minimal 6 karakter"
            } else {
                daftarKeSupabase(nama, email, username, password)
            }
        }
    }

    // Insert data register ke tabel mobile.users (password tidak dikirim ke Supabase)
    private fun daftarKeSupabase(nama: String, email: String, username: String, password: String) {
        if (!SupabaseApiClient.sudahDiatur) {
            Toast.makeText(this, "URL dan API key Supabase belum diisi", Toast.LENGTH_LONG).show()
            return
        }

        binding.btnDaftar.isEnabled = false
        binding.btnDaftar.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                val user = UserModel(nama = nama, email = email, username = username)
                val response = SupabaseApiClient.userApiService.tambahUser(user)

                if (response.isSuccessful) {
                    // Password tetap disimpan di perangkat untuk proses login
                    val sharedPref = getSharedPreferences("UserPref", MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("nama", nama)
                    editor.putString("email", email)
                    editor.putString("username", username)
                    editor.putString("password", password)
                    editor.apply()

                    val intent = Intent(this@RegisterActivity, RegisterSuccessActivity::class.java)
                    startActivity(intent)
                    finish()
                } else if (response.code() == 409) {
                    Toast.makeText(this@RegisterActivity, "Email atau username sudah terdaftar", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@RegisterActivity, "Gagal daftar (kode ${response.code()})", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@RegisterActivity, "Gagal terhubung ke server", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnDaftar.isEnabled = true
                binding.btnDaftar.text = "Daftar"
            }
        }
    }
}