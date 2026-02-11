package com.example.sonicflow.domain.model


data class User(
    val id: Int = 0,
    val username: String,
    val email: String,
    val password: String,
    val profileImageUri: String? = null
)