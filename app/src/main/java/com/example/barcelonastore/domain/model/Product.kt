package com.example.barcelonastore.domain.model

data class Product(
    val id: Long = 0,
    val name: String,
    val description: String,
    val defaultPrice: Double,
    val currentStock: Int,
    val minStockThreshold: Int,
    val supplierId: Long?,
    val imageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isLowStock: Boolean
        get() = currentStock <= minStockThreshold
}
