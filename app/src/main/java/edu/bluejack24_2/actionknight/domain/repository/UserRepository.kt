package edu.bluejack24_2.actionknight.domain.repository

import edu.bluejack24_2.actionknight.data.model.Resource
import edu.bluejack24_2.actionknight.data.model.User

interface UserRepository {
    suspend fun createUser(user: User): Resource<Unit>
    suspend fun updateUser(user : User): Resource<Unit>
    suspend fun getUserById(userId: String): Resource<User>
    suspend fun getAllUsersSortedByScore(): Resource<List<User>>
    suspend fun checkUsernameExists(username: String): Resource<Boolean>
    suspend fun getMonthlyLeaderboard(): Resource<List<User>>
    suspend fun getWeeklyLeaderboard(): Resource<List<User>>
    suspend fun getDailyLeaderboard(): Resource<List<User>>
}