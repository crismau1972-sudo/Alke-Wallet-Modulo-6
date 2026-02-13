package com.cgatical.alkewallet.data.model

// Cuerpo que se envía en el POST hacia la API para crear una transacción
data class CreateTransactionRequest(
    val userId: Int,
    val type: String,
    val amount: Double,
    val description: String?
)
