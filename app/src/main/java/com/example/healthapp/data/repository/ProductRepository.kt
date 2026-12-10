package com.example.healthapp.data.repository

import com.example.healthapp.data.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class ProductRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("products")


    fun getAllProducts(): Flow<List<Product>> = col.asFlow(Product::class.java)


    fun getProductsForSale(): Flow<List<Product>> =
        col.whereEqualTo("forSale", true).asFlow(Product::class.java)

    suspend fun getProduct(id: String): Product? =
        col.document(id).get().await().toObject(Product::class.java)

    suspend fun addProduct(product: Product): Result<Unit> = try {
        col.add(product).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun updateProduct(product: Product): Result<Unit> = try {
        col.document(product.id).set(product).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deleteProduct(id: String): Result<Unit> = try {
        col.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun setForSale(id: String, forSale: Boolean): Result<Unit> = try {
        col.document(id).update("forSale", forSale).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }
}