package com.example.buildstore

data class UserProfile(
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val email: String,
    val login: String,
    val password: String,
    val profileImageBase64: String? = null
)
