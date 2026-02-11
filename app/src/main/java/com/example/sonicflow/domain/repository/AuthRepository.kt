package com.example.sonicflow.domain.repository

import com.example.sonicflow.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signUp(username: String, password: String): Boolean
    suspend fun signIn(username: String, password: String): Boolean
    fun isUserLoggedIn(): Boolean
    fun logout()
    fun getLoggedInUser(): Flow<User?>
}