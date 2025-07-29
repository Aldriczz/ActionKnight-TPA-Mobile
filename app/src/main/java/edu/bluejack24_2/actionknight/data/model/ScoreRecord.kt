package edu.bluejack24_2.actionknight.data.model

import java.util.UUID

data class ScoreRecord(
    val recordId: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val pointsObtained:Int = 0,
    val timestamp:Long = System.currentTimeMillis()
)