package com.example.mywallet.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Transaction::class,
        Label::class,
        Subscribe::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao
}