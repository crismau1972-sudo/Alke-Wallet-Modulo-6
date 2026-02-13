package com.cgatical.alkewallet.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.cgatical.alkewallet.data.dao.TransactionDao
import com.cgatical.alkewallet.data.dao.UserDao
import com.cgatical.alkewallet.data.model.Transaction
import com.cgatical.alkewallet.data.model.User

@Database(
    entities = [User::class, Transaction::class],
    version = 2,               // Subo versión porque agregué profileImageUrl en User
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // BD central de la app; acá concentro usuarios + transacciones
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alkewallet_database"
                )
                    // Por ahora dejo migración destructiva para no complicar con scripts
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
