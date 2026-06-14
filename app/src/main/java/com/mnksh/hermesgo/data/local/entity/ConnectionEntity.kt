package com.mnksh.hermesgo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "connections")
data class ConnectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val host: String,
    val gatewayPort: Int = 8642,
    val dashboardPort: Int = 9119,
    val useTls: Boolean = false,
    val apiKey: String,
    val isActive: Boolean = false,
    val lastUsedAt: Long? = null
)
