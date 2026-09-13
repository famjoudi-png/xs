package com.example.remixstudio.data

import com.example.remixstudio.data.network.GeminiCandidate
import com.example.remixstudio.data.network.GeminiContent
import com.example.remixstudio.data.network.GeminiPart
import com.example.remixstudio.data.network.GeminiGenerateRequest
import com.example.remixstudio.data.network.GeminiGenerateResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

/**
 * NetworkLayerTest
 *
 * Unit tests validating Gemini API model request and response serialization data structures.
 */
class NetworkLayerTest {

    @Test
    fun `GeminiGenerateResponse data model structure`() {
        val response = GeminiGenerateResponse(
            candidates = listOf(
                GeminiCandidate(
                    content = GeminiContent(
                        parts = listOf(GeminiPart(text = "Generated AI Response"))
                    ),
                    finishReason = "STOP"
                )
            )
        )

        assertNotNull(response.candidates)
        assertEquals(1, response.candidates?.size)
        assertEquals("Generated AI Response", response.candidates?.get(0)?.content?.parts?.get(0)?.text)
        assertEquals("STOP", response.candidates?.get(0)?.finishReason)
    }

    @Test
    fun `GeminiGenerateRequest structure creation`() {
        val request = GeminiGenerateRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = "Remix this campaign script"))
                )
            )
        )

        assertEquals(1, request.contents.size)
        assertEquals("Remix this campaign script", request.contents[0].parts[0].text)
    }
}
