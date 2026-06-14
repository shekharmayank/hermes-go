package com.mnksh.hermesgo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trajectories")
data class TrajectoryEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val title: String?,
    val steps: String,
    val tokenCount: Int,
    val qualityScore: Float?,
    val createdAt: Long
)
