import { useEffect, useRef, useState } from 'react';
import {
  ArrowLeftRight,
  BookOpen,
  Check,
  Copy,
  Delete,
  Eraser,
  Play,
  Radio,
  RotateCcw,
  Share2,
  Square,
  Volume2,
  X,
} from 'lucide-react';
import {
  englishToMorse,
  morseToEnglish,
  MorseTranslationError,
  REFERENCE_ENTRIES,
} from './morseTranslator';
import { MorseWebAudioEngine } from './morseAudio';
import { PWAInstallButton } from './components/PWAInstallButton';
import { OfflineIndicator } from './components/OfflineIndicator';

type Direction = 'ENGLISH_TO_MORSE' | 'MORSE_TO_ENGLISH';

interface FeedbackState {
  type: 'info' | 'error';
  title: string;
  message: string;
}

const INITIAL_FEEDBACK: FeedbackState = {
  type: 'info',
  title: 'Status',
  message: 'Ready. Enter English text, type Morse symbols, or tap the telegraph key.',
};

export default function App() {
  const [direction, setDirection] = useState<Direction>('ENGLISH_TO_MORSE');

  const [englishInput, setEnglishInput] = useState('');
  const [morseOutput, setMorseOutput] = useState('');
  const [morseInput, setMorseInput] = useState('');
  const [englishOutput, setEnglishOutput] = useState('');

  const [wpm, setWpm] = useState(15);
  const [isPlaying, setIsPlaying] = useState(false);
  const [isSignalLit, setIsSignalLit] = useState(false);
  const [screenFlashEnabled, setScreenFlashEnabled] = useState(false);
  const [isKeyHeld, setIsKeyHeld] = useState(false);

  const [feedback, setFeedback] = useState<FeedbackState>(INITIAL_FEEDBACK);
  const [copiedJustNow, setCopiedJustNow] = useState(false);
  const [isReferenceOpen, setIsReferenceOpen] = useState(false);

  const audioEngineRef = useRef<MorseWebAudioEngine | null>(null);
  const keyPressStartRef = useRef<number | null>(null);

  if (!audioEngineRef.current) {
    audioEngineRef.current = new MorseWebAudioEngine();
  }

  useEffect(() => {
    return () => {
      audioEngineRef.current?.stopPlayback();
    };
  }, []);

  const handleTranslate = () => {
    setDirection('ENGLISH_TO_MORSE');
    try {
      const result = englishToMorse(englishInput);
      setMorseOutput(result);
      setFeedback({
        type: 'info',
        title: 'Status',
        message: 'Translated English text to International Morse Code.',
      });
    } catch (error) {
      setMorseOutput('');
      const msg =
        error instanceof MorseTranslationError
          ? error.message
          : 'Unable to translate input.';
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: msg,
      });
    }
  };

  const handleDecode = () => {
    setDirection('MORSE_TO_ENGLISH');
    try {
      const result = morseToEnglish(morseInput);
      setEnglishOutput(result);
      setFeedback({
        type: 'info',
        title: 'Status',
        message: 'Decoded Morse code into English text.',
      });
    } catch (error) {
      setEnglishOutput('');
      const msg =
        error instanceof MorseTranslationError
          ? error.message
          : 'Unable to decode Morse input.';
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: msg,
      });
    }
  };

  const handleSwap = () => {
    if (direction === 'ENGLISH_TO_MORSE') {
      if (!englishInput.trim() && !morseOutput.trim()) {
        setDirection('MORSE_TO_ENGLISH');
        setFeedback({
          type: 'info',
          title: 'Status',
          message: 'Switched active direction to Morse to English.',
        });
        return;
      }
      setMorseInput(morseOutput);
      setEnglishOutput(englishInput.trim().toUpperCase());
      setDirection('MORSE_TO_ENGLISH');
      setFeedback({
        type: 'info',
        title: 'Status',
        message:
          'Swapped output into Morse input and switched direction to Morse to English.',
      });
    } else {
      if (!morseInput.trim() && !englishOutput.trim()) {
        setDirection('ENGLISH_TO_MORSE');
        setFeedback({
          type: 'info',
          title: 'Status',
          message: 'Switched active direction to English to Morse.',
        });
        return;
      }
      setEnglishInput(englishOutput);
      setMorseOutput(morseInput.trim());
      setDirection('ENGLISH_TO_MORSE');
      setFeedback({
        type: 'info',
        title: 'Status',
        message:
          'Swapped output into English input and switched direction to English to Morse.',
      });
    }
  };

  const getActiveOutputText = () => {
    let text = direction === 'ENGLISH_TO_MORSE' ? morseOutput : englishOutput;
    if (!text.trim()) {
      text = direction === 'ENGLISH_TO_MORSE' ? englishOutput : morseOutput;
    }
    return text;
  };

  const handleCopy = async () => {
    const textToCopy = getActiveOutputText();

    if (!textToCopy.trim()) {
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: 'Nothing to copy yet. Translate or decode text first.',
      });
      return;
    }

    try {
      await navigator.clipboard.writeText(textToCopy);
      setCopiedJustNow(true);
      setTimeout(() => setCopiedJustNow(false), 1800);
      setFeedback({
        type: 'info',
        title: 'Status',
        message: 'Copied translated output to your clipboard.',
      });
    } catch {
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: 'Clipboard access is unavailable in this browser context.',
      });
    }
  };

  const handleShare = async () => {
    const textToShare = getActiveOutputText();
    if (!textToShare.trim()) {
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: 'Translate or decode text before sharing.',
      });
      return;
    }

    if (typeof navigator !== 'undefined' && typeof navigator.share === 'function') {
      try {
        await navigator.share({
          title: 'Morse Code Translation',
          text: textToShare,
        });
        setFeedback({
          type: 'info',
          title: 'Status',
          message: 'Shared translation.',
        });
        return;
      } catch (err) {
        if ((err as Error)?.name === 'AbortError') return;
      }
    }

    await handleCopy();
  };

  const handleClear = () => {
    handleStopAudio();
    setEnglishInput('');
    setMorseOutput('');
    setMorseInput('');
    setEnglishOutput('');
    setFeedback({
      type: 'info',
      title: 'Status',
      message: 'Cleared all input and output fields.',
    });
  };

  const handleReset = () => {
    handleStopAudio();
    setEnglishInput('');
    setMorseOutput('');
    setMorseInput('');
    setEnglishOutput('');
    setWpm(15);
    setScreenFlashEnabled(false);
    setDirection('ENGLISH_TO_MORSE');
    setFeedback({
      type: 'info',
      title: 'Status',
      message: 'Application reset to its initial state.',
    });
  };

  const handleEnglishChange = (value: string) => {
    setEnglishInput(value);
    setDirection('ENGLISH_TO_MORSE');
    if (feedback.type === 'error') {
      setFeedback({
        type: 'info',
        title: 'Status',
        message: 'Input updated. Tap Translate to Morse when ready.',
      });
    }
  };

  const handleMorseChange = (value: string) => {
    setMorseInput(value);
    setDirection('MORSE_TO_ENGLISH');
    if (feedback.type === 'error') {
      setFeedback({
        type: 'info',
        title: 'Status',
        message: 'Input updated. Tap Decode to English when ready.',
      });
    }
  };

  const appendMorseToken = (token: '.' | '-' | ' ' | '/' | 'BACKSPACE') => {
    let next = morseInput;
    if (token === 'BACKSPACE') {
      next = morseInput.slice(0, -1);
    } else if (token === '/') {
      if (morseInput.length > 0 && !morseInput.endsWith(' ')) {
        next = `${morseInput} / `;
      } else if (!morseInput.endsWith('/ ')) {
        next = `${morseInput}/ `;
      }
    } else {
      next = `${morseInput}${token}`;
    }

    if (token === '.') {
      audioEngineRef.current?.triggerHaptic(30);
    } else if (token === '-') {
      audioEngineRef.current?.triggerHaptic(90);
    } else {
      audioEngineRef.current?.triggerHaptic(15);
    }

    handleMorseChange(next);
  };

  const handleTelegraphKeyDown = () => {
    if (keyPressStartRef.current !== null) return;
    keyPressStartRef.current = performance.now();
    setIsKeyHeld(true);
    setIsSignalLit(true);
    audioEngineRef.current?.startManualTone();
    audioEngineRef.current?.triggerHaptic(25);
  };

  const handleTelegraphKeyUp = () => {
    if (keyPressStartRef.current === null) return;
    const elapsed = performance.now() - keyPressStartRef.current;
    keyPressStartRef.current = null;
    setIsKeyHeld(false);
    setIsSignalLit(false);
    audioEngineRef.current?.stopManualTone();

    const symbol = elapsed >= 210 ? '-' : '.';
    handleMorseChange(`${morseInput}${symbol}`);
  };

  const getPlayableMorse = () => {
    if (direction === 'ENGLISH_TO_MORSE') {
      return morseOutput.trim() || morseInput.trim();
    }
    return morseInput.trim() || morseOutput.trim();
  };

  const handleStopAudio = () => {
    audioEngineRef.current?.stopPlayback();
    setIsPlaying(false);
    setIsSignalLit(false);
  };

  const handleTogglePlay = async () => {
    if (isPlaying) {
      handleStopAudio();
      return;
    }

    const code = getPlayableMorse();
    if (!code) {
      setFeedback({
        type: 'error',
        title: 'Input Notice',
        message: 'Translate English text or enter Morse symbols before playing tone.',
      });
      return;
    }

    setIsPlaying(true);
    setFeedback({
      type: 'info',
      title: 'Status',
      message: `Transmitting Morse tone at ${wpm} WPM.`,
    });

    await audioEngineRef.current?.playMorseSequence(code, wpm, (lit) => {
      setIsSignalLit(lit);
    });

    setIsPlaying(false);
    setIsSignalLit(false);
  };

  const handleInsertFromReference = (character: string, morseCode: string) => {
    if (direction === 'ENGLISH_TO_MORSE') {
      handleEnglishChange(`${englishInput}${character}`);
    } else {
      const prefix =
        morseInput.length > 0 && !morseInput.endsWith(' ') ? ' ' : '';
      handleMorseChange(`${morseInput}${prefix}${morseCode}`);
    }
    setIsReferenceOpen(false);
  };

  const letters = REFERENCE_ENTRIES.filter((e) => e.category === 'Letters (A-Z)');
  const numbers = REFERENCE_ENTRIES.filter((e) => e.category === 'Numbers (0-9)');
  const punctuation = REFERENCE_ENTRIES.filter((e) => e.category === 'Punctuation');

  return (
    <div
      className={`min-h-screen flex flex-col transition-colors duration-75 ${
        screenFlashEnabled && isSignalLit
          ? 'bg-[#FFFDF7] text-[#332923]'
          : 'bg-[#F3EBDD] text-[#332923]'
      }`}
    >
      {/* Main Container */}
      <div className="w-full max-w-[1180px] mx-auto px-4 sm:px-8 pt-5 pb-24 lg:pb-8 flex-1 flex flex-col">
        {/* Header */}
        <header className="pb-4 border-b border-[#CBB89D]">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div>
              <h1 className="font-editorial text-2xl sm:text-4xl font-bold tracking-tight text-[#332923]">
                MORSE CODE TRANSLATOR
              </h1>
              <p className="font-editorial italic text-sm sm:text-lg text-[#665448] mt-0.5">
                Bridging language through dots and dashes
              </p>
            </div>

            <div className="flex items-center gap-3">
              <PWAInstallButton />
              <div className="hidden md:flex flex-col items-end gap-1">
                <div
                  className="font-morse text-sm font-medium tracking-[0.18em] text-[#B66B50]"
                  aria-label="Decorative Morse pattern for MORSE CODE"
                >
                  -- --- .-. ... . &nbsp; -.-. --- -.. .
                </div>
                <div className="text-xs text-[#665448]">
                  Active Direction:{' '}
                  <strong className="font-semibold text-[#332923]">
                    {direction === 'ENGLISH_TO_MORSE'
                      ? 'English to Morse'
                      : 'Morse to English'}
                  </strong>
                </div>
              </div>
            </div>
          </div>
        </header>

        <main className="flex-1 flex flex-col gap-5 py-5">
          {/* Two-Way Translation Workspace (Tabbed on Mobile, Side-by-Side on Desktop) */}
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
            {/* Panel 1: English -> Morse */}
            <section
              aria-labelledby="english-panel-heading"
              className={`${
                direction === 'ENGLISH_TO_MORSE' ? 'flex' : 'hidden lg:flex'
              } bg-[#EFE5D3] rounded-xl p-4 sm:p-5 flex-col gap-3.5 transition-colors shadow-[0_2px_10px_rgba(51,41,35,0.06)] ${
                direction === 'ENGLISH_TO_MORSE'
                  ? 'border-[1.5px] border-[#B66B50]'
                  : 'border border-[#C9B59B]'
              }`}
            >
              <div className="flex items-baseline justify-between gap-2">
                <h2
                  id="english-panel-heading"
                  className="font-editorial text-xl font-bold text-[#332923]"
                >
                  English to Morse Code
                </h2>
                <span className="text-xs text-[#6F5D50] whitespace-nowrap">
                  A–Z · 0–9 · Punctuation
                </span>
              </div>

              <div className="flex flex-col gap-1.5 flex-1">
                <label
                  htmlFor="english-input"
                  className="text-xs font-semibold text-[#4D3F36]"
                >
                  English Input
                </label>
                <textarea
                  id="english-input"
                  value={englishInput}
                  onChange={(e) => handleEnglishChange(e.target.value)}
                  placeholder="Type English text here (e.g., Hello World 2026!)..."
                  rows={4}
                  className="w-full flex-1 min-h-[112px] rounded-lg bg-[#FAF7F0] border border-[#C5B299] px-3.5 py-2.5 text-base sm:text-sm text-[#332923] placeholder:text-[#9A8879] focus:outline-none focus:border-[#B66B50] focus:ring-1 focus:ring-[#B66B50] resize-y"
                />
              </div>

              <div className="flex items-center justify-between gap-3">
                <button
                  type="button"
                  onClick={() => handleEnglishChange('Hello World 2026!')}
                  className="min-h-[44px] px-2 text-xs font-medium text-[#665448] hover:text-[#332923] underline underline-offset-2 cursor-pointer whitespace-nowrap"
                >
                  Insert sample text
                </button>
                <button
                  type="button"
                  onClick={handleTranslate}
                  className="min-h-[44px] px-5 py-2.5 rounded-lg bg-[#B66B50] hover:bg-[#A25A40] active:bg-[#8E4D36] text-[#FAF7F0] text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                >
                  Translate to Morse
                </button>
              </div>

              <div className="flex flex-col gap-1.5 flex-1">
                <label
                  htmlFor="morse-output"
                  className="text-xs font-semibold text-[#4D3F36]"
                >
                  Morse Code Output
                </label>
                <textarea
                  id="morse-output"
                  readOnly
                  value={morseOutput}
                  placeholder="Translated Morse code will appear here..."
                  rows={4}
                  className="font-morse w-full flex-1 min-h-[112px] rounded-lg bg-[#F7F1E5] border border-[#C5B299] px-3.5 py-2.5 text-base sm:text-sm text-[#332923] placeholder:text-[#9A8879] focus:outline-none resize-y"
                />
              </div>
            </section>

            {/* Panel 2: Morse -> English */}
            <section
              aria-labelledby="morse-panel-heading"
              className={`${
                direction === 'MORSE_TO_ENGLISH' ? 'flex' : 'hidden lg:flex'
              } bg-[#EFE5D3] rounded-xl p-4 sm:p-5 flex-col gap-3.5 transition-colors shadow-[0_2px_10px_rgba(51,41,35,0.06)] ${
                direction === 'MORSE_TO_ENGLISH'
                  ? 'border-[1.5px] border-[#B66B50]'
                  : 'border border-[#C9B59B]'
              }`}
            >
              <div className="flex items-baseline justify-between gap-2">
                <h2
                  id="morse-panel-heading"
                  className="font-editorial text-xl font-bold text-[#332923]"
                >
                  Morse Code to English
                </h2>
                <span className="text-xs text-[#6F5D50] whitespace-nowrap">
                  Space = letter · / = word
                </span>
              </div>

              <div className="flex flex-col gap-1.5 flex-1">
                <label
                  htmlFor="morse-input"
                  className="text-xs font-semibold text-[#4D3F36]"
                >
                  Morse Code Input
                </label>
                <textarea
                  id="morse-input"
                  value={morseInput}
                  onChange={(e) => handleMorseChange(e.target.value)}
                  placeholder="Tap the telegraph keypad below or enter dots and dashes..."
                  rows={3}
                  className="font-morse w-full flex-1 min-h-[96px] rounded-lg bg-[#FAF7F0] border border-[#C5B299] px-3.5 py-2.5 text-base sm:text-sm text-[#332923] placeholder:text-[#9A8879] focus:outline-none focus:border-[#B66B50] focus:ring-1 focus:ring-[#B66B50] resize-y"
                />
              </div>

              {/* Tactile Telegraph Keypad + Hold-to-Key Pad */}
              <div className="flex flex-col gap-2">
                <div className="grid grid-cols-5 gap-2">
                  <button
                    type="button"
                    onClick={() => appendMorseToken('.')}
                    className="min-h-[44px] rounded-lg bg-[#FAF7F0] hover:bg-[#E7DAC5] active:scale-[0.98] border border-[#B8A389] text-sm font-semibold text-[#332923] transition cursor-pointer whitespace-nowrap"
                  >
                    · Dit
                  </button>
                  <button
                    type="button"
                    onClick={() => appendMorseToken('-')}
                    className="min-h-[44px] rounded-lg bg-[#FAF7F0] hover:bg-[#E7DAC5] active:scale-[0.98] border border-[#B8A389] text-sm font-semibold text-[#332923] transition cursor-pointer whitespace-nowrap"
                  >
                    − Dah
                  </button>
                  <button
                    type="button"
                    onClick={() => appendMorseToken(' ')}
                    className="min-h-[44px] rounded-lg bg-[#FAF7F0] hover:bg-[#E7DAC5] active:scale-[0.98] border border-[#B8A389] text-xs font-semibold text-[#332923] transition cursor-pointer whitespace-nowrap"
                  >
                    Space
                  </button>
                  <button
                    type="button"
                    onClick={() => appendMorseToken('/')}
                    className="min-h-[44px] rounded-lg bg-[#FAF7F0] hover:bg-[#E7DAC5] active:scale-[0.98] border border-[#B8A389] text-xs font-semibold text-[#332923] transition cursor-pointer whitespace-nowrap"
                  >
                    / Word
                  </button>
                  <button
                    type="button"
                    aria-label="Delete last Morse character"
                    onClick={() => appendMorseToken('BACKSPACE')}
                    className="min-h-[44px] rounded-lg bg-[#FAF7F0] hover:bg-[#E7DAC5] active:scale-[0.98] border border-[#B8A389] flex items-center justify-center text-[#332923] transition cursor-pointer"
                  >
                    <Delete className="w-4 h-4" />
                  </button>
                </div>

                <button
                  type="button"
                  onPointerDown={handleTelegraphKeyDown}
                  onPointerUp={handleTelegraphKeyUp}
                  onPointerLeave={handleTelegraphKeyUp}
                  onPointerCancel={handleTelegraphKeyUp}
                  className={`min-h-[48px] w-full rounded-lg border px-4 py-2.5 flex items-center justify-center gap-2 text-sm font-semibold select-none touch-none transition cursor-pointer ${
                    isKeyHeld
                      ? 'bg-[#B66B50] border-[#8E4D36] text-[#FAF7F0]'
                      : 'bg-[#FAF7F0] hover:bg-[#E7DAC5] border-[#B66B50] text-[#964D34]'
                  }`}
                >
                  <Radio className="w-4 h-4" />
                  <span>
                    {isKeyHeld
                      ? 'Transmitting Tone — Release to Record'
                      : 'Hold Telegraph Key (Tap = · · Hold = −)'}
                  </span>
                </button>
              </div>

              <div className="flex items-center justify-between gap-3">
                <button
                  type="button"
                  onClick={() =>
                    handleMorseChange(
                      '... --- ... / ..--- ----- ..--- -.... -.-.--'
                    )
                  }
                  className="min-h-[44px] px-2 text-xs font-medium text-[#665448] hover:text-[#332923] underline underline-offset-2 cursor-pointer whitespace-nowrap"
                >
                  Insert sample Morse
                </button>
                <button
                  type="button"
                  onClick={handleDecode}
                  className="min-h-[44px] px-5 py-2.5 rounded-lg bg-[#B66B50] hover:bg-[#A25A40] active:bg-[#8E4D36] text-[#FAF7F0] text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer"
                >
                  Decode to English
                </button>
              </div>

              <div className="flex flex-col gap-1.5 flex-1">
                <label
                  htmlFor="english-output"
                  className="text-xs font-semibold text-[#4D3F36]"
                >
                  English Output
                </label>
                <textarea
                  id="english-output"
                  readOnly
                  value={englishOutput}
                  placeholder="Decoded English text will appear here..."
                  rows={3}
                  className="font-morse w-full flex-1 min-h-[96px] rounded-lg bg-[#F7F1E5] border border-[#C5B299] px-3.5 py-2.5 text-base sm:text-sm text-[#332923] placeholder:text-[#9A8879] focus:outline-none resize-y"
                />
              </div>
            </section>
          </div>

          {/* Signal Playback & Speed Bar */}
          <section
            aria-label="Audio and signal playback"
            className="bg-[#EFE5D3] border border-[#C9B59B] rounded-xl px-4 py-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
          >
            <div className="flex items-center gap-3">
              <div
                aria-label={isSignalLit ? 'Signal active' : 'Signal idle'}
                className={`w-4 h-4 rounded-full border transition-colors shrink-0 ${
                  isSignalLit
                    ? 'bg-[#B66B50] border-[#8E4D36] shadow-[0_0_12px_rgba(182,107,80,0.75)]'
                    : 'bg-[#FAF7F0] border-[#B8A389]'
                }`}
              />
              <div>
                <div className="text-sm font-semibold text-[#332923] flex items-center gap-2">
                  <Volume2 className="w-4 h-4 text-[#B66B50]" />
                  <span>Morse Audio &amp; Visual Signal</span>
                </div>
                <p className="text-xs text-[#665448] tabular-nums">
                  Speed: {wpm} WPM · 650 Hz sine tone with haptic pulse
                </p>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-3 sm:gap-4">
              <label className="flex items-center gap-2 text-xs font-medium text-[#4D3F36]">
                <span className="tabular-nums whitespace-nowrap">{wpm} WPM</span>
                <input
                  type="range"
                  min={5}
                  max={30}
                  value={wpm}
                  onChange={(e) => setWpm(Number(e.target.value))}
                  aria-label="Words per minute speed"
                  className="w-24 sm:w-32 accent-[#B66B50] cursor-pointer"
                />
              </label>

              <label className="inline-flex items-center gap-2 min-h-[44px] px-2 text-xs font-medium text-[#4D3F36] cursor-pointer select-none">
                <input
                  type="checkbox"
                  checked={screenFlashEnabled}
                  onChange={(e) => setScreenFlashEnabled(e.target.checked)}
                  className="w-4 h-4 accent-[#B66B50] rounded"
                />
                <span>Flash Screen</span>
              </label>

              <button
                type="button"
                onClick={handleTogglePlay}
                className={`inline-flex items-center justify-center gap-2 min-h-[44px] px-4 py-2 rounded-lg text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer ${
                  isPlaying
                    ? 'bg-[#8E4D36] text-[#FAF7F0]'
                    : 'bg-[#B66B50] hover:bg-[#A25A40] text-[#FAF7F0]'
                }`}
              >
                {isPlaying ? (
                  <>
                    <Square className="w-4 h-4" />
                    Stop Tone
                  </>
                ) : (
                  <>
                    <Play className="w-4 h-4" />
                    Play Tone
                  </>
                )}
              </button>
            </div>
          </section>

          {/* Action Toolbar */}
          <div className="bg-[#D9C8AF] border border-[#C4B094] rounded-xl px-4 py-3 flex flex-wrap items-center justify-between gap-2.5">
            <div className="flex flex-wrap items-center gap-2">
              <button
                type="button"
                onClick={handleSwap}
                className="inline-flex items-center gap-2 min-h-[44px] px-3.5 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <ArrowLeftRight className="w-4 h-4 text-[#B66B50]" />
                Swap
              </button>

              <button
                type="button"
                onClick={handleCopy}
                className="inline-flex items-center gap-2 min-h-[44px] px-3.5 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                {copiedJustNow ? (
                  <Check className="w-4 h-4 text-[#B66B50]" />
                ) : (
                  <Copy className="w-4 h-4 text-[#B66B50]" />
                )}
                {copiedJustNow ? 'Copied' : 'Copy'}
              </button>

              <button
                type="button"
                onClick={handleShare}
                className="inline-flex items-center gap-2 min-h-[44px] px-3.5 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <Share2 className="w-4 h-4 text-[#B66B50]" />
                Share
              </button>

              <button
                type="button"
                onClick={handleClear}
                className="inline-flex items-center gap-2 min-h-[44px] px-3.5 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <Eraser className="w-4 h-4 text-[#665448]" />
                Clear
              </button>

              <button
                type="button"
                onClick={handleReset}
                className="inline-flex items-center gap-2 min-h-[44px] px-3.5 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors whitespace-nowrap shrink-0 cursor-pointer"
              >
                <RotateCcw className="w-4 h-4 text-[#665448]" />
                Reset
              </button>
            </div>

            <button
              type="button"
              onClick={() => setIsReferenceOpen(true)}
              className="hidden lg:inline-flex items-center gap-2 min-h-[44px] px-4 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#B66B50] text-[#964D34] hover:text-[#FAF7F0] border border-[#B66B50] text-sm font-semibold transition-colors whitespace-nowrap shrink-0 cursor-pointer"
            >
              <BookOpen className="w-4 h-4" />
              Reference Chart
            </button>
          </div>

          {/* Inline Status & Validation Banner */}
          <div
            role={feedback.type === 'error' ? 'alert' : 'status'}
            className={`rounded-lg px-4 py-2.5 border flex items-baseline gap-3 text-sm ${
              feedback.type === 'error'
                ? 'bg-[#F6E6DF] border-[#B66B50] text-[#332923]'
                : 'bg-[#FAF7F0] border-[#C9B59B] text-[#332923]'
            }`}
          >
            <span className="text-xs font-bold uppercase tracking-wider text-[#8E4D36] shrink-0">
              {feedback.title}
            </span>
            <span>{feedback.message}</span>
          </div>
        </main>

        {/* Footer */}
        <footer className="pt-4 border-t border-[#CBB89D] flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-[#665448]">
          <p>
            Two-way International Morse Code Translator · Installable Android PWA &amp; native Kotlin Jetpack Compose project in <span className="font-morse">android/</span>
          </p>
          <button
            type="button"
            onClick={() => setIsReferenceOpen(true)}
            className="text-[#964D34] hover:text-[#332923] underline underline-offset-2 text-left sm:text-right cursor-pointer whitespace-nowrap"
          >
            International Morse Code Reference
          </button>
        </footer>
      </div>

      {/* Mobile Fixed Thumb-Zone Bottom Navigation Bar (56px height, <15% viewport cap) */}
      <nav
        aria-label="Mobile navigation"
        className="lg:hidden fixed bottom-0 left-0 right-0 z-40 h-14 bg-[#D9C8AF]/95 backdrop-blur-md border-t border-[#B8A389] grid grid-cols-3 items-center"
      >
        <button
          type="button"
          onClick={() => setDirection('ENGLISH_TO_MORSE')}
          className={`h-full flex flex-col items-center justify-center gap-0.5 text-[11px] font-semibold transition-colors cursor-pointer ${
            direction === 'ENGLISH_TO_MORSE' && !isReferenceOpen
              ? 'text-[#964D34] bg-[#EFE5D3]/70'
              : 'text-[#4D3F36]'
          }`}
        >
          <span className="text-sm font-bold leading-none">A → ·−</span>
          <span>Encode</span>
        </button>

        <button
          type="button"
          onClick={() => setDirection('MORSE_TO_ENGLISH')}
          className={`h-full flex flex-col items-center justify-center gap-0.5 text-[11px] font-semibold transition-colors cursor-pointer ${
            direction === 'MORSE_TO_ENGLISH' && !isReferenceOpen
              ? 'text-[#964D34] bg-[#EFE5D3]/70'
              : 'text-[#4D3F36]'
          }`}
        >
          <span className="font-morse text-sm font-bold leading-none">·− → A</span>
          <span>Decode</span>
        </button>

        <button
          type="button"
          onClick={() => setIsReferenceOpen(true)}
          className={`h-full flex flex-col items-center justify-center gap-0.5 text-[11px] font-semibold transition-colors cursor-pointer ${
            isReferenceOpen
              ? 'text-[#964D34] bg-[#EFE5D3]/70'
              : 'text-[#4D3F36]'
          }`}
        >
          <BookOpen className="w-4 h-4" />
          <span>Chart</span>
        </button>
      </nav>

      <OfflineIndicator />

      {/* Reference Chart Modal / Bottom Sheet */}
      {isReferenceOpen && (
        <div
          className="fixed inset-0 z-50 bg-[#332923]/45 flex items-end sm:items-center justify-center sm:p-4"
          role="dialog"
          aria-modal="true"
          aria-labelledby="reference-dialog-title"
        >
          <div className="bg-[#F3EBDD] border border-[#B8A389] rounded-t-2xl sm:rounded-xl w-full max-w-3xl max-h-[85vh] flex flex-col shadow-xl">
            <div className="sm:hidden w-10 h-1 bg-[#B8A389] rounded-full mx-auto mt-2.5" />
            <div className="px-5 sm:px-6 py-4 border-b border-[#CBB89D] flex items-start justify-between gap-4">
              <div>
                <h2
                  id="reference-dialog-title"
                  className="font-editorial text-2xl font-bold text-[#332923]"
                >
                  International Morse Code Chart
                </h2>
                <p className="text-xs text-[#665448] mt-1">
                  Standard ITU-R M.1677 mapping · Tap any card to insert into active input
                </p>
              </div>
              <button
                type="button"
                onClick={() => setIsReferenceOpen(false)}
                aria-label="Close reference chart"
                className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-md text-[#665448] hover:text-[#332923] hover:bg-[#D9C8AF] transition-colors cursor-pointer"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="p-5 sm:p-6 overflow-y-auto flex flex-col gap-6">
              <div>
                <h3 className="font-editorial text-lg font-bold text-[#332923] mb-3">
                  Letters (A–Z)
                </h3>
                <div className="grid grid-cols-3 sm:grid-cols-6 gap-2.5">
                  {letters.map((item) => (
                    <button
                      type="button"
                      key={item.character}
                      onClick={() =>
                        handleInsertFromReference(item.character, item.morseCode)
                      }
                      className="min-h-[48px] text-left bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#C9B59B] rounded-lg px-3 py-2 flex flex-col gap-0.5 transition-colors cursor-pointer"
                    >
                      <span className="text-xs font-bold text-[#332923]">
                        {item.label}
                      </span>
                      <span className="font-morse text-sm font-medium text-[#B66B50] tabular-nums">
                        {item.morseCode}
                      </span>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <h3 className="font-editorial text-lg font-bold text-[#332923] mb-3">
                  Numbers (0–9)
                </h3>
                <div className="grid grid-cols-2 sm:grid-cols-5 gap-2.5">
                  {numbers.map((item) => (
                    <button
                      type="button"
                      key={item.character}
                      onClick={() =>
                        handleInsertFromReference(item.character, item.morseCode)
                      }
                      className="min-h-[48px] text-left bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#C9B59B] rounded-lg px-3 py-2 flex flex-col gap-0.5 transition-colors cursor-pointer"
                    >
                      <span className="text-xs font-bold text-[#332923] tabular-nums">
                        {item.label}
                      </span>
                      <span className="font-morse text-sm font-medium text-[#B66B50] tabular-nums">
                        {item.morseCode}
                      </span>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <h3 className="font-editorial text-lg font-bold text-[#332923] mb-3">
                  Punctuation
                </h3>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
                  {punctuation.map((item) => (
                    <button
                      type="button"
                      key={item.character}
                      onClick={() =>
                        handleInsertFromReference(item.character, item.morseCode)
                      }
                      className="min-h-[48px] text-left bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#C9B59B] rounded-lg px-3 py-2 flex flex-col gap-0.5 transition-colors cursor-pointer"
                    >
                      <span className="text-xs font-bold text-[#332923]">
                        {item.label}
                      </span>
                      <span className="font-morse text-sm font-medium text-[#B66B50]">
                        {item.morseCode}
                      </span>
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <div className="px-5 sm:px-6 py-3.5 border-t border-[#CBB89D] flex justify-end">
              <button
                type="button"
                onClick={() => setIsReferenceOpen(false)}
                className="min-h-[44px] px-4 py-2 rounded-lg bg-[#FAF7F0] hover:bg-[#EFE5D3] border border-[#B8A389] text-sm font-semibold text-[#332923] transition-colors cursor-pointer"
              >
                Close Reference
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
