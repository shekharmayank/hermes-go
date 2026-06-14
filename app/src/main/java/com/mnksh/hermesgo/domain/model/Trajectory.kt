package com.mnksh.hermesgo.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Trajectory(
    val id: String,
    val sessionId: String,
    val title: String?,
    val steps: List<TrajectoryStep>,
    val tokenCount: Int,
    val qualityScore: Float?,
    val createdAt: Long
)

@Serializable
data class TrajectoryStep(
    val role: String,
    val content: String? = null,
    val toolCall: ToolCall? = null,
    val toolResult: String? = null
)
