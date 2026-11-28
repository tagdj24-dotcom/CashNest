package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class LoanReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val loanId = intent.getLongExtra(LoanReminderScheduler.EXTRA_LOAN_ID, 0L)
    val personName = intent.getStringExtra(LoanReminderScheduler.EXTRA_PERSON_NAME).orEmpty()
    val amount = intent.getDoubleExtra(LoanReminderScheduler.EXTRA_AMOUNT, 0.0)

    if (personName.isNotBlank() && amount > 0.0) {
      NotificationHelper.showLoanReminderNotification(
        context = context,
        loanId = loanId,
        personName = personName,
        amount = amount,
      )
    }
  }
}
