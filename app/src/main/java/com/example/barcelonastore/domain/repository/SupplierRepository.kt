package com.example.barcelonastore.domain.repository

import com.example.barcelonastore.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

interface SupplierRepository {
    fun getAllSuppliers(): Flow<List<Supplier>>
    fun getSupplierById(id: Long): Flow<Supplier?>
    suspend fun insertSupplier(supplier: Supplier)
    suspend fun updateSupplier(supplier: Supplier)
    suspend fun deleteSupplier(supplier: Supplier)
    suspend fun syncWithRemote()
}
