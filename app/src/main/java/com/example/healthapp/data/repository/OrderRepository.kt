package com.example.healthapp.data.repository

import com.example.healthapp.data.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class OrderRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val orders = db.collection("orders")
    private val products = db.collection("products")
    // Admin: sipariş durumunu değiştir (pending, approved, shipped, cancelled)
    suspend fun updateStatus(orderId: String, status: String): Result<Unit> = try {
        orders.document(orderId).update("status", status).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Admin: siparişi sil
    suspend fun deleteOrder(orderId: String): Result<Unit> = try {
        orders.document(orderId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    // Sipariş ver + stokları düş: ya hepsi olur ya hiçbiri (transaction)
    suspend fun placeOrder(order: Order): Result<Unit> = try {
        val orderRef = orders.document()
        db.runTransaction { tx ->
            // Kural: transaction içinde önce TÜM okumalar, sonra yazmalar
            val snapshots = order.items.map { item ->
                item to tx.get(products.document(item.id))
            }
            snapshots.forEach { (item, snap) ->
                val stock = snap.getLong("stock") ?: 0L
                if (stock < item.quantity) throw Exception("Yetersiz stok: ${item.name}")
            }
            snapshots.forEach { (item, snap) ->
                val stock = snap.getLong("stock") ?: 0L
                tx.update(snap.reference, "stock", stock - item.quantity)
            }
            tx.set(orderRef, order)
            null
        }.await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun getUserOrders(userId: String): Flow<List<Order>> =
        orders.whereEqualTo("userId", userId).asFlow(Order::class.java)

    fun getAllOrders(): Flow<List<Order>> = orders.asFlow(Order::class.java)

    suspend fun approveOrder(orderId: String): Result<Unit> = try {
        orders.document(orderId).update("status", "approved").await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}