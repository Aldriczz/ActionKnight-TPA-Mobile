package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {

    suspend fun signInWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Resource.Success(user)
            } ?: Resource.Error("Authentication failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown authentication error")
        }
    }

    suspend fun createUserWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Resource.Success(user)
            } ?: Resource.Error("Registration failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown registration error")
        }
    }

    suspend fun createUserInFirestore(user: User): Resource<Unit> {
        return try {
            firestore.collection("users")
                .document(user.userId)
                .set(user)
                .await()
            
            Log.d("Firestore", "User successfully added!")
            Resource.Success(Unit)
        } catch (e: Exception) {
            Log.w("Firestore", "Error adding user", e)
            Resource.Error(e.message ?: "Error creating user profile")
        }
    }

    suspend fun getUserFromFirestore(userId: String): Resource<User> {
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            
            if (document.exists()) {
                val user = document.toObject(User::class.java)
                user?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Failed to parse user data")
            } else {
                Resource.Error("User not found")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error fetching user data")
        }
    }

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun signOut() = auth.signOut()
}
