package com.cgatical.alkewallet.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val email: String,
    val password: String,

    // URL de la foto de perfil; por ahora opcional, le puedo meter un default después
    val profileImageUrl: String? = null,

    // Mantengo el saldo acá para tener todo el estado del usuario en un solo lado
    val balance: Double = 0.0
)
