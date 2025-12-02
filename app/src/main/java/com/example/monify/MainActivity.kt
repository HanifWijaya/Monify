package com.example.monify

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*


class MainActivity : AppCompatActivity() {

    private val calendar = Calendar.getInstance()
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var sharedPreferences: SharedPreferences
    private val historyList = mutableListOf<HistoryModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("keuanganDB", MODE_PRIVATE)

        // RecyclerView
        val rv = findViewById<RecyclerView>(R.id.rvHistory)
        historyAdapter = HistoryAdapter(historyList)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = historyAdapter

        loadHistory()
        updateSummary()

        val tanggal = findViewById<TextView>(R.id.txtTanggal)
        val btnPrev = findViewById<Button>(R.id.btnPrev)
        val btnNext = findViewById<Button>(R.id.btnNext)

        updateDate(tanggal)

        btnPrev.setOnClickListener {
            calendar.add(Calendar.DATE, -1)
            updateDate(tanggal)
        }

        btnNext.setOnClickListener {
            calendar.add(Calendar.DATE, 1)
            updateDate(tanggal)
        }

        val layoutPerhitungan = findViewById<LinearLayout>(R.id.layoutPerhitungan)
        layoutPerhitungan.setOnClickListener { showFinanceDialog() }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun loadHistory() {
        val json = sharedPreferences.getString("history", null)
        if (!json.isNullOrEmpty()) {
            val type = object : TypeToken<MutableList<HistoryModel>>() {}.type
            val data: MutableList<HistoryModel> = Gson().fromJson(json, type)

            historyList.addAll(data)
            historyAdapter.sortLatest()
        }
    }

    private fun saveHistory(item: HistoryModel) {
        historyAdapter.addItemToTop(item)

        val json = Gson().toJson(historyList)
        sharedPreferences.edit().putString("history", json).apply()

        updateSummary()
    }

    private fun updateDate(tanggal: TextView) {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID"))
        tanggal.text = sdf.format(calendar.time)
    }

    private fun showFinanceDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_finance, null)

        val etIncome = dialogView.findViewById<EditText>(R.id.etIncome)
        val etExpense = dialogView.findViewById<EditText>(R.id.etExpense)
        val tvResult = dialogView.findViewById<TextView>(R.id.tvResult)
        val btnSimpan = dialogView.findViewById<Button>(R.id.btnSimpanFinance)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnSimpan.setOnClickListener {
            val income = etIncome.text.toString().toIntOrNull() ?: 0
            val expense = etExpense.text.toString().toIntOrNull() ?: 0
            val selisih = income - expense

            tvResult.text = "Selisih: ${formatRupiah(selisih)}"

            val item = HistoryModel(
                tanggal = SimpleDateFormat("EEE, dd MMM yyyy", Locale("id", "ID"))
                    .format(calendar.time),
                pemasukan = income,
                pengeluaran = expense,
                selisih = selisih
            )

            saveHistory(item)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun formatRupiah(amount: Int): String {
        val localeID = Locale("id", "ID")
        val format = NumberFormat.getCurrencyInstance(localeID)
        return format.format(amount)
    }

    private fun updateSummary() {
        if (historyList.isNotEmpty()) {
            val lastItem = historyList.first()

            findViewById<TextView>(R.id.txtPemasukan).text = formatRupiah(lastItem.pemasukan)
            findViewById<TextView>(R.id.txtPengeluaran).text = formatRupiah(lastItem.pengeluaran)
            findViewById<TextView>(R.id.txtSelisih).text = formatRupiah(lastItem.selisih)
        } else {
            findViewById<TextView>(R.id.txtPemasukan).text = formatRupiah(0)
            findViewById<TextView>(R.id.txtPengeluaran).text = formatRupiah(0)
            findViewById<TextView>(R.id.txtSelisih).text = formatRupiah(0)
        }
    }
}
