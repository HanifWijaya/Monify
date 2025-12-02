package com.example.monify

data class HistoryModel(
    val tanggal: String,
    val pemasukan: Int,
    val pengeluaran: Int,
    val selisih: Int
)