package com.example

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CashNestDatabase
import com.example.data.CashNestRepository
import com.example.notifications.LoanReminderReceiver
import com.example.notifications.LoanReminderScheduler
import com.example.util.formatPlainAmount
import com.example.util.formatTaka
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  private lateinit var db: CashNestDatabase
  private lateinit var repository: CashNestRepository

  @Before
  fun setup() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db =
      Room.inMemoryDatabaseBuilder(context, CashNestDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    repository = CashNestRepository(db.transactionDao(), db.loanDao(), db.noteDao())
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `app name is CashNest`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CashNest", appName)
  }

  @Test
  fun `formatters display clean taka amounts`() {
    assertEquals("৳ 5,000", formatTaka(5000.0))
    assertEquals("5000", formatPlainAmount(5000.0))
    assertEquals("250.5", formatPlainAmount(250.5))
  }

  @Test
  fun `repository tracks balance and today transactions offline`() = runTest {
    repository.addTransaction("ধান বিক্রি", 5000.0, isIncome = true)
    repository.addTransaction("সার কেনা", 1200.0, isIncome = false)

    val balance = repository.totalBalance.first()
    val today = repository.observeTodayTransactions().first()

    assertEquals(3800.0, balance, 0.01)
    assertEquals(2, today.size)
  }

  @Test
  fun `repository adds ticks and deletes bazar list notes`() = runTest {
    val noteId = repository.addNote("চাল ৫ কেজি, ডাল ১ কেজি")
    val initialNotes = repository.allNotes.first()
    assertEquals(1, initialNotes.size)
    assertEquals(false, initialNotes.first().isDone)

    repository.toggleNoteDone(noteId, true)
    assertTrue(repository.allNotes.first().first().isDone)

    repository.deleteNote(noteId)
    assertTrue(repository.allNotes.first().isEmpty())
  }

  @Test
  fun `repository adds updates and deletes loans`() = runTest {
    val initialTime = System.currentTimeMillis() + 3_600_000L
    val id = repository.addLoan("রহিম", 5000.0, initialTime)
    assertEquals(1, repository.allLoans.first().size)

    val newTime = initialTime + 1_800_000L
    repository.updateLoanReminderTime(id, newTime)
    assertEquals(newTime, repository.allLoans.first().first().reminderAtMillis)

    repository.deleteLoan(id)
    assertTrue(repository.allLoans.first().isEmpty())
  }

  @Test
  fun `loan reminder receiver posts expected Bengali notification copy`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val app = shadowOf(context as android.app.Application)
    app.grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)

    val intent =
      Intent(context, LoanReminderReceiver::class.java).apply {
        putExtra(LoanReminderScheduler.EXTRA_LOAN_ID, 42L)
        putExtra(LoanReminderScheduler.EXTRA_PERSON_NAME, "রহিম")
        putExtra(LoanReminderScheduler.EXTRA_AMOUNT, 5000.0)
      }

    LoanReminderReceiver().onReceive(context, intent)

    val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val shadowNm = shadowOf(nm)
    val notifications = shadowNm.allNotifications
    assertEquals(1, notifications.size)
    val extras = notifications[0].extras
    assertEquals("টাকা নেওয়ার সময় হয়েছে", extras.getString("android.title"))
    assertEquals("রহিম-এর কাছ থেকে 5000 টাকা ফেরত নেওয়ার সময় হয়েছে", extras.getString("android.text"))
  }
}
