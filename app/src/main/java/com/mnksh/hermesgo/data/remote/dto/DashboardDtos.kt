package com.mnksh.hermesgo.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MemoryResponse(
    val provider: String? = null,
    @SerialName("available_providers")
    val availableProviders: List<String> = emptyList(),
    @SerialName("built_in_files")
    val builtInFiles: Map<String, Long> = emptyMap()
)

@Serializable
data class CronJobListResponse(
    val `object`: String? = null,
    val jobs: List<CronJobDto> = emptyList(),
    val data: List<CronJobDto> = emptyList()
)

@Serializable
data class CronJobDto(
    val id: String,
    val name: String,
    val prompt: String,
    val schedule: String,
    val state: String = "active",
    @SerialName("last_run_at")
    val lastRunAt: Long? = null,
    @SerialName("next_run_at")
    val nextRunAt: Long? = null,
    @SerialName("delivery_target")
    val deliveryTarget: String? = null
)

@Serializable
data class CreateCronJobRequest(
    val name: String,
    val prompt: String,
    val schedule: String,
    @SerialName("delivery_target")
    val deliveryTarget: String? = null
)

@Serializable
data class SkillsListResponse(
    val `object`: String? = null,
    val data: List<SkillDto> = emptyList(),
    val skills: List<SkillDto> = emptyList()
)

@Serializable
data class SkillDto(
    val name: String,
    val description: String = "",
    val category: String? = null
)

@Serializable
data class ToggleSkillRequest(
    val name: String,
    val enabled: Boolean
)
