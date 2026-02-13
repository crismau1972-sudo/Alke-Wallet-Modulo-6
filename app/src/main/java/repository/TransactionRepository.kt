package com.cgatical.alkewallet.repository

import com.cgatical.alkewallet.data.dao.TransactionDao
import com.cgatical.alkewallet.data.model.Transaction
import com.cgatical.alkewallet.data.model.TransactionDto
import com.cgatical.alkewallet.data.model.CreateTransactionRequest
import com.cgatical.alkewallet.data.model.toEntity
import com.cgatical.alkewallet.data.model.toCreateRequest
import com.cgatical.alkewallet.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao,
    private val apiService: ApiService
) {

    // Me traigo las transacciones del usuario directo desde Room
    fun getTransactionsByUser(userId: Int): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByUser(userId)
    }

    // Listado corto para la pantalla principal (top N movimientos)
    fun getRecentTransactions(userId: Int, limit: Int = 10): Flow<List<Transaction>> {
        return transactionDao.getRecentTransactions(userId, limit)
    }

    // Alta de transacción: primero intento API, si muere guardo local no más
    suspend fun createTransaction(transaction: Transaction): Result<Long> {
        return try {
            // Primero intento dejar la transacción registrada en el backend
            try {
                val request: CreateTransactionRequest = transaction.toCreateRequest()
                val response = apiService.createTransaction(request)

                if (response.isSuccessful) {
                    val body: TransactionDto? = response.body()
                    if (body != null) {
                        // Si la API vuelve bien, piso lo local con lo que manda el server
                        val entityFromApi: Transaction = body.toEntity()
                        val id = transactionDao.insertTransaction(entityFromApi)
                        return Result.success(id)
                    }
                }
                // Si la API responde feo o sin body, caigo al flujo local
            } catch (networkError: Exception) {
                // Si la API se cae, no reviento la app, sigo con Room no más
            }

            // Fallback: persisto la transacción localmente para no perder el movimiento
            val localId = transactionDao.insertTransaction(transaction)
            Result.success(localId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Sync contra backend; si falla, sigo trabajando offline con Room
    suspend fun syncTransactionsFromApi(userId: Int) {
        try {
            // Le pego a la API para traer el historial del usuario
            val response = apiService.getTransactions(userId = userId)

            if (response.isSuccessful) {
                val remoteList: List<TransactionDto> = response.body().orEmpty()
                // Mapeo lo que viene del backend al modelo de Room
                val entities: List<Transaction> = remoteList.map { it.toEntity() }

                // Limpio las transacciones del usuario y cargo lo más fresco
                transactionDao.deleteAllForUser(userId)
                transactionDao.insertAll(entities)
            } else {
                // Si el server responde con error HTTP, por ahora solo lo ignoro y sigo offline
            }
        } catch (e: Exception) {
            // Cualquier problema de red/timeout se queda silenciado para no botar la app
        }
    }
}
