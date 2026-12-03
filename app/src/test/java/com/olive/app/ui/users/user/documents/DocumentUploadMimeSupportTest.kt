package com.olive.app.ui.users.user.documents

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentUploadMimeSupportTest {

    @Test
    fun `supported upload file MIME types include images videos PDFs text and Word docs`() {
        val supported = SUPPORTED_UPLOAD_FILE_MIME_TYPES.toSet()
        assertTrue("image/*" in supported)
        assertTrue("video/*" in supported)
        assertTrue("application/pdf" in supported)
        assertTrue("text/plain" in supported)
        assertTrue("application/msword" in supported)
        assertTrue(
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" in supported
        )
    }

    @Test
    fun `resolvePickerMimeType preserves explicit MIME types and infers PNG MP4 and PDF fallbacks`() {
        assertEquals("image/png", resolvePickerMimeType("image/png; charset=binary", "evidence.bin"))
        assertEquals("video/mp4", resolvePickerMimeType("video/mp4", "clip.bin"))

        listOf(null, "", "   ", "*/*", "application/octet-stream").forEach { reported ->
            assertEquals("image/png", resolvePickerMimeType(reported, "screenshot.PNG"))
            assertEquals("video/mp4", resolvePickerMimeType(reported, "recording.mp4"))
            assertEquals("application/pdf", resolvePickerMimeType(reported, "report.pdf"))
        }

        assertEquals("application/octet-stream", resolvePickerMimeType(null, "unknown"))
    }
}
