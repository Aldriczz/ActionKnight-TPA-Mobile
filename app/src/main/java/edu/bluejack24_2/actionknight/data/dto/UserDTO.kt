package edu.bluejack24_2.actionknight.data.dto

data class UserDTO(
    val userId: String = "",
    val username: String = "",
    val name: String = "",
    val email: String = "",
    var profilePicture: String = "",
    var score : Int = 0,
    var points : Int = 0,
    val age : Int = 0,
    val role : String = "",
    var activitiesCompleted : Int = 0,
    var activitiesCreated : Int = 0,
    val bannerUrl: String = "",
    val avatarUrl: String = "",
)
