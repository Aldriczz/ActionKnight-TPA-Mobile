package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User

interface UserService {
    suspend fun signInWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser>
    suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser>
    suspend fun createUserWithEmailAndPassword(email: String, password: String, profilePictureUri: Uri?, username:String): Resource<FirebaseUser>
    suspend fun registerWithGoogle(idToken: String): Resource<FirebaseUser>
    suspend fun createUser(user: User): Resource<Unit>
    suspend fun updateUser(user : User): Resource<Unit>
    suspend fun getUserById(userId : String): Resource<User>
    suspend fun getAllUsersSortedByScore(): Resource<List<User>>
    suspend fun checkUsernameExists(username: String): Resource<Boolean>
    fun getCurrentUser(): FirebaseUser?
    suspend fun getCurrentUserInfo(): Resource<User>
    suspend fun checkUserPoints(userId: String): Resource<Int>
    suspend fun deductPoints(userId: String, amount: Int): Resource<String>
    fun signOut()
    suspend fun getMonthlyLeaderboard(): Resource<List<User>>
    suspend fun getWeeklyLeaderboard(): Resource<List<User>>
    suspend fun getDailyLeaderboard(): Resource<List<User>>
}