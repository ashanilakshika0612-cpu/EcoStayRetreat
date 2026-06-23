package com.example.ecostayretreat.models

data class Room(
    val id: Int,
    val type: String,
    val description: String,
    val price: Double,
    val isAvailable: Int
)