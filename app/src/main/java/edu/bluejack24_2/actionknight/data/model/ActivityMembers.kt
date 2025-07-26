package edu.bluejack24_2.actionknight.data.model

data class ActivityMembers(
    val activityMemberId: String = "",
    val activityId: String = "",
    var userId: String = "",
    val groupNumber: Int = 0,
    val accepted: Boolean = false,
)