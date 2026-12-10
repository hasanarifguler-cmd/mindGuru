package com.example.healthapp.data.repository

import com.example.healthapp.data.model.Meal
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class MealRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("meals")

    // İki eşitlik filtresi: ek indeks gerekmez
    fun getMeals(userId: String, date: String): Flow<List<Meal>> =
        col.whereEqualTo("userId", userId)
            .whereEqualTo("date", date)
            .asFlow(Meal::class.java)

    suspend fun addMeal(meal: Meal): Result<Unit> = try {
        col.add(meal).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun updateMeal(meal: Meal): Result<Unit> = try {
        col.document(meal.id).set(meal).await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }

    suspend fun deleteMeal(id: String): Result<Unit> = try {
        col.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) { Result.failure(e) }
}