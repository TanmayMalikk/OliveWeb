package com.olive.app.ui.users.shared.messaging

import com.olive.app.data.messaging.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class ChatInfoItemsTest {
    @Test
    fun voiceMessagesStayOutOfSharedDocuments() {
        val items = sharedChatItems(listOf(
            ChatMessage("voice", "user", "User", "SHARED_VOICE:audio:Voice message.m4a", 1),
            ChatMessage("file", "user", "User", "SHARED_MEDIA:document:Report.pdf", 2),
            ChatMessage("text", "user", "User", "Hello", 3),
            ChatMessage("unsent", "user", "User", "SHARED_MEDIA:deleted:Deleted.pdf", 4, unsent = true),
        ))
        assertEquals(listOf("document"), items.map { it.id })
        assertEquals("Report.pdf", items.single().title)
    }
}
