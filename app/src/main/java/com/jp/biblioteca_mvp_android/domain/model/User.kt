package com.jp.biblioteca_mvp_android.domain.model

enum class UserRole {
    READER,
    LIBRARIAN,
}

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
)
