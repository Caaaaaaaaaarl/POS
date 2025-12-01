package com.example.busolvepos.data

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [DailyOrder::class, OrderItem::class], version = 2) // bumped version
abstract class AppDatabase : RoomDatabase() {
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // Migration from version 1 → 2
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add new columns with default values
                database.execSQL("ALTER TABLE daily_orders ADD COLUMN served INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE daily_orders ADD COLUMN paymentMethod TEXT NOT NULL DEFAULT 'Cash'")
                database.execSQL("ALTER TABLE daily_orders ADD COLUMN diningOption TEXT NOT NULL DEFAULT 'Dine In'")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pos_database"
                )
                    .addMigrations(MIGRATION_1_2) // register migration
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}