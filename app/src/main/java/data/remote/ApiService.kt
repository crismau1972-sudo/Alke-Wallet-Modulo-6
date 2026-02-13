package com.cgatical.alkewallet.data.remote

import com.cgatical.alkewallet.data.model.CreateTransactionRequest
import com.cgatical.alkewallet.data.model.TransactionDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    /**
     * Obtener historial de transacciones desde la API.
     *
     * Ajusta la ruta ("transactions") y el nombre/parámetros de query
     * según la documentación Swagger de tu proyecto.
     *
     * Ejemplo Swagger típico:
     *   GET /transactions?userId=1
     */
    @GET("transactions")
    suspend fun getTransactions(
        @Query("userId") userId: Int
    ): Response<List<TransactionDto>>

    /**
     * Crear una nueva transacción en la API.
     *
     * Ajusta la ruta ("transactions") y el cuerpo según Swagger.
     *
     * Ejemplo Swagger típico:
     *   POST /transactions
     *   Body: { "userId": 1, "type": "DEPOSIT", "amount": 1000.0, "description": "Depósito" }
     */
    @POST("transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequest
    ): Response<TransactionDto>
}
