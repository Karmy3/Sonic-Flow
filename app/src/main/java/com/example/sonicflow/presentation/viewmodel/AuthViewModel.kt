package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val isLoggedIn: Boolean get() = authRepository.isUserLoggedIn()

    // 1.Sign Up pour accepter Email et Photo
    fun onSignUpClicked(
        email: String,
        pass: String,
        username: String,
        photo: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val success = authRepository.signUp(email, pass, username, photo)
            if (success) {
                onSuccess()
            }
        }
    }

    // 2. Ajout de la connexion Google
    fun signInWithGoogle(idToken: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = authRepository.signInWithGoogle(idToken)
            if (result.isSuccess) {
                onSuccess()
            }
        }
    }

    // 3. Sign In classique
    fun onSignInClicked(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = authRepository.signIn(email, pass)
            if (success) {
                onSuccess()
            }
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}