package com.example.mrn_nabati.Beranda

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mrn_nabati.R
import com.example.mrn_nabati.data.formatRupiah
import com.example.mrn_nabati.data.formatTanggal
import com.example.mrn_nabati.data.model.TransaksiModel
import com.example.mrn_nabati.databinding.ItemTransaksiBinding

class TransaksiAdapter(
    private val transaksiList: List<TransaksiModel>,
    private val onItemClick: (TransaksiModel) -> Unit
) : RecyclerView.Adapter<TransaksiAdapter.TransaksiViewHolder>() {

    inner class TransaksiViewHolder(val binding: ItemTransaksiBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransaksiViewHolder {
        val binding = ItemTransaksiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TransaksiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransaksiViewHolder, position: Int) {
        val item = transaksiList[position]
        val pemasukan = item.jenis == "Pemasukan"

        with(holder.binding) {
            textJudul.text = item.keterangan ?: item.jenis
            textKeterangan.text = "${item.jenis}, ${formatTanggal(item.created_at)}"

            // Pemasukan diberi tanda + dan warna ungu, pengeluaran tanda -
            if (pemasukan) {
                textNominal.text = "+" + formatRupiah(item.nominal)
                textNominal.setTextColor(ContextCompat.getColor(root.context, R.color.ungu_aksen))
            } else {
                textNominal.text = "-" + formatRupiah(item.nominal)
                textNominal.setTextColor(ContextCompat.getColor(root.context, R.color.teks_utama))
            }

            root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun getItemCount(): Int = transaksiList.size
}
