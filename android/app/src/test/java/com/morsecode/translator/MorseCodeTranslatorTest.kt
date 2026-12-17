package com.morsecode.translator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MorseCodeTranslatorTest {

    @Test
    fun englishToMorse_translatesWordsNumbersAndPunctuation() {
        val result = MorseCodeTranslator.englishToMorse("Hello World 2026!")
        assertEquals(
            ".... . .-.. .-.. --- / .-- --- .-. .-.. -.. / ..--- ----- ..--- -.... -.-.--",
            result
        )
    }

    @Test
    fun morseToEnglish_decodesValidMorseSequence() {
        val result = MorseCodeTranslator.morseToEnglish("... --- ... / ..--- ----- ..--- -.... -.-.--")
        assertEquals("SOS 2026!", result)
    }

    @Test
    fun englishToMorse_throwsOnUnsupportedCharacter() {
        assertThrows(MorseTranslationException::class.java) {
            MorseCodeTranslator.englishToMorse("Hello ~ World")
        }
    }

    @Test
    fun morseToEnglish_throwsOnInvalidSymbol() {
        assertThrows(MorseTranslationException::class.java) {
            MorseCodeTranslator.morseToEnglish(".... . .-.. A")
        }
    }

    @Test
    fun morseToEnglish_throwsOnEmptyWordSeparator() {
        assertThrows(MorseTranslationException::class.java) {
            MorseCodeTranslator.morseToEnglish("... / ")
        }
    }
}
