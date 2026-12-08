package com.devasya.expensetracker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var tvDailyTotal: TextView
    private lateinit var tvMonthlyTotal: TextView
    private lateinit var tvLogs: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 48)
            setBackgroundColor(Color.parseColor("#F5F7FA"))
        }

        val title = TextView(this).apply {
            text = "Auto SMS Expense Tracker"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A1A1A"))
            setPadding(0, 0, 0, 32)
        }
        root.addView(title)

        val dailyLabel = TextView(this).apply {
            text = "AAJ KA KHARCH (TODAY)"
            textSize = 12f
            setTextColor(Color.DKGRAY)
        }
        tvDailyTotal = TextView(this).apply {
            text = "₹ 0.00"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#D93025"))
            setPadding(0, 4, 0, 32)
        }
        root.addView(dailyLabel)
        root.addView(tvDailyTotal)

        val monthlyLabel = TextView(this).apply {
            text = "IS MAHINE KA TOTAL KHARCH"
            textSize = 12f
            setTextColor(Color.DKGRAY)
        }
        tvMonthlyTotal = TextView(this).apply {
            text = "₹ 0.00"
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#1A73E8"))
            setPadding(0, 4, 0, 36)
        }
        root.addView(monthlyLabel)
        root.addView(tvMonthlyTotal)

        val logHeader = TextView(this).apply {
            text = "Auto-Detected Debit SMS:"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, 16)
        }
        root.addView(logHeader)

        val scroll = ScrollView(this)
        tvLogs = TextView(this).apply {
            text = "Abhi tak koi debit SMS detect nahi hua hai..."
            textSize = 14f
            setLineSpacing(12f, 1f)
        }
        scroll.addView(tvLogs)
        root.addView(scroll)

        setContentView(root)
        checkSmsPermission()
    }

    override fun onResume() {
        super.onResume()
        loadTotals()
    }

    private fun checkSmsPermission() {
        val permissions = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.READ_SMS)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, permissions, 101)
        }
    }

    private fun loadTotals() {
        val prefs = getSharedPreferences("ExpenseData", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val month = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        val dailyTotal = prefs.getFloat("daily_$today", 0f)
        val monthlyTotal = prefs.getFloat("monthly_$month", 0f)
        val logs = prefs.getString("logs_$month", "Abhi tak koi debit SMS detect nahi hua hai...")

        tvDailyTotal.text = "₹ ${String.format(Locale.US, "%.2f", dailyTotal)}"
        tvMonthlyTotal.text = "₹ ${String.format(Locale.US, "%.2f", monthlyTotal)}"
        tvLogs.text = logs
    }
}
