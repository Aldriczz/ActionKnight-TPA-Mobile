package edu.bluejack24_2.actionknight.domain.repository

import android.util.Log
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import kotlinx.coroutines.tasks.await

interface UserRepository {
    suspend fun signInWithEmailAndPassword(
        email: String,
        password: String
    ): Resource<FirebaseUser>

    suspend fun createUserWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser>

    suspend fun createUserInFirestore(user: User): Resource<Unit>

    suspend fun getUserFromFirestore(userId: String): Resource<User>

    fun getCurrentUser(): FirebaseUser?

    suspend fun getCurrentUserInfo(): Resource<User>

    fun signOut()

}