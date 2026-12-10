package com.example.mrn_nabati.Kantong

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import com.example.mrn_nabati.R
import com.example.mrn_nabati.data.formatRupiah
import com.example.mrn_nabati.data.model.KantongModel
import com.example.mrn_nabati.databinding.ItemKantongBinding

class KantongAdapter(
    context: Context,
    private val kantongList: List<KantongModel>
) : ArrayAdapter<KantongModel>(context, 0, kantongList) {

    // Warna kartu bergantian: plum, ungu, lilac
    private val warnaKartu = listOf(R.color.plum_utama, R.color.ungu_aksen, R.color.lilac)

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding: ItemKantongBinding = ItemKantongBinding.inflate(LayoutInflater.from(context), parent, false)
        val view = binding.root

        val data = kantongList[position]

        binding.textNama.text = data.nama
        binding.textKeterangan.text = data.keterangan ?: ""
        binding.textSaldo.text = formatRupiah(data.saldo)
        binding.cardKantong.setCardBackgroundColor(
            ContextCompat.getColor(context, warnaKartu[position % warnaKartu.size])
        )

        return view
    }
}
