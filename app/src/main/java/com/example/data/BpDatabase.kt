package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AccountEntity::class,
        BusinessProfileEntity::class,
        BookingEntity::class,
        ProductEntity::class,
        CommunityPostEntity::class,
        WalletRequestEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BpDatabase : RoomDatabase() {
    abstract fun bpDao(): BpDao

    companion object {
        @Volatile
        private var INSTANCE: BpDatabase? = null

        fun getInstance(context: Context): BpDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BpDatabase::class.java,
                    "bp_v5_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
