package com.mnksh.hermesgo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val title: String?,
    val model: String?,
    val source: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val endReason: String?,
    val messageCount: Int = 0,
    val preview: String? = null
)
