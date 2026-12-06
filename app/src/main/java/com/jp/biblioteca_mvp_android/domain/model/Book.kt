package com.jp.biblioteca_mvp_android.domain.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val isbn: String,
    val synopsis: String,
    val availableCopies: Int,
    val totalCopies: Int,
)
