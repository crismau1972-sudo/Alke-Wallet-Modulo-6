package com.cgatical.alkewallet.data.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.cgatical.alkewallet.data.database.AppDatabase
import com.cgatical.alkewallet.data.model.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TransactionDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setup() {
        // BD en memoria para test; acá no toco el archivo real
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .build()

        dao = db.transactionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun insert_and_read_transactions() = runBlocking {
        val tx = Transaction(
            userId = 1,
            type = "DEPOSIT",
            amount = 1000.0,
            description = "Test"
        )

        dao.insertTransaction(tx)

        val list = dao.getTransactionsByUser(1).first()
        assertEquals(1, list.size)
        assertEquals(1000.0, list[0].amount, 0.0)
    }
}
