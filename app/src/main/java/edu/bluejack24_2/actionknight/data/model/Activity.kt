package edu.bluejack24_2.actionknight.data.model

import com.google.firebase.Timestamp

data class Activity(
    val activtyId: String = "",
    val name: String = "",
    val pictureUrl: String = "",
    var location: String = "",
    var startDatetime: Timestamp = Timestamp.now(),
    var endDatetime: Timestamp = Timestamp.now(),
    var briefDescription: String = "",
    var description: String = "",
    var goals: String = "",
    var qualifications: String = "",
    var pointRewards: Int = 0,
    var score: Int = 0,
    var status: String = "",
    var creatorId : String = "",
    var joined : Boolean = false,
    var creator : User? = null,
    var maxMember : Int = 5,
    var maxGroup : Int = 5,
)