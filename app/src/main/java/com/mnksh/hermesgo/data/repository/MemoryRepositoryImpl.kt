package com.mnksh.hermesgo.data.repository

import com.mnksh.hermesgo.data.remote.HermesApiService
import com.mnksh.hermesgo.domain.model.Memory
import com.mnksh.hermesgo.domain.repository.MemoryRepository
import com.mnksh.hermesgo.util.UiResult
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val apiService: HermesApiService
) : MemoryRepository {

    override suspend fun getMemory(): UiResult<Memory> {
        return try {
            val result = apiService.getMemory()
            if (result.isSuccess) {
                val dto = result.getOrThrow()
                UiResult.success(
                    Memory(
                        provider = dto.provider,
                        availableProviders = dto.availableProviders,
                        builtInFiles = dto.builtInFiles
                    )
                )
            } else {
                UiResult.Error(result.exceptionOrNull()?.message ?: "Failed to fetch memory")
            }
        } catch (e: Exception) {
            UiResult.Error(e.message ?: "Network error", e)
        }
    }
}
