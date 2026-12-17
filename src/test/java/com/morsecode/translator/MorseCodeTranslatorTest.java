package com.morsecode.translator;

import com.morsecode.translator.MorseCodeTranslator.MorseTranslationException;

/**
 * Self-contained verification suite for MorseCodeTranslator without external test libraries.
 * Run directly in an IDE or with `java` after compiling classes.
 */
public class MorseCodeTranslatorTest {

    public static void main(String[] args) throws MorseTranslationException {
        MorseCodeTranslator translator = new MorseCodeTranslator();

        // 1. English to Morse (mixed case, word separation, whitespace trimming)
        assertEquals(
            ".... . .-.. .-.. --- / .-- --- .-. .-.. -..",
            translator.englishToMorse("  Hello World  "),
            "English to Morse basic words"
        );

        // 2. Numbers 0-9
        assertEquals(
            "----- .---- ..--- ...-- ....- ..... -.... --... ---.. ----.",
            translator.englishToMorse("0123456789"),
            "Digits 0-9 encoding"
        );

        // 3. Punctuation
        assertEquals(
            ".-.-.- --..-- ..--.. -.-.-- .--.-.",
            translator.englishToMorse(".,?!@"),
            "Punctuation encoding"
        );

        // 4. Morse to English decoding
        assertEquals(
            "SOS 2026!",
            translator.morseToEnglish("... --- ... / ..--- ----- ..--- -.... -.-.--"),
            "Morse to English decoding"
        );

        // 5. Empty input validation
        assertThrows(() -> translator.englishToMorse("   "), "Empty English input throws");
        assertThrows(() -> translator.morseToEnglish("   "), "Empty Morse input throws");

        // 6. Unsupported English character validation
        assertThrows(() -> translator.englishToMorse("Hello #World"), "Unsupported English character throws");

        // 7. Invalid Morse sequence and invalid symbol validation
        assertThrows(() -> translator.morseToEnglish("... --- ........"), "Invalid Morse sequence throws");
        assertThrows(() -> translator.morseToEnglish("... ABC ..."), "Invalid symbol in Morse throws");
        assertThrows(() -> translator.morseToEnglish(".- / "), "Trailing slash in Morse throws");

        System.out.println("All MorseCodeTranslator verification checks passed.");
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    private static void assertEquals(String expected, String actual, String testName) {
        if (!expected.equals(actual)) {
            throw new AssertionError(testName + " failed. Expected [" + expected + "] but got [" + actual + "]");
        }
    }

    private static void assertThrows(ThrowingAction action, String testName) {
        try {
            action.run();
        } catch (MorseTranslationException expected) {
            return;
        } catch (Exception other) {
            throw new AssertionError(testName + " threw unexpected exception: " + other.getClass().getName());
        }
        throw new AssertionError(testName + " did not throw MorseTranslationException.");
    }
}
