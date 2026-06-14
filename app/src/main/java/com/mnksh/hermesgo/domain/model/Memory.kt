package com.mnksh.hermesgo.domain.model

data class Memory(
    val provider: String?,
    val availableProviders: List<String>,
    val builtInFiles: Map<String, Long> = emptyMap()
)

data class CronJob(
    val id: String,
    val name: String,
    val prompt: String,
    val schedule: String,
    val state: CronJobState,
    val lastRunAt: Long?,
    val nextRunAt: Long?,
    val deliveryTarget: String?
)

enum class CronJobState {
    ACTIVE, PAUSED, RUNNING
}

data class Skill(
    val name: String,
    val description: String,
    val category: String?,
    val enabled: Boolean
)
