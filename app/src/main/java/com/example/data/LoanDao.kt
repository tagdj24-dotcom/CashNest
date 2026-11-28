package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanDao {
  @Query("SELECT * FROM loans ORDER BY reminderAtMillis ASC")
  fun getAllLoans(): Flow<List<LoanEntity>>

  @Query("SELECT * FROM loans ORDER BY reminderAtMillis ASC")
  suspend fun getAllLoansSync(): List<LoanEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLoan(loan: LoanEntity): Long

  @Query("UPDATE loans SET reminderAtMillis = :reminderAtMillis WHERE id = :id")
  suspend fun updateLoanReminderTime(id: Long, reminderAtMillis: Long)

  @Query("DELETE FROM loans WHERE id = :id")
  suspend fun deleteLoanById(id: Long)
}
