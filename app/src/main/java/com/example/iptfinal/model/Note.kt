package com.example.iptfinal.model

data class Note(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val subject: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val userId: String = ""
)