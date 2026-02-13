package com.cgatical.alkewallet.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cgatical.alkewallet.data.model.Transaction
import com.cgatical.alkewallet.repository.TransactionRepository
import com.cgatical.alkewallet.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainViewModel(
    private val transactionRepository: TransactionRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    // Estado reactivo con todos los movimientos del usuario
    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    val transactions: StateFlow<List<Transaction>> = _transactions

    // Saldo actual que muestro en la pantalla principal
    private val _balance = MutableStateFlow(0.0)
    val balance: StateFlow<Double> = _balance

    // Nombre del usuario logueado, para el saludo
    private val _userName = MutableStateFlow("Usuario")
    val userName: StateFlow<String> = _userName

    // Canal corto para tirar mensajes de error hacia la UI
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Dejo cacheado el usuario logueado para no andar pasando el id por todos lados
    private var currentUserId: Int? = null

    fun setCurrentUser(userId: Int) {
        if (currentUserId == userId) return
        currentUserId = userId

        // Me suscribo a los cambios de transacciones de este usuario en Room
        viewModelScope.launch {
            transactionRepository
                .getTransactionsByUser(userId)
                .collectLatest { list ->
                    _transactions.value = list
                }
        }

        // También escucho cambios del usuario para actualizar saldo y nombre
        viewModelScope.launch {
            userRepository.getUserById(userId).collectLatest { user ->
                user?.let {
                    _balance.value = it.balance
                    _userName.value = it.name
                }
            }
        }
    }

    // Intento sincronizar contra la API; si falla, sigo mostrando solo datos locales
    fun syncWithServer() {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            try {
                transactionRepository.syncTransactionsFromApi(userId)
            } catch (e: Exception) {
                _errorMessage.value =
                    "Servicio está caído, sigo mostrando solo lo que tengo guardado"
            }
        }
    }

    // Crea un movimiento y ajusta el saldo en memoria + BD local
    fun createTransaction(type: String, amount: Double, description: String) {
        val userId = currentUserId ?: return

        viewModelScope.launch {
            val transaction = Transaction(
                userId = userId,
                type = type,
                amount = amount,
                description = description
            )

            val result = transactionRepository.createTransaction(transaction)
            if (result.isSuccess) {
                // Acá calculo el nuevo saldo y lo sincronizo con Room
                val delta = if (type == "DEPOSIT") amount else -amount
                val newBalance = _balance.value + delta
                _balance.value = newBalance

                try {
                    userRepository.updateBalance(userId, newBalance)
                } catch (e: Exception) {
                    _errorMessage.value = "Error al actualizar el saldo en la BD local"
                }
            } else {
                _errorMessage.value = "No se pudo registrar la transacción, revisar logs"
            }
        }
    }

    // Limpio el mensaje para no repetir el mismo Toast
    fun clearError() {
        _errorMessage.value = null
    }
}
