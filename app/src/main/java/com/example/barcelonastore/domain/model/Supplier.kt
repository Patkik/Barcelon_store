package com.example.barcelonastore.domain.model

data class Supplier(
    val id: Long = 0,
    val name: String,
    val contactPerson: String,
    val contactNumber: String,
    val email: String,
    val address: String,
    val createdAt: Long = System.currentTimeMillis()
)
