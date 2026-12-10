package com.example.iptfinal.model

data class Flashcard(
    val id: String = "",
    val term: String = "",
    val definition: String = "",
    val subject: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val userId: String = ""
)