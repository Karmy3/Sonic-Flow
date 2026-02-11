package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.sonicflow.domain.model.User

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val password: String? = null,
    val profileImageUri: String? = null
)

fun UserEntity.toDomain(): User {
    return User(
        username = this.username,
        email = this.email,
        password = this.password ?: "",
        profileImageUri = this.profileImageUri
    )
}