package com.example.barcelonastore.di

import android.content.Context
import com.example.barcelonastore.data.AppDatabase
import com.example.barcelonastore.data.repository.UserRepository
import com.example.barcelonastore.domain.repository.ProductRepository
import com.example.barcelonastore.domain.repository.SupplierRepository
import com.example.barcelonastore.domain.repository.TransactionRepository
// Note: You will need to implement these repositories in the Data layer
// import com.example.barcelonastore.data.repository.ProductRepositoryImpl
// import com.example.barcelonastore.data.repository.SupplierRepositoryImpl
// import com.example.barcelonastore.data.repository.TransactionRepositoryImpl
import com.example.barcelonastore.network.PayMongoService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun providePayMongoService(): PayMongoService {
        return Retrofit.Builder()
            .baseUrl("https://api.paymongo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PayMongoService::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        // This assumes AppDatabase is already defined in your data layer
        return AppDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideUserRepository(@ApplicationContext context: Context): UserRepository {
        return UserRepository(context)
    }

    // These are placeholders for when you implement the Repository classes
    /*
    @Provides
    @Singleton
    fun provideProductRepository(
        database: AppDatabase
        // firebaseDatabase: FirebaseDatabase 
    ): ProductRepository {
        return ProductRepositoryImpl(database.productDao())
    }

    @Provides
    @Singleton
    fun provideTransactionRepository(
        database: AppDatabase
    ): TransactionRepository {
        return TransactionRepositoryImpl(database.saleDao())
    }

    @Provides
    @Singleton
    fun provideSupplierRepository(
        database: AppDatabase
    ): SupplierRepository {
        return SupplierRepositoryImpl(database.supplierDao())
    }
    */
}
