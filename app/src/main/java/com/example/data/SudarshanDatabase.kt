package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        HoldingEntity::class,
        OrderHistoryEntity::class,
        WatchlistEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SudarshanDatabase : RoomDatabase() {
    abstract fun tradingDao(): TradingDao

    companion object {
        @Volatile
        private var INSTANCE: SudarshanDatabase? = null

        fun getInstance(context: Context): SudarshanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SudarshanDatabase::class.java,
                    "trade_with_sudarshan.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
