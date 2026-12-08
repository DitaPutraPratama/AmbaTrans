package com.ambatrans.app.bubble

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickChoicesTest {
    @Test
    fun `engines lists ML Kit, keyed engines and the current one`() {
        val keyed = setOf("groq", "deepl")
        assertEquals(listOf("mlkit", "deepl", "groq", "openai"), QuickChoices.engines("openai") { it in keyed })
        assertEquals(listOf("mlkit"), QuickChoices.engines("mlkit") { false })
    }

    @Test
    fun `picking a new language changes only that side`() {
        assertEquals("ja" to "id", QuickChoices.pickLanguage("en", "id", Picker.SOURCE, "ja"))
        assertEquals("en" to "ja", QuickChoices.pickLanguage("en", "id", Picker.TARGET, "ja"))
        assertEquals("auto" to "id", QuickChoices.pickLanguage("en", "id", Picker.SOURCE, "auto"))
    }

    @Test
    fun `picking the other side's language swaps the pair`() {
        assertEquals("id" to "en", QuickChoices.pickLanguage("en", "id", Picker.SOURCE, "id"))
        assertEquals("id" to "en", QuickChoices.pickLanguage("en", "id", Picker.TARGET, "en"))
    }

    @Test
    fun `no change or a swap that would make the target auto gives null`() {
        assertNull(QuickChoices.pickLanguage("en", "id", Picker.SOURCE, "en"))
        assertNull(QuickChoices.pickLanguage("auto", "id", Picker.SOURCE, "id"))
    }
}
