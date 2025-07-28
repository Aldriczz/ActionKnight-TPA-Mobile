package edu.bluejack24_2.actionknight.domain.service

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class UserServiceImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: UserRepository,
    private val cloudinaryService: CloudinaryService,
    @ApplicationContext private val context: Context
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

    override suspend fun signInWithGoogle(idToken: String): Resource<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            result.user?.let { user ->
                when (val existingUser = repository.getUserById(user.uid)) {
                    is Resource.Success -> {
                        Resource.Success(user)
                    }
                    is Resource.Error -> {
                        val newUser = User(
                            userId = user.uid,
                            username = user.displayName ?: "Google User",
                            email = user.email ?: "",
                            profilePicture = user.photoUrl?.toString() ?: getDefaultAvatarUrl(),
                            role = "user"
                        )
                        createUser(newUser)
                        Resource.Success(user)
                    }
                    else -> {
                        Resource.Error("Error checking user profile")
                    }
                }
            } ?: run {
                Resource.Error("Google authentication failed")
            }
        } catch (e: Exception) {
            Log.e("GoogleAuth", "Google authentication error", e)
            Resource.Error(e.message ?: "Google authentication error")
        }
    }

    override suspend fun registerWithGoogle(idToken: String): Resource<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            result.user?.let { user ->
                when (val existingUser = repository.getUserById(user.uid)) {
                    is Resource.Success -> {
                        Resource.Error("An account with this Google account already exists. Please sign in instead.")
                    }
                    is Resource.Error -> {
                        val newUser = User(
                            userId = user.uid,
                            username = user.displayName ?: "Google User",
                            email = user.email ?: "",
                            profilePicture = user.photoUrl?.toString() ?: getDefaultAvatarUrl(),
                            role = "user"
                        )
                        createUser(newUser)
                        Resource.Success(user)
                    }
                    else -> Resource.Error("Error during registration")
                }
            } ?: Resource.Error("Google registration failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Google registration error")
        }
    }

    override suspend fun createUserWithEmailAndPassword(email: String, password: String, profilePictureUri: Uri?, username:String): Resource<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let { user ->
                val userId = user.uid
                val profilePictureUrl = if (profilePictureUri != null) {
                    cloudinaryService.uploadImageToCloudinary(profilePictureUri) ?: getDefaultAvatarUrl()
                } else {
                    getDefaultAvatarUrl()
                }

                val newUser = User(
                    userId,
                    username,
                    email,
                    profilePicture = profilePictureUrl,
                    role = "user"
                )

                createUser(newUser)
                Resource.Success(user)
            } ?: Resource.Error("Registration failed")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown registration error")
        }
    }

    private fun getDefaultAvatarUrl(): String {
        return "https://ui-avatars.com/api/?name=User&background=00BCD4&color=ffffff&size=128"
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

    override fun signOut() {
        // Sign out from Firebase Auth
        auth.signOut()
        
        // Also sign out from Google Sign-In to ensure account selection prompt appears next time
        val googleSignInOptions = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("465134901327-ntnqrqb1o5lk3tmo90k3htpaigeasgk1.apps.googleusercontent.com")
            .requestEmail()
            .build()
        
        val googleSignInClient = GoogleSignIn.getClient(context, googleSignInOptions)
        googleSignInClient.signOut()
    }

    override suspend fun createUser(user: User): Resource<Unit> {
        return repository.createUser(user)
    }

    override suspend fun updateUser(user: User): Resource<Unit> {
        return repository.updateUser(user)
    }

    override suspend fun getUserById(userId : String): Resource<User> {
        return repository.getUserById(userId)
    }

    override suspend fun getAllUsersSortedByScore(): Resource<List<User>> {
        return repository.getAllUsersSortedByScore()
    }

    override suspend fun checkUsernameExists(username: String): Resource<Boolean> {
        return repository.checkUsernameExists(username)
    }
}