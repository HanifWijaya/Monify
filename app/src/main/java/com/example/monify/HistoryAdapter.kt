package com.example.monify

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.*

class HistoryAdapter(private val items: MutableList<HistoryModel>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtTanggal: TextView = view.findViewById(R.id.txtItemTanggal)
        val txtDetail: TextView = view.findViewById(R.id.txtItemDetail)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.txtTanggal.text = item.tanggal
        holder.txtDetail.text =
            "Pemasukan: ${formatRupiah(item.pemasukan)} | " +
                    "Pengeluaran: ${formatRupiah(item.pengeluaran)} | " +
                    "Selisih: ${formatRupiah(item.selisih)}"
    }

    override fun getItemCount(): Int = items.size

    fun addItemToTop(item: HistoryModel) {
        items.add(0, item)
        notifyItemInserted(0)
    }

    fun sortLatest() {
        items.sortByDescending { it.tanggal }
        notifyDataSetChanged()
    }

    private fun formatRupiah(amount: Int): String {
        val localeID = Locale("id", "ID")
        val format = NumberFormat.getCurrencyInstance(localeID)
        return format.format(amount)
    }
}
