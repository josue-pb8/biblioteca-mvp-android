package com.jp.biblioteca_mvp_android.domain.model

data class Credentials(
    val email: String,
    val password: String,
)

data class Registration(
    val name: String,
    val email: String,
    val password: String,
)

data class ContactMessage(
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
)

data class Session(
    val token: String,
    val user: User,
)
