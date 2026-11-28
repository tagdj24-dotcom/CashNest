package com.example.data

import com.example.util.endOfTodayMillis
import com.example.util.startOfTodayMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class CashNestRepository(
  private val transactionDao: TransactionDao,
  private val loanDao: LoanDao,
  private val noteDao: NoteDao,
) {
  val totalBalance: Flow<Double> =
    combine(transactionDao.getTotalIncome(), transactionDao.getTotalExpense()) { income, expense ->
      income - expense
    }

  fun observeTodayTransactions(): Flow<List<TransactionEntity>> {
    return transactionDao.getTransactionsBetween(startOfTodayMillis(), endOfTodayMillis())
  }

  val allLoans: Flow<List<LoanEntity>> = loanDao.getAllLoans()

  val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

  suspend fun addTransaction(name: String, amount: Double, isIncome: Boolean): Long {
    return transactionDao.insertTransaction(
      TransactionEntity(
        name = name.trim(),
        amount = amount,
        isIncome = isIncome,
        timestampMillis = System.currentTimeMillis(),
      )
    )
  }

  suspend fun deleteTransaction(id: Long) {
    transactionDao.deleteTransactionById(id)
  }

  suspend fun addLoan(personName: String, amount: Double, reminderAtMillis: Long): Long {
    return loanDao.insertLoan(
      LoanEntity(
        personName = personName.trim(),
        amount = amount,
        reminderAtMillis = reminderAtMillis,
      )
    )
  }

  suspend fun updateLoanReminderTime(loanId: Long, newReminderAtMillis: Long) {
    loanDao.updateLoanReminderTime(loanId, newReminderAtMillis)
  }

  suspend fun deleteLoan(loanId: Long) {
    loanDao.deleteLoanById(loanId)
  }

  suspend fun getAllLoansSync(): List<LoanEntity> = loanDao.getAllLoansSync()

  suspend fun addNote(text: String): Long {
    return noteDao.insertNote(NoteEntity(text = text.trim()))
  }

  suspend fun toggleNoteDone(noteId: Long, isDone: Boolean) {
    noteDao.updateNoteDone(noteId, isDone)
  }

  suspend fun deleteNote(noteId: Long) {
    noteDao.deleteNoteById(noteId)
  }
}
