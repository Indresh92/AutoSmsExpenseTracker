package com.devasya.expensetracker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            for (sms in messages) {
                val body = sms.messageBody ?: continue
                val sender = sms.originatingAddress ?: "Bank/UPI"

                val lowerBody = body.lowercase(Locale.getDefault())
                val isDebit = lowerBody.contains("debited") ||
                              lowerBody.contains("spent") ||
                              lowerBody.contains("paid") ||
                              lowerBody.contains("sent") ||
                              lowerBody.contains("withdrawn")

                val isCredit = lowerBody.contains("credited") || lowerBody.contains("received")

                if (isDebit && !isCredit) {
                    val amount = extractAmount(body)
                    if (amount > 0) {
                        saveExpense(context, sender, amount)
                    }
                }
            }
        }
    }

    private fun extractAmount(text: String): Double {
        val pattern = Pattern.compile("(?i)(?:rs\\.?|inr|₹)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)")
        val matcher = pattern.matcher(text)
        if (matcher.find()) {
            val cleanNumber = matcher.group(1)?.replace(",", "")
            return cleanNumber?.toDoubleOrNull() ?: 0.0
        }
        return 0.0
    }

    private fun saveExpense(context: Context, sender: String, amount: Double) {
        val prefs = context.getSharedPreferences("ExpenseData", Context.MODE_PRIVATE)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val month = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())

        val currentDaily = prefs.getFloat("daily_$today", 0f)
        val currentMonthly = prefs.getFloat("monthly_$month", 0f)

        val time = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())
        val oldLogs = prefs.getString("logs_$month", "") ?: ""
        val newEntry = "₹${String.format(Locale.US, "%.2f", amount)}  |  $sender  |  $time\n"

        prefs.edit()
            .putFloat("daily_$today", currentDaily + amount.toFloat())
            .putFloat("monthly_$month", currentMonthly + amount.toFloat())
            .putString("logs_$month", newEntry + oldLogs)
            .apply()
    }
}
