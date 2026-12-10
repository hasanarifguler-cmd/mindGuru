package com.example.healthapp.data.repository
import com.example.healthapp.data.model.User
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db : FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col = db.collection("users")

    // Admin: yeni kullanıcı ekler, admin'in oturumu açık kalır
    suspend fun createUserAsAdmin(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): Result<Unit> = try {
        val defaultApp = FirebaseApp.getInstance()
        // İkinci uygulama örneği bir kez oluşturulur, sonra yeniden kullanılır
        val secondary = try {
            FirebaseApp.getInstance("secondary")
        } catch (e: IllegalStateException) {
            FirebaseApp.initializeApp(defaultApp.applicationContext, defaultApp.options, "secondary")!!
        }
        val secondaryAuth = FirebaseAuth.getInstance(secondary)
        val uid = secondaryAuth.createUserWithEmailAndPassword(email, password).await().user!!.uid
        secondaryAuth.signOut()   // yalnızca ikinci örnekten çıkar, admin etkilenmez

        // Profil, admin'in oturumuyla yazılır. Şifre Firestore'a yazılmaz.
        col.document(uid).set(
            User(
                userid = uid, firstName = firstName, lastName = lastName,
                email = email, createdAt = System.currentTimeMillis()
            )
        ).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getUser(uid: String): User? =
        col.document(uid).get().await().toObject(User::class.java)

    fun getAllUsers() : Flow<List<User>> = col.asFlow(User::class.java)

    suspend fun updateName(uid: String,firstName: String,lastName: String): Result<Unit>{
       return  try {
           col.document(uid).update(
                mapOf("firstName" to firstName,"lastName" to lastName)
            ).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    suspend fun setActive(uid: String,active: Boolean): Result<Unit> {
        return try {
            col.document(uid).update("active",active).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    suspend fun deleteUser(uid: String): Result<Unit>{
        return try {
            col.document(uid).delete().await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    suspend fun changePassword(currentPassword: String,newPassword: String): Result<Unit>{
       return try {
            val user =auth.currentUser!!
            val credential = EmailAuthProvider.getCredential(user.email!!,currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun updateEmail(newEmail: String,currentPassword: String): Result<Unit>{
       return try {
            val user = auth.currentUser!!
            val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)
            user.reauthenticate(credential).await()
            user.verifyBeforeUpdateEmail(newEmail).await()
            Result.success(Unit)
        }catch (e: Exception){
            Result.failure(e)
        }
    }
    suspend fun syncEmailToFirestore(uid: String): Result<Unit>{
       return try {
            auth.currentUser!!.reload().await()
            val email = auth.currentUser!!.email ?: ""
            col.document(uid).update("email", email).await()
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }

    }