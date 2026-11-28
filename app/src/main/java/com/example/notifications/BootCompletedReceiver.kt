package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.CashNestDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val dao = CashNestDatabase.getInstance(context).loanDao()
        val now = System.currentTimeMillis()
        val upcomingLoans = dao.getAllLoansSync().filter { it.reminderAtMillis > now }
        upcomingLoans.forEach { loan ->
          LoanReminderScheduler.scheduleReminder(
            context = context,
            loanId = loan.id,
            personName = loan.personName,
            amount = loan.amount,
            triggerAtMillis = loan.reminderAtMillis,
          )
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
