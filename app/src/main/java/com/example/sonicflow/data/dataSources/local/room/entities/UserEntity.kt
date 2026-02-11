package com.example.sonicflow.data.dataSources.local.room.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.sonicflow.domain.model.User
import kotlin.String

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String
)

fun UserEntity.toDomain(): User {
    return User(
        username = this.username,
        email = "No email",
        password = this.password,
        profileImageUri = null
    )
}