package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [TransactionEntity::class, LoanEntity::class, NoteEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class CashNestDatabase : RoomDatabase() {
  abstract fun transactionDao(): TransactionDao

  abstract fun loanDao(): LoanDao

  abstract fun noteDao(): NoteDao

  companion object {
    @Volatile private var INSTANCE: CashNestDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `notes` (
              `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
              `text` TEXT NOT NULL,
              `isDone` INTEGER NOT NULL,
              `createdAtMillis` INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): CashNestDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                CashNestDatabase::class.java,
                "cashnest_offline_db",
              )
              .addMigrations(MIGRATION_1_2)
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
