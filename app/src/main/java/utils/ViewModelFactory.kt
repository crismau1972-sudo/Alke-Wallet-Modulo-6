package com.cgatical.alkewallet.utils

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cgatical.alkewallet.data.database.AppDatabase
import com.cgatical.alkewallet.data.remote.RetrofitClient
import com.cgatical.alkewallet.repository.TransactionRepository
import com.cgatical.alkewallet.repository.UserRepository
import com.cgatical.alkewallet.ui.login.LoginViewModel
import com.cgatical.alkewallet.ui.main.MainViewModel

class ViewModelFactory private constructor(
    private val context: Context
) : ViewModelProvider.Factory {

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        fun getInstance(context: Context): ViewModelFactory {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ViewModelFactory(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val db = AppDatabase.getInstance(context)

        val userDao = db.userDao()
        val transactionDao = db.transactionDao()

        val apiService = RetrofitClient.apiService

        val userRepository = UserRepository(userDao, apiService)
        val transactionRepository = TransactionRepository(transactionDao, apiService)

        @Suppress("UNCHECKED_CAST")
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) -> {
                LoginViewModel(userRepository) as T
            }
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(transactionRepository, userRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
