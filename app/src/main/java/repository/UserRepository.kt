package com.cgatical.alkewallet.repository

import com.cgatical.alkewallet.data.dao.UserDao
import com.cgatical.alkewallet.data.model.User
import com.cgatical.alkewallet.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val userDao: UserDao,
    private val apiService: ApiService
) {
    suspend fun loginLocal(email: String, password: String): User? {
        return userDao.login(email, password)
    }

    suspend fun register(email: String, password: String, name: String): Result<User> {
        return try {
            val user = User(email = email, password = password, name = name)
            val id = userDao.insertUser(user)
            Result.success(user.copy(id = id.toInt()))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getUserById(userId: Int): Flow<User?> = userDao.getUserById(userId)

    suspend fun updateBalance(userId: Int, newBalance: Double) {
        userDao.updateBalance(userId, newBalance)
    }
}
