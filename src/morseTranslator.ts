export interface ReferenceEntry {
  character: string;
  morseCode: string;
  label: string;
  category: 'Letters (A-Z)' | 'Numbers (0-9)' | 'Punctuation';
}

export class MorseTranslationError extends Error {
  constructor(message: string) {
    super(message);
    this.name = 'MorseTranslationError';
  }
}

const MORSE_CODE_MAP = new Map<string, string>([
  // Letters A-Z
  ['A', '.-'],
  ['B', '-...'],
  ['C', '-.-.'],
  ['D', '-..'],
  ['E', '.'],
  ['F', '..-.'],
  ['G', '--.'],
  ['H', '....'],
  ['I', '..'],
  ['J', '.---'],
  ['K', '-.-'],
  ['L', '.-..'],
  ['M', '--'],
  ['N', '-.'],
  ['O', '---'],
  ['P', '.--.'],
  ['Q', '--.-'],
  ['R', '.-.'],
  ['S', '...'],
  ['T', '-'],
  ['U', '..-'],
  ['V', '...-'],
  ['W', '.--'],
  ['X', '-..-'],
  ['Y', '-.--'],
  ['Z', '--..'],
  // Numbers 0-9
  ['0', '-----'],
  ['1', '.----'],
  ['2', '..---'],
  ['3', '...--'],
  ['4', '....-'],
  ['5', '.....'],
  ['6', '-....'],
  ['7', '--...'],
  ['8', '---..'],
  ['9', '----.'],
  // Common International Morse punctuation
  ['.', '.-.-.-'],
  [',', '--..--'],
  ['?', '..--..'],
  ["'", '.----.'],
  ['!', '-.-.--'],
  ['/', '-..-.'],
  ['(', '-.--.'],
  [')', '-.--.-'],
  ['&', '.-...'],
  [':', '---...'],
  [';', '-.-.-.'],
  ['=', '-...-'],
  ['+', '.-.-.'],
  ['-', '-....-'],
  ['_', '..--.-'],
  ['"', '.-..-.'],
  ['$', '...-..-'],
  ['@', '.--.-.'],
]);

function findCharacterForMorse(token: string): string | null {
  for (const [char, code] of MORSE_CODE_MAP.entries()) {
    if (code === token) {
      return char;
    }
  }
  return null;
}

export function englishToMorse(englishText: string): string {
  if (!englishText || englishText.trim().length === 0) {
    throw new MorseTranslationError('Please enter English text before translating.');
  }

  const normalized = englishText.trim().toUpperCase();
  const words = normalized.split(/\s+/);

  const unsupported = new Set<string>();
  for (const word of words) {
    for (const ch of word) {
      if (!MORSE_CODE_MAP.has(ch)) {
        unsupported.add(ch);
      }
    }
  }

  if (unsupported.size > 0) {
    const formatted = Array.from(unsupported)
      .map((c) => `'${c}'`)
      .join(', ');
    throw new MorseTranslationError(
      `Unsupported character(s) found: ${formatted}. Only A-Z, 0-9, and standard punctuation are supported.`
    );
  }

  return words
    .map((word) =>
      Array.from(word)
        .map((ch) => MORSE_CODE_MAP.get(ch)!)
        .join(' ')
    )
    .join(' / ');
}

export function morseToEnglish(morseText: string): string {
  if (!morseText || morseText.trim().length === 0) {
    throw new MorseTranslationError('Please enter Morse code before decoding.');
  }

  const trimmed = morseText.trim();
  const invalidSymbols = new Set<string>();
  for (const ch of trimmed) {
    if (ch !== '.' && ch !== '-' && ch !== '/' && !/\s/.test(ch)) {
      invalidSymbols.add(ch);
    }
  }

  if (invalidSymbols.size > 0) {
    const formatted = Array.from(invalidSymbols)
      .map((c) => `'${c}'`)
      .join(', ');
    throw new MorseTranslationError(
      `Invalid symbol(s) in Morse input: ${formatted}. Use only dots (.), dashes (-), spaces, and '/' for word breaks.`
    );
  }

  const rawWords = trimmed.split('/');
  const invalidSequences: string[] = [];
  const decodedWords: string[] = [];

  for (const rawWord of rawWords) {
    const segment = rawWord.trim();
    if (segment.length === 0) {
      throw new MorseTranslationError(
        "Invalid word separator '/': ensure Morse symbols appear on both sides of '/'."
      );
    }

    const tokens = segment.split(/\s+/);
    let wordResult = '';
    for (const token of tokens) {
      const match = findCharacterForMorse(token);
      if (match === null) {
        invalidSequences.push(token);
      } else {
        wordResult += match;
      }
    }
    decodedWords.push(wordResult);
  }

  if (invalidSequences.length > 0) {
    throw new MorseTranslationError(
      `Unrecognized Morse sequence(s): ${invalidSequences.join(', ')}. Check spacing or open the Reference Chart.`
    );
  }

  return decodedWords.join(' ');
}

export const REFERENCE_ENTRIES: ReferenceEntry[] = [
  ...'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('').map((c) => ({
    character: c,
    morseCode: MORSE_CODE_MAP.get(c)!,
    label: c,
    category: 'Letters (A-Z)' as const,
  })),
  ...'0123456789'.split('').map((c) => ({
    character: c,
    morseCode: MORSE_CODE_MAP.get(c)!,
    label: c,
    category: 'Numbers (0-9)' as const,
  })),
  ...[
    ['.', 'Period (.)'],
    [',', 'Comma (,)'],
    ['?', 'Question (?)'],
    ["'", "Apostrophe (')"],
    ['!', 'Exclamation (!)'],
    ['/', 'Slash (/)'],
    ['(', 'Open Paren (()'],
    [')', 'Close Paren ())'],
    ['&', 'Ampersand (&)'],
    [':', 'Colon (:)'],
    [';', 'Semicolon (;)'],
    ['=', 'Equals (=)'],
    ['+', 'Plus (+)'],
    ['-', 'Hyphen (-)'],
    ['_', 'Underscore (_)'],
    ['"', 'Quote (")'],
    ['$', 'Dollar ($)'],
    ['@', 'At Sign (@)'],
  ].map(([c, label]) => ({
    character: c,
    morseCode: MORSE_CODE_MAP.get(c)!,
    label,
    category: 'Punctuation' as const,
  })),
];
