package com.example.sonicflow.data.repository

import android.content.Context
import com.example.sonicflow.data.dataSources.local.room.dao.UserDao
import com.example.sonicflow.data.dataSources.local.room.entities.UserEntity
import com.example.sonicflow.domain.model.User
import com.example.sonicflow.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlinx.coroutines.flow.map
import com.example.sonicflow.data.dataSources.local.room.entities.toDomain
class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    @ApplicationContext private val context: Context
) : AuthRepository {

    private val prefs = context.getSharedPreferences("sonic_prefs", Context.MODE_PRIVATE)

    override suspend fun signUp(username: String, password: String): Boolean {
        userDao.insertUser(UserEntity(username = username, password = password))
        prefs.edit().putBoolean("is_logged_in", true).apply()
        return true
    }

    override suspend fun signIn(username: String, password: String): Boolean {
        val user = userDao.login(username, password)
        if (user != null) {
            prefs.edit().putBoolean("is_logged_in", true).apply()
            return true
        }
        return false
    }

    override fun isUserLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    override fun logout() = prefs.edit().putBoolean("is_logged_in", false).apply()
    override fun getLoggedInUser(): Flow<User?> {
        return userDao.getLoggedInUser().map { entity ->
            entity?.toDomain()
        }
    }
}