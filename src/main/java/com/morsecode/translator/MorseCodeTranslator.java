package com.morsecode.translator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Core translation engine for converting between English text and International Morse Code.
 * Uses a single HashMap for English-to-Morse mapping and a reverse lookup helper for decoding.
 */
public class MorseCodeTranslator {

    /**
     * Custom checked exception thrown when input validation or Morse decoding fails.
     */
    public static class MorseTranslationException extends Exception {
        public MorseTranslationException(String message) {
            super(message);
        }
    }

    /**
     * Immutable data transfer object used to display entries in the Morse Code Reference Chart.
     */
    public static class ReferenceEntry {
        private final char character;
        private final String morseCode;
        private final String label;
        private final String category;

        public ReferenceEntry(char character, String morseCode, String label, String category) {
            this.character = character;
            this.morseCode = morseCode;
            this.label = label;
            this.category = category;
        }

        public char getCharacter() {
            return character;
        }

        public String getMorseCode() {
            return morseCode;
        }

        public String getLabel() {
            return label;
        }

        public String getCategory() {
            return category;
        }
    }

    private static final HashMap<Character, String> MORSE_CODE_MAP = new HashMap<>();

    static {
        // Letters A-Z
        MORSE_CODE_MAP.put('A', ".-");
        MORSE_CODE_MAP.put('B', "-...");
        MORSE_CODE_MAP.put('C', "-.-.");
        MORSE_CODE_MAP.put('D', "-..");
        MORSE_CODE_MAP.put('E', ".");
        MORSE_CODE_MAP.put('F', "..-.");
        MORSE_CODE_MAP.put('G', "--.");
        MORSE_CODE_MAP.put('H', "....");
        MORSE_CODE_MAP.put('I', "..");
        MORSE_CODE_MAP.put('J', ".---");
        MORSE_CODE_MAP.put('K', "-.-");
        MORSE_CODE_MAP.put('L', ".-..");
        MORSE_CODE_MAP.put('M', "--");
        MORSE_CODE_MAP.put('N', "-.");
        MORSE_CODE_MAP.put('O', "---");
        MORSE_CODE_MAP.put('P', ".--.");
        MORSE_CODE_MAP.put('Q', "--.-");
        MORSE_CODE_MAP.put('R', ".-.");
        MORSE_CODE_MAP.put('S', "...");
        MORSE_CODE_MAP.put('T', "-");
        MORSE_CODE_MAP.put('U', "..-");
        MORSE_CODE_MAP.put('V', "...-");
        MORSE_CODE_MAP.put('W', ".--");
        MORSE_CODE_MAP.put('X', "-..-");
        MORSE_CODE_MAP.put('Y', "-.--");
        MORSE_CODE_MAP.put('Z', "--..");

        // Digits 0-9
        MORSE_CODE_MAP.put('0', "-----");
        MORSE_CODE_MAP.put('1', ".----");
        MORSE_CODE_MAP.put('2', "..---");
        MORSE_CODE_MAP.put('3', "...--");
        MORSE_CODE_MAP.put('4', "....-");
        MORSE_CODE_MAP.put('5', ".....");
        MORSE_CODE_MAP.put('6', "-....");
        MORSE_CODE_MAP.put('7', "--...");
        MORSE_CODE_MAP.put('8', "---..");
        MORSE_CODE_MAP.put('9', "----.");

        // Common International Morse punctuation
        MORSE_CODE_MAP.put('.', ".-.-.-");
        MORSE_CODE_MAP.put(',', "--..--");
        MORSE_CODE_MAP.put('?', "..--..");
        MORSE_CODE_MAP.put('\'', ".----.");
        MORSE_CODE_MAP.put('!', "-.-.--");
        MORSE_CODE_MAP.put('/', "-..-.");
        MORSE_CODE_MAP.put('(', "-.--.");
        MORSE_CODE_MAP.put(')', "-.--.-");
        MORSE_CODE_MAP.put('&', ".-...");
        MORSE_CODE_MAP.put(':', "---...");
        MORSE_CODE_MAP.put(';', "-.-.-.");
        MORSE_CODE_MAP.put('=', "-...-");
        MORSE_CODE_MAP.put('+', ".-.-.");
        MORSE_CODE_MAP.put('-', "-....-");
        MORSE_CODE_MAP.put('_', "..--.-");
        MORSE_CODE_MAP.put('"', ".-..-.");
        MORSE_CODE_MAP.put('$', "...-..-");
        MORSE_CODE_MAP.put('@', ".--.-.");
    }

    /**
     * Converts English text into International Morse Code.
     * Letters are separated by single spaces and words are separated by " / ".
     *
     * @param englishText raw input entered by the user
     * @return formatted International Morse Code string
     * @throws MorseTranslationException if input is blank or contains unsupported characters
     */
    public String englishToMorse(String englishText) throws MorseTranslationException {
        if (englishText == null || englishText.trim().isEmpty()) {
            throw new MorseTranslationException("Please enter English text before translating.");
        }

        String normalized = englishText.trim().toUpperCase();
        String[] words = normalized.split("\\s+");

        // Validate all characters first so unsupported symbols are clearly reported instead of dropped.
        Set<Character> unsupportedChars = new LinkedHashSet<>();
        for (String word : words) {
            for (int i = 0; i < word.length(); i++) {
                char current = word.charAt(i);
                if (!MORSE_CODE_MAP.containsKey(current)) {
                    unsupportedChars.add(current);
                }
            }
        }

        if (!unsupportedChars.isEmpty()) {
            throw new MorseTranslationException(
                "Unsupported character(s) found: " + formatCharacterList(unsupportedChars)
                    + ". Only A-Z, 0-9, and standard punctuation are supported."
            );
        }

        StringBuilder result = new StringBuilder();
        for (int wordIndex = 0; wordIndex < words.length; wordIndex++) {
            String word = words[wordIndex];
            if (wordIndex > 0) {
                result.append(" / ");
            }
            for (int charIndex = 0; charIndex < word.length(); charIndex++) {
                if (charIndex > 0) {
                    result.append(' ');
                }
                result.append(MORSE_CODE_MAP.get(word.charAt(charIndex)));
            }
        }

        return result.toString();
    }

    /**
     * Decodes International Morse Code into uppercase English text.
     * Spaces separate individual Morse letters and "/" separates words.
     *
     * @param morseText Morse code sequence entered by the user
     * @return decoded English text
     * @throws MorseTranslationException if input is blank, malformed, or contains unknown sequences
     */
    public String morseToEnglish(String morseText) throws MorseTranslationException {
        if (morseText == null || morseText.trim().isEmpty()) {
            throw new MorseTranslationException("Please enter Morse code before decoding.");
        }

        String trimmed = morseText.trim();

        // Reject characters outside the Morse alphabet ('.', '-', '/', and whitespace).
        Set<Character> invalidSymbols = new LinkedHashSet<>();
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (c != '.' && c != '-' && c != '/' && !Character.isWhitespace(c)) {
                invalidSymbols.add(c);
            }
        }

        if (!invalidSymbols.isEmpty()) {
            throw new MorseTranslationException(
                "Invalid symbol(s) in Morse input: " + formatCharacterList(invalidSymbols)
                    + ". Use only dots (.), dashes (-), spaces, and '/' for word breaks."
            );
        }

        String[] rawWords = trimmed.split("/", -1);
        List<String> invalidSequences = new ArrayList<>();
        StringBuilder decodedText = new StringBuilder();

        for (int wordIndex = 0; wordIndex < rawWords.length; wordIndex++) {
            String wordSegment = rawWords[wordIndex].trim();
            if (wordSegment.isEmpty()) {
                throw new MorseTranslationException(
                    "Invalid word separator '/': ensure Morse symbols appear on both sides of '/'."
                );
            }

            if (wordIndex > 0) {
                decodedText.append(' ');
            }

            String[] tokens = wordSegment.split("\\s+");
            for (String token : tokens) {
                Character decodedChar = findCharacterForMorse(token);
                if (decodedChar == null) {
                    invalidSequences.add(token);
                } else {
                    decodedText.append(decodedChar);
                }
            }
        }

        if (!invalidSequences.isEmpty()) {
            throw new MorseTranslationException(
                "Unrecognized Morse sequence(s): " + String.join(", ", invalidSequences)
                    + ". Check spacing or open the Reference Chart."
            );
        }

        return decodedText.toString();
    }

    /**
     * Performs a reverse lookup against MORSE_CODE_MAP to find the character matching a Morse token.
     *
     * @param morseToken dot-dash sequence for a single character
     * @return matching English character, or null if not found
     */
    private Character findCharacterForMorse(String morseToken) {
        for (Map.Entry<Character, String> entry : MORSE_CODE_MAP.entrySet()) {
            if (entry.getValue().equals(morseToken)) {
                return entry.getKey();
            }
        }
        return null;
    }

    /**
     * Returns an ordered list of all supported characters and their Morse codes for the Reference Chart.
     *
     * @return ordered list of reference entries grouped by Letters, Digits, and Punctuation
     */
    public List<ReferenceEntry> getReferenceEntries() {
        List<ReferenceEntry> entries = new ArrayList<>();

        for (char c = 'A'; c <= 'Z'; c++) {
            entries.add(new ReferenceEntry(c, MORSE_CODE_MAP.get(c), String.valueOf(c), "Letters (A-Z)"));
        }

        for (char c = '0'; c <= '9'; c++) {
            entries.add(new ReferenceEntry(c, MORSE_CODE_MAP.get(c), String.valueOf(c), "Numbers (0-9)"));
        }

        char[] punctuationOrder = {
            '.', ',', '?', '\'', '!', '/', '(', ')', '&', ':', ';', '=', '+', '-', '_', '"', '$', '@'
        };
        String[] punctuationLabels = {
            "Period (.)", "Comma (,)", "Question (?)", "Apostrophe (')", "Exclamation (!)",
            "Slash (/)", "Open Paren (()", "Close Paren ())", "Ampersand (&)", "Colon (:)",
            "Semicolon (;)", "Equals (=)", "Plus (+)", "Hyphen (-)", "Underscore (_)",
            "Quote (\")", "Dollar ($)", "At Sign (@)"
        };

        for (int i = 0; i < punctuationOrder.length; i++) {
            char symbol = punctuationOrder[i];
            entries.add(new ReferenceEntry(symbol, MORSE_CODE_MAP.get(symbol), punctuationLabels[i], "Punctuation"));
        }

        return entries;
    }

    private String formatCharacterList(Set<Character> characters) {
        List<String> formatted = new ArrayList<>();
        for (Character c : characters) {
            formatted.add("'" + c + "'");
        }
        return String.join(", ", formatted);
    }
}
