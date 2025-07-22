package edu.bluejack24_2.actionknight.data.dto

import edu.bluejack24_2.actionknight.data.model.User

data class ActivityMemberDTO (
    val activityMemberId: String = "",
    val activityId: String = "",
    var userId: String = "",
    val groupNumber: Int = 0,
    val user: User? = null,
)