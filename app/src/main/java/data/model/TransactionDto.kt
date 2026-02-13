package com.cgatical.alkewallet.data.model

import com.google.gson.annotations.SerializedName

// Modelo remoto que representa una transacción tal como la entrega la API
data class TransactionDto(
    @SerializedName("id")
    val id: String,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("type")
    val type: String,              // "DEPOSIT" / "WITHDRAW"

    @SerializedName("amount")
    val amount: Double,

    @SerializedName("description")
    val description: String?,

    @SerializedName("date")
    val date: String               // Ej: "2024-10-12T10:30:00Z"
)

// =======================
// MAPEADORES DTO ↔ ENTITY
// =======================

fun TransactionDto.toEntity(): Transaction =
    Transaction(
        id = 0, // Room autogenera el ID local
        userId = userId,
        type = type,
        amount = amount,
        description = description ?: "",
        timestamp = System.currentTimeMillis()
    )

fun Transaction.toCreateRequest(): CreateTransactionRequest =
    CreateTransactionRequest(
        userId = userId,
        type = type,
        amount = amount,
        description = description
    )
