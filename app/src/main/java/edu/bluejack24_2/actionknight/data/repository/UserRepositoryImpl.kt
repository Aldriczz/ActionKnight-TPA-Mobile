package edu.bluejack24_2.actionknight.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.ScoreRecord
import edu.bluejack24_2.actionknight.data.model.User
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
import java.util.Calendar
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

    override suspend fun getDailyLeaderboard(): Resource<List<User>> {
        return try {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis

            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.set(Calendar.SECOND, 59)
            calendar.set(Calendar.MILLISECOND, 999)
            val endOfDay = calendar.timeInMillis

            val scoreRecordsSnapshot = firestore.collection("scoreRecords")
                .whereGreaterThanOrEqualTo("timestamp", startOfDay)
                .whereLessThanOrEqualTo("timestamp", endOfDay)
                .get()
                .await()

            val scoreRecords = scoreRecordsSnapshot.documents.mapNotNull { document ->
                document.toObject(ScoreRecord::class.java)
            }

            val userScores = scoreRecords.groupBy { it.userId }
                .mapValues { (_, records) -> records.sumOf { it.pointsObtained } }

            if (userScores.isEmpty()) {
                return Resource.Success(emptyList())
            }

            val userIds = userScores.keys.toList()
            val usersSnapshot = firestore.collection("users")
                .whereIn("userId", userIds)
                .get()
                .await()

            val users = usersSnapshot.documents.mapNotNull { document ->
                val user = document.toObject(User::class.java)
                user?.let {
                    it.copy(score = userScores[it.userId] ?: 0)
                }
            }.sortedByDescending { it.score }

            Resource.Success(users)
        } catch (e: Exception) {
            Log.w("Firestore", "Error fetching daily leaderboard", e)
            Resource.Error(e.message ?: "Error fetching daily leaderboard data")
        }
    }

    override suspend fun getWeeklyLeaderboard(): Resource<List<User>> {
        return try {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfWeek = calendar.timeInMillis

            calendar.add(Calendar.WEEK_OF_YEAR, 1)
            calendar.add(Calendar.MILLISECOND, -1)
            val endOfWeek = calendar.timeInMillis

            val scoreRecordsSnapshot = firestore.collection("scoreRecords")
                .whereGreaterThanOrEqualTo("timestamp", startOfWeek)
                .whereLessThanOrEqualTo("timestamp", endOfWeek)
                .get()
                .await()

            val scoreRecords = scoreRecordsSnapshot.documents.mapNotNull { document ->
                document.toObject(ScoreRecord::class.java)
            }

            val userScores = scoreRecords.groupBy { it.userId }
                .mapValues { (_, records) -> records.sumOf { it.pointsObtained } }

            if (userScores.isEmpty()) {
                return Resource.Success(emptyList())
            }

            val userIds = userScores.keys.toList()
            val usersSnapshot = firestore.collection("users")
                .whereIn("userId", userIds)
                .get()
                .await()

            val users = usersSnapshot.documents.mapNotNull { document ->
                val user = document.toObject(User::class.java)
                user?.let {
                    it.copy(score = userScores[it.userId] ?: 0)
                }
            }.sortedByDescending { it.score }

            Resource.Success(users)
        } catch (e: Exception) {
            Log.w("Firestore", "Error fetching weekly leaderboard", e)
            Resource.Error(e.message ?: "Error fetching weekly leaderboard data")
        }
    }

    override suspend fun getMonthlyLeaderboard(): Resource<List<User>> {
        return try {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfMonth = calendar.timeInMillis

            calendar.add(Calendar.MONTH, 1)
            calendar.add(Calendar.MILLISECOND, -1)
            val endOfMonth = calendar.timeInMillis

            val scoreRecordsSnapshot = firestore.collection("scoreRecords")
                .whereGreaterThanOrEqualTo("timestamp", startOfMonth)
                .whereLessThanOrEqualTo("timestamp", endOfMonth)
                .get()
                .await()

            val scoreRecords = scoreRecordsSnapshot.documents.mapNotNull { document ->
                document.toObject(ScoreRecord::class.java)
            }

            val userScores = scoreRecords.groupBy { it.userId }
                .mapValues { (_, records) -> records.sumOf { it.pointsObtained } }

            if (userScores.isEmpty()) {
                return Resource.Success(emptyList())
            }
            val userIds = userScores.keys.toList()
            val usersSnapshot = firestore.collection("users")
                .whereIn("userId", userIds)
                .get()
                .await()

            val users = usersSnapshot.documents.mapNotNull { document ->
                val user = document.toObject(User::class.java)
                user?.let {
                    it.copy(score = userScores[it.userId] ?: 0)
                }
            }.sortedByDescending { it.score }

            Resource.Success(users)
        } catch (e: Exception) {
            Log.w("Firestore", "Error fetching monthly leaderboard", e)
            Resource.Error(e.message ?: "Error fetching monthly leaderboard data")
        }
    }

}