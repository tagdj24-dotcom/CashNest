package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC")
  fun getAllTransactions(): Flow<List<TransactionEntity>>

  @Query(
    "SELECT * FROM transactions WHERE timestampMillis >= :startMillis AND timestampMillis < :endMillis ORDER BY timestampMillis DESC"
  )
  fun getTransactionsBetween(startMillis: Long, endMillis: Long): Flow<List<TransactionEntity>>

  @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE isIncome = 1")
  fun getTotalIncome(): Flow<Double>

  @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE isIncome = 0")
  fun getTotalExpense(): Flow<Double>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity): Long

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteTransactionById(id: Long)
}
