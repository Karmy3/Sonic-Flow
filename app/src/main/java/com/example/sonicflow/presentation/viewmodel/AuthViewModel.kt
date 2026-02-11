package com.example.sonicflow.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sonicflow.domain.model.User
import com.example.sonicflow.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val isLoggedIn: Boolean = authRepository.isUserLoggedIn()

    fun onSignUpClicked(user: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            // Appelle le repository pour enregistrer l'utilisateur
            val success = authRepository.signUp(user, pass)
            if (success) {
                onSuccess() // Si l'insertion Room a réussi, on déclenche le passage à l'écran suivant
            }
        }
    }

    fun onSignInClicked(user: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            // Appelle le repository pour connecter l'utilisateur
            val success = authRepository.signIn(user, pass)
            if (success) {
                onSuccess() // Si la connexion a réussi, on déclenche le passage à l'écran suivant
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
