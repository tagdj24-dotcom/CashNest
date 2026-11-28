package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val amount: Double,
  val isIncome: Boolean,
  val timestampMillis: Long = System.currentTimeMillis(),
)
