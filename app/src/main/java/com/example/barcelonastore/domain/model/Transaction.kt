package com.example.barcelonastore.domain.model

data class Transaction(
    val id: Long = 0,
    val totalAmount: Double,
    val paymentMethod: String, // e.g., "Cash", "GCash", "Maya"
    val payMongoReferenceId: String? = null,
    val qrCodeString: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<TransactionItem> = emptyList()
)

data class TransactionItem(
    val productId: Long,
    val productName: String,
    val quantity: Int,
    val priceAtSale: Double
)
