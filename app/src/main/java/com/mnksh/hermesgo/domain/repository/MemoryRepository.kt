package com.mnksh.hermesgo.domain.repository

import com.mnksh.hermesgo.domain.model.Memory
import com.mnksh.hermesgo.util.UiResult

interface MemoryRepository {

    suspend fun getMemory(): UiResult<Memory>
}
