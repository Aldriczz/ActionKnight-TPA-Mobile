package edu.bluejack24_2.actionknight.domain.contract

import android.net.Uri
import com.google.firebase.auth.FirebaseUser
import edu.bluejack24_2.actionknight.data.dto.UserDTO
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User

interface UserService {
    suspend fun signInWithEmailAndPassword(email: String, password: String): Resource<FirebaseUser>
    suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser>
    suspend fun createUserWithEmailAndPassword(email: String, password: String, profilePictureUri: Uri?, username:String): Resource<FirebaseUser>
    suspend fun registerWithGoogle(idToken: String): Resource<FirebaseUser>
    suspend fun createUser(user: User): Resource<Unit>
    suspend fun updateUser(user : User): Resource<Unit>
    suspend fun getUserById(userId : String): Resource<UserDTO>
    suspend fun getAllUsersSortedByScore(): Resource<List<UserDTO>>
    suspend fun checkUsernameExists(username: String): Resource<Boolean>
    fun getCurrentUser(): FirebaseUser?
    suspend fun getCurrentUserInfo(): Resource<UserDTO>
    fun signOut()
}