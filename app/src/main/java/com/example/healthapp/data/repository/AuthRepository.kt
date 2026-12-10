package com.example.healthapp.data.repository

import com.example.healthapp.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await


class AuthRepository(
    private val auth: FirebaseAuth= FirebaseAuth.getInstance(),
     val db: FirebaseFirestore= FirebaseFirestore.getInstance()
){
    suspend fun register(firstName: String,lastName: String,email: String,password: String): Result<User> {
      return try {
           val result=auth.createUserWithEmailAndPassword(email,password).await()
val uid=result.user!!.uid
val user= User(uid,firstName,lastName,email,"User",password,true , System.currentTimeMillis())
           db.collection("users").document(uid).set(user).await()
          Result.success(user)
       }catch (e: Exception){
           Result.failure(e)
       }
    }
    fun currentUserId(): String? = auth.currentUser?.uid
    suspend fun login(email: String,password: String):Result<User>{
        return try {
            val result=auth.signInWithEmailAndPassword(email,password).await()
            val uid=result.user!!.uid
            val user=db.collection("users").document(uid).get().await()
                .toObject(User::class.java)

            when{
                user == null->{
                    auth.signOut()
                      Result.failure(Exception("Kullanıcı Profili Bulunamadı!"))
                }
                !user.active -> {
                    auth.signOut()
                    Result.failure(Exception("Hesabınız Askıya Alınmıştır!"))
                }
                else -> Result.success(user)
            }

        }  catch (e: Exception){
              Result.failure(e)
        }

    }

    suspend fun sendPasswordReset (email: String):Result<Unit> {
       return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
        fun logOut()=auth.signOut()
        fun currenUserId(): String?=auth.currentUser?.uid

    }

    fun logout(){
        auth.signOut()
    }
}
