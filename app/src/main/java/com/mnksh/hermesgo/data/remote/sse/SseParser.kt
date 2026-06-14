package com.mnksh.hermesgo.data.remote.sse

import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readUTF8Line
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class SseEvent(
    val id: String? = null,
    val event: String? = null,
    val data: String = "",
    val retry: Long? = null
)

fun ByteReadChannel.sseFlow(): Flow<SseEvent> = flow {
    var currentId: String? = null
    var currentEvent: String? = null
    var currentData = StringBuilder()

    while (!isClosedForRead) {
        val line = try {
            readUTF8Line()
        } catch (e: Exception) {
            break
        } ?: break

        when {
            line.isEmpty() -> {
                if (currentData.isNotEmpty()) {
                    emit(
                        SseEvent(
                            id = currentId,
                            event = currentEvent,
                            data = currentData.toString(),
                        )
                    )
                }
                currentId = null
                currentEvent = null
                currentData = StringBuilder()
            }
            line.startsWith(":") -> {
                // SSE comment line (keep-alive), ignore
            }
            line.startsWith("id:") -> {
                currentId = line.removePrefix("id:").trim()
            }
            line.startsWith("event:") -> {
                currentEvent = line.removePrefix("event:").trim()
            }
            line.startsWith("data:") -> {
                if (currentData.isNotEmpty()) currentData.append('\n')
                currentData.append(line.removePrefix("data:").trimStart())
            }
            line.startsWith("retry:") -> {
                // retry field ignored for simplicity
            }
        }
    }

    if (currentData.isNotEmpty()) {
        emit(
            SseEvent(
                id = currentId,
                event = currentEvent,
                data = currentData.toString(),
            )
        )
    }
}
