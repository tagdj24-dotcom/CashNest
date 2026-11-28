package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CashNestDatabase
import com.example.data.CashNestRepository
import com.example.data.LoanEntity
import com.example.data.NoteEntity
import com.example.data.TransactionEntity
import com.example.notifications.LoanReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val totalBalance: Double = 0.0,
  val todayIncome: Double = 0.0,
  val todayExpense: Double = 0.0,
  val todayTransactions: List<TransactionEntity> = emptyList(),
)

class CashNestViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: CashNestRepository

  init {
    val db = CashNestDatabase.getInstance(application)
    repository = CashNestRepository(db.transactionDao(), db.loanDao(), db.noteDao())
  }

  val homeUiState: StateFlow<HomeUiState> =
    combine(repository.totalBalance, repository.observeTodayTransactions()) { balance, todayList ->
        val todayIncome = todayList.filter { it.isIncome }.sumOf { it.amount }
        val todayExpense = todayList.filter { !it.isIncome }.sumOf { it.amount }
        HomeUiState(
          totalBalance = balance,
          todayIncome = todayIncome,
          todayExpense = todayExpense,
          todayTransactions = todayList,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
      )

  val notes: StateFlow<List<NoteEntity>> =
    repository.allNotes.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val loans: StateFlow<List<LoanEntity>> =
    repository.allLoans.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage

  fun clearSnackbar() {
    _snackbarMessage.value = null
  }

  fun addTransaction(name: String, amount: Double, isIncome: Boolean) {
    viewModelScope.launch {
      repository.addTransaction(name = name, amount = amount, isIncome = isIncome)
      _snackbarMessage.value =
        if (isIncome) "আয় যোগ করা হয়েছে" else "খরচ যোগ করা হয়েছে"
    }
  }

  fun deleteTransaction(id: Long) {
    viewModelScope.launch {
      repository.deleteTransaction(id)
      _snackbarMessage.value = "হিসাব মুছে ফেলা হয়েছে"
    }
  }

  fun addNote(text: String) {
    viewModelScope.launch {
      repository.addNote(text)
      _snackbarMessage.value = "তালিকায় যোগ করা হয়েছে"
    }
  }

  fun toggleNoteDone(note: NoteEntity) {
    viewModelScope.launch {
      repository.toggleNoteDone(note.id, !note.isDone)
    }
  }

  fun deleteNote(noteId: Long) {
    viewModelScope.launch {
      repository.deleteNote(noteId)
      _snackbarMessage.value = "নোট মুছে ফেলা হয়েছে"
    }
  }

  fun addLoan(personName: String, amount: Double, reminderAtMillis: Long) {
    viewModelScope.launch {
      val cleanName = personName.trim()
      val id =
        repository.addLoan(
          personName = cleanName,
          amount = amount,
          reminderAtMillis = reminderAtMillis,
        )
      LoanReminderScheduler.scheduleReminder(
        context = getApplication(),
        loanId = id,
        personName = cleanName,
        amount = amount,
        triggerAtMillis = reminderAtMillis,
      )
      _snackbarMessage.value = "$cleanName-এর রিমাইন্ডার সেভ হয়েছে"
    }
  }

  fun updateLoanReminderTime(loan: LoanEntity, newReminderAtMillis: Long) {
    viewModelScope.launch {
      repository.updateLoanReminderTime(loan.id, newReminderAtMillis)
      LoanReminderScheduler.cancelReminder(getApplication(), loan.id)
      LoanReminderScheduler.scheduleReminder(
        context = getApplication(),
        loanId = loan.id,
        personName = loan.personName,
        amount = loan.amount,
        triggerAtMillis = newReminderAtMillis,
      )
      _snackbarMessage.value = "${loan.personName}-এর সময় বদলানো হয়েছে"
    }
  }

  fun markMoneyReceivedAndDelete(loan: LoanEntity) {
    viewModelScope.launch {
      LoanReminderScheduler.cancelReminder(getApplication(), loan.id)
      repository.deleteLoan(loan.id)
      _snackbarMessage.value = "${loan.personName}-এর টাকা পাওয়া গেছে, তালিকা থেকে মোছা হয়েছে"
    }
  }
}
