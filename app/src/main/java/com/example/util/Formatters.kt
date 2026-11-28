package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatTaka(amount: Double): String {
  val symbols = DecimalFormatSymbols(Locale.US)
  val formatter =
    if (amount % 1.0 == 0.0) {
      DecimalFormat("#,##0", symbols)
    } else {
      DecimalFormat("#,##0.##", symbols)
    }
  val prefix = if (amount < 0) "-৳ " else "৳ "
  return "$prefix${formatter.format(abs(amount))}"
}

fun formatPlainAmount(amount: Double): String {
  val symbols = DecimalFormatSymbols(Locale.US)
  val formatter =
    if (amount % 1.0 == 0.0) {
      DecimalFormat("0", symbols)
    } else {
      DecimalFormat("0.##", symbols)
    }
  return formatter.format(abs(amount))
}

fun formatTimeOnly(millis: Long): String {
  return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(millis))
}

fun formatDateOnly(millis: Long): String {
  return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}

fun formatDateTime(millis: Long): String {
  return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
}

fun startOfTodayMillis(): Long {
  val cal = Calendar.getInstance()
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  return cal.timeInMillis
}

fun endOfTodayMillis(): Long {
  val cal = Calendar.getInstance()
  cal.set(Calendar.HOUR_OF_DAY, 0)
  cal.set(Calendar.MINUTE, 0)
  cal.set(Calendar.SECOND, 0)
  cal.set(Calendar.MILLISECOND, 0)
  cal.add(Calendar.DAY_OF_YEAR, 1)
  return cal.timeInMillis
}

fun combineDateAndTime(datePickerSelectedUtcMillis: Long, hourOfDay: Int, minute: Int): Long {
  val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
  utcCal.timeInMillis = datePickerSelectedUtcMillis

  val localCal = Calendar.getInstance()
  localCal.set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
  localCal.set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
  localCal.set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
  localCal.set(Calendar.HOUR_OF_DAY, hourOfDay)
  localCal.set(Calendar.MINUTE, minute)
  localCal.set(Calendar.SECOND, 0)
  localCal.set(Calendar.MILLISECOND, 0)
  return localCal.timeInMillis
}

fun todayUtcDateMillis(): Long {
  val localCal = Calendar.getInstance()
  val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
  utcCal.clear()
  utcCal.set(
    localCal.get(Calendar.YEAR),
    localCal.get(Calendar.MONTH),
    localCal.get(Calendar.DAY_OF_MONTH),
  )
  return utcCal.timeInMillis
}
