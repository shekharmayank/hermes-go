package com.mnksh.hermesgo.ui.screen.chat

import com.mnksh.hermesgo.domain.model.Message
import com.mnksh.hermesgo.ui.viewmodel.ToolCardState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

sealed class ChatItem {
    data class DateHeader(val date: String, val rawDateMillis: Long) : ChatItem()
    data class MessageItem(val message: Message) : ChatItem()
    data class StreamingContent(val content: String) : ChatItem()
    data class ToolCard(
        val id: String,
        val name: String,
        val status: String,
        val isComplete: Boolean,
        val emoji: String? = null
    ) : ChatItem()
    data class ThinkingBlock(val reasoning: String) : ChatItem()
    data class LoadingMoreHeader(val isLoading: Boolean) : ChatItem()
}

private val dayFormat by lazy {
    SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).apply {
        timeZone = TimeZone.getDefault()
    }
}

fun dayBoundary(timestampMillis: Long): Long {
    val cal = Calendar.getInstance(TimeZone.getDefault())
    cal.timeInMillis = timestampMillis
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

fun formatDayHeader(timestampMillis: Long): String {
    val todayStart = dayBoundary(System.currentTimeMillis())
    val target = dayBoundary(timestampMillis)

    val cal = Calendar.getInstance(TimeZone.getDefault())
    cal.timeInMillis = todayStart
    cal.add(Calendar.DAY_OF_YEAR, -1)
    val yesterdayStart = cal.timeInMillis

    return when {
        target == todayStart -> "Today"
        target == yesterdayStart -> "Yesterday"
        else -> dayFormat.format(Date(timestampMillis))
    }
}

fun buildChatItems(
    messages: List<Message>,
    streamedContent: String? = null,
    toolCards: List<ToolCardState> = emptyList(),
    includeLoadMore: Boolean = false,
    isLoadingMore: Boolean = false
): List<ChatItem> {
    val items = mutableListOf<ChatItem>()
    var lastDay: Long? = null

    for (msg in messages) {
        val day = dayBoundary(msg.createdAt)
        if (day != lastDay) {
            items.add(
                ChatItem.DateHeader(
                    date = formatDayHeader(msg.createdAt),
                    rawDateMillis = day
                )
            )
            lastDay = day
        }
        items.add(ChatItem.MessageItem(msg))
    }

    if (toolCards.isNotEmpty()) {
        items.addAll(toolCards.map { ChatItem.ToolCard(it.id, it.name, it.status, it.isComplete, it.emoji) })
    }

    if (!streamedContent.isNullOrEmpty()) {
        items.add(ChatItem.StreamingContent(streamedContent))
    }

    val reversedItems = items.reversed()

    return if (includeLoadMore) {
        reversedItems + ChatItem.LoadingMoreHeader(isLoading = isLoadingMore)
    } else {
        reversedItems
    }
}
