package edu.bluejack24_2.actionknight.domain.service

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserServiceImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: UserRepository
) : UserService {

    override suspend fun signInWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Resource.Success(user)
            } ?: Resource.Error("Authentication failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown authentication error")
        }
    }

    override suspend fun createUserWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                Resource.Success(user)
            } ?: Resource.Error("Registration failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown registration error")
        }
    }

    override fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    override suspend fun getCurrentUserInfo(): Resource<User> {
        val firebaseUser = auth.currentUser
        return if (firebaseUser != null) {
            repository.getUserById(firebaseUser.uid)
        } else {
            Resource.Error("No user logged in")
        }
    }

    override fun signOut() = auth.signOut()

    override suspend fun createUser(user: User): Resource<Unit> {
        return repository.createUser(user)
    }

    override suspend fun getUserById(userId : String): Resource<User> {
        return repository.getUserById(userId)
    }
}