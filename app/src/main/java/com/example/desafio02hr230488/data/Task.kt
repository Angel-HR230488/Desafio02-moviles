package com.example.desafio02hr230488.data

data class Task(
    var id: String? = null,
    var title: String? = null,
    var description: String? = null,
    var status: String? = "pending", // "pending" | "done"
    var createdAt: Long? = null
)
