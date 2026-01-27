package com.example.sonicflow.domain.repository

interface AuthRepository {
    suspend fun signUp(username: String, password: String): Boolean
    suspend fun signIn(username: String, password: String): Boolean
    fun isUserLoggedIn(): Boolean
    fun logout()
}