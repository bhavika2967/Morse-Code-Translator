package com.morsecode.translator

enum class ReferenceCategory(val title: String) {
    LETTERS("Letters (A-Z)"),
    NUMBERS("Numbers (0-9)"),
    PUNCTUATION("Punctuation")
}

data class ReferenceEntry(
    val character: Char,
    val morseCode: String,
    val label: String,
    val category: ReferenceCategory
)

class MorseTranslationException(message: String) : Exception(message)

object MorseCodeTranslator {

    private val morseCodeMap: LinkedHashMap<Char, String> = linkedMapOf(
        // Letters A-Z
        'A' to ".-",
        'B' to "-...",
        'C' to "-.-.",
        'D' to "-..",
        'E' to ".",
        'F' to "..-.",
        'G' to "--.",
        'H' to "....",
        'I' to "..",
        'J' to ".---",
        'K' to "-.-",
        'L' to ".-..",
        'M' to "--",
        'N' to "-.",
        'O' to "---",
        'P' to ".--.",
        'Q' to "--.-",
        'R' to ".-.",
        'S' to "...",
        'T' to "-",
        'U' to "..-",
        'V' to "...-",
        'W' to ".--",
        'X' to "-..-",
        'Y' to "-.--",
        'Z' to "--..",
        // Numbers 0-9
        '0' to "-----",
        '1' to ".----",
        '2' to "..---",
        '3' to "...--",
        '4' to "....-",
        '5' to ".....",
        '6' to "-....",
        '7' to "--...",
        '8' to "---..",
        '9' to "----.",
        // Punctuation (ITU-R M.1677)
        '.' to ".-.-.-",
        ',' to "--..--",
        '?' to "..--..",
        '\'' to ".----.",
        '!' to "-.-.--",
        '/' to "-..-.",
        '(' to "-.--.",
        ')' to "-.--.-",
        '&' to ".-...",
        ':' to "---...",
        ';' to "-.-.-.",
        '=' to "-...-",
        '+' to ".-.-.",
        '-' to "-....-",
        '_' to "..--.-",
        '"' to ".-..-.",
        '$' to "...-..-",
        '@' to ".--.-."
    )

    private val reverseMorseMap: Map<String, Char> = morseCodeMap.entries.associate { (k, v) -> v to k }

    @Throws(MorseTranslationException::class)
    fun englishToMorse(englishText: String?): String {
        if (englishText.isNullOrBlank()) {
            throw MorseTranslationException("Please enter English text before translating.")
        }

        val normalized = englishText.trim().uppercase()
        val words = normalized.split(Regex("\\s+"))
        val unsupported = linkedSetOf<Char>()

        for (word in words) {
            for (ch in word) {
                if (!morseCodeMap.containsKey(ch)) {
                    unsupported.add(ch)
                }
            }
        }

        if (unsupported.isNotEmpty()) {
            val formatted = unsupported.joinToString(", ") { "'$it'" }
            throw MorseTranslationException(
                "Unsupported character(s) found: $formatted. Only A-Z, 0-9, and standard punctuation are supported."
            )
        }

        return words.joinToString(" / ") { word ->
            word.map { ch -> morseCodeMap.getValue(ch) }.joinToString(" ")
        }
    }

    @Throws(MorseTranslationException::class)
    fun morseToEnglish(morseText: String?): String {
        if (morseText.isNullOrBlank()) {
            throw MorseTranslationException("Please enter Morse code before decoding.")
        }

        val trimmed = morseText.trim()
        val invalidSymbols = linkedSetOf<Char>()
        for (ch in trimmed) {
            if (ch != '.' && ch != '-' && ch != '/' && !ch.isWhitespace()) {
                invalidSymbols.add(ch)
            }
        }

        if (invalidSymbols.isNotEmpty()) {
            val formatted = invalidSymbols.joinToString(", ") { "'$it'" }
            throw MorseTranslationException(
                "Invalid symbol(s) in Morse input: $formatted. Use only dots (.), dashes (-), spaces, and '/' for word breaks."
            )
        }

        val rawWords = trimmed.split('/')
        val invalidSequences = mutableListOf<String>()
        val decodedWords = mutableListOf<String>()

        for (rawWord in rawWords) {
            val segment = rawWord.trim()
            if (segment.isEmpty()) {
                throw MorseTranslationException(
                    "Invalid word separator '/': ensure Morse symbols appear on both sides of '/'."
                )
            }
            val tokens = segment.split(Regex("\\s+"))
            val wordBuilder = StringBuilder()
            for (token in tokens) {
                val match = reverseMorseMap[token]
                if (match == null) {
                    invalidSequences.add(token)
                } else {
                    wordBuilder.append(match)
                }
            }
            decodedWords.add(wordBuilder.toString())
        }

        if (invalidSequences.isNotEmpty()) {
            throw MorseTranslationException(
                "Unrecognized Morse sequence(s): ${invalidSequences.joinToString(", ")}. Check spacing or open the Reference Chart."
            )
        }

        return decodedWords.joinToString(" ")
    }

    val referenceEntries: List<ReferenceEntry> by lazy {
        val letters = ('A'..'Z').map { ch ->
            ReferenceEntry(ch, morseCodeMap.getValue(ch), ch.toString(), ReferenceCategory.LETTERS)
        }
        val numbers = ('0'..'9').map { ch ->
            ReferenceEntry(ch, morseCodeMap.getValue(ch), ch.toString(), ReferenceCategory.NUMBERS)
        }
        val punctuationLabels = listOf(
            '.' to "Period (.)",
            ',' to "Comma (,)",
            '?' to "Question (?)",
            '\'' to "Apostrophe (')",
            '!' to "Exclamation (!)",
            '/' to "Slash (/)",
            '(' to "Open Paren (()",
            ')' to "Close Paren ())",
            '&' to "Ampersand (&)",
            ':' to "Colon (:)",
            ';' to "Semicolon (;)",
            '=' to "Equals (=)",
            '+' to "Plus (+)",
            '-' to "Hyphen (-)",
            '_' to "Underscore (_)",
            '"' to "Quote (\")",
            '$' to "Dollar ($)",
            '@' to "At Sign (@)"
        )
        val punctuation = punctuationLabels.map { (ch, label) ->
            ReferenceEntry(ch, morseCodeMap.getValue(ch), label, ReferenceCategory.PUNCTUATION)
        }
        letters + numbers + punctuation
    }
}
