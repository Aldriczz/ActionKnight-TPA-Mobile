package edu.bluejack24_2.actionknight.data.model

data class User(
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
    val bannerId: String = "",
    val avatarId: String = "",
)
