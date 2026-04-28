package com.example.barcelonastore.domain.repository

import com.example.barcelonastore.domain.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getAllTransactions(): Flow<List<Transaction>>
    fun getTransactionById(id: Long): Flow<Transaction?>
    suspend fun createTransaction(transaction: Transaction)
    suspend fun syncWithRemote()
}
