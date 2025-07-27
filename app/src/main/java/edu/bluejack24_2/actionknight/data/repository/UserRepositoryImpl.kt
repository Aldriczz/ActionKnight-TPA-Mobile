package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository{

    override suspend fun createUser(user: User): Resource<Unit> {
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

    override suspend fun updateUser(user: User): Resource<Unit> {
        return try {
            val db = FirebaseFirestore.getInstance()
            db.collection("users")
                .document(user.userId)
                .set(user)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Error updating user profile")
        }
    }

    override suspend fun getUserById(userId: String): Resource<User> {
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

    override suspend fun getAllUsersSortedByScore(): Resource<List<User>> {
        return try {
            val querySnapshot = firestore.collection("users")
                .orderBy("score", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val users = querySnapshot.documents.mapNotNull { document ->
                document.toObject(User::class.java)
            }

            Resource.Success(users)
        } catch (e: Exception) {
            Log.w("Firestore", "Error fetching leaderboard", e)
            Resource.Error(e.message ?: "Error fetching leaderboard data")
        }
    }

    override suspend fun checkUsernameExists(username: String): Resource<Boolean> {
        return try {
            val querySnapshot = firestore.collection("users")
                .whereEqualTo("username", username)
                .get()
                .await()

            Resource.Success(!querySnapshot.isEmpty)
        } catch (e: Exception) {
            Log.w("Firestore", "Error checking username existence", e)
            Resource.Error(e.message ?: "Error checking username availability")
        }
    }

}