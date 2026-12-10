package com.example.healthapp.data.repository
import com.example.healthapp.data.model.Routine
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class RoutineRepository(private val db: FirebaseFirestore = FirebaseFirestore.getInstance()) {
    private val col = db.collection("routines")
    fun getRoutines(userId: String): Flow<List<Routine>> =
        col.whereEqualTo("userId", userId).asFlow(Routine::class.java)

    suspend fun addRoutine(routine: Routine): Result<Unit> = try {
        col.add(routine).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateRoutine(routine: Routine): Result<Unit> = try {
        col.document(routine.id).set(routine).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    suspend fun toggleCompleted(id: String, date: String, completed: Boolean): Result<Unit> = try {
        val change = if (completed) FieldValue.arrayUnion(date) else FieldValue.arrayRemove(date)
        col.document(id).update("completedDates", change).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteRoutine(id: String): Result<Unit> = try {
        col.document(id).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}