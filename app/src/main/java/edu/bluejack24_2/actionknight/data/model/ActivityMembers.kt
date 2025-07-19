package edu.bluejack24_2.actionknight.data.model

import com.google.firebase.Timestamp

data class ActivityMembers(
    val activityMemberId: String = "",
    val activityId: String = "",
    var userId: String = "",
    val groupNumber: Int = 0,
)