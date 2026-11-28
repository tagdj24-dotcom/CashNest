package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object LoanReminderScheduler {
  const val EXTRA_LOAN_ID = "extra_loan_id"
  const val EXTRA_PERSON_NAME = "extra_person_name"
  const val EXTRA_AMOUNT = "extra_amount"

  fun canScheduleExactAlarms(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun scheduleReminder(
    context: Context,
    loanId: Long,
    personName: String,
    amount: Double,
    triggerAtMillis: Long,
  ) {
    if (triggerAtMillis <= System.currentTimeMillis()) return

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, loanId, personName, amount)

    if (canScheduleExactAlarms(context)) {
      alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    } else {
      alarmManager.setAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        triggerAtMillis,
        pendingIntent,
      )
    }
  }

  fun cancelReminder(context: Context, loanId: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, LoanReminderReceiver::class.java)
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        loanId.toInt(),
        intent,
        PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
      )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  private fun buildPendingIntent(
    context: Context,
    loanId: Long,
    personName: String,
    amount: Double,
  ): PendingIntent {
    val intent =
      Intent(context, LoanReminderReceiver::class.java).apply {
        putExtra(EXTRA_LOAN_ID, loanId)
        putExtra(EXTRA_PERSON_NAME, personName)
        putExtra(EXTRA_AMOUNT, amount)
      }
    return PendingIntent.getBroadcast(
      context,
      loanId.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
