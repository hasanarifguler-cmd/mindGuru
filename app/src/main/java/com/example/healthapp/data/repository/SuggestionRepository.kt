package com.example.healthapp.data.repository
import com.example.healthapp.data.model.Suggestions
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class SuggestionRepository (
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val col = db.collection("suggestions")
    fun getSuggestions(): Flow<List<Suggestions>> = col.asFlow(Suggestions::class.java)

    fun getByCategory(category: String): Flow<List<Suggestions>> =
        col.whereEqualTo("category", category).asFlow(Suggestions::class.java)

    suspend fun updateSuggestion(s: Suggestions): Result<Unit> = try {
        col.document(s.id).set(s).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    suspend fun deleteSuggestion(id: String): Result<Unit> = try {
        col.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

}
