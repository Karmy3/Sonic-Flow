package com.example.sonicflow.data.repository

import android.content.Context
import com.example.sonicflow.data.dataSources.local.room.dao.UserDao
import com.example.sonicflow.data.dataSources.local.room.entities.UserEntity
import com.example.sonicflow.data.dataSources.local.room.entities.toDomain
import com.example.sonicflow.domain.model.User
import com.example.sonicflow.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val firebaseAuth: FirebaseAuth,
    @ApplicationContext private val context: Context
) : AuthRepository {

    private val prefs = context.getSharedPreferences("sonic_prefs", Context.MODE_PRIVATE)

    // 1. INSCRIPTION MANUELLE (EMAIL + PASSWORD)
    override suspend fun signUp(email: String, pass: String, username: String, photo: String?): Boolean {
        return try {
            // On crée le compte dans Firebase
            firebaseAuth.createUserWithEmailAndPassword(email, pass).await()

            // On enregistre les infos dans Room pour l'accès local
            userDao.insertUser(UserEntity(
                username = username,
                email = email,
                password = pass, // Optionnel si tu veux le garder en local
                profileImageUri = photo
            ))

            prefs.edit().putBoolean("is_logged_in", true).apply()
            true
        } catch (e: Exception) {
            false
        }
    }

    // 2. CONNEXION AVEC GOOGLE
    override suspend fun signInWithGoogle(idToken: String): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = firebaseAuth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user

            if (firebaseUser != null) {
                // On récupère les infos de Google pour remplir Room automatiquement
                userDao.insertUser(UserEntity(
                    username = firebaseUser.displayName ?: "Sonic User",
                    email = firebaseUser.email ?: "",
                    profileImageUri = firebaseUser.photoUrl?.toString()
                ))
                prefs.edit().putBoolean("is_logged_in", true).apply()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 3. RÉCUPÉRATION DE L'UTILISATEUR (TEMPS RÉEL)
    override fun getLoggedInUser(): Flow<User?> {
        return userDao.getLoggedInUser().map { entity ->
            entity?.toDomain()
        }
    }

    // 4. ÉTAT DE CONNEXION ET LOGOUT
    override fun isUserLoggedIn(): Boolean {
        // On vérifie à la fois les prefs et Firebase pour être sûr
        return prefs.getBoolean("is_logged_in", false) || firebaseAuth.currentUser != null
    }

    override fun logout() {
        firebaseAuth.signOut()
        prefs.edit().putBoolean("is_logged_in", false).apply()
    }


    override suspend fun signUp(username: String, password: String): Boolean = false
    override suspend fun signIn(username: String, password: String): Boolean = false
    override suspend fun signInWithGoogle(): Boolean = false
    override suspend fun signUpWithEmail(email: String, pass: String, username: String): Result<Unit> = Result.success(Unit)
}