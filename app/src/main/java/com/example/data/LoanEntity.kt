package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "loans")
data class LoanEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val personName: String,
  val amount: Double,
  val reminderAtMillis: Long,
  val createdAtMillis: Long = System.currentTimeMillis(),
)
