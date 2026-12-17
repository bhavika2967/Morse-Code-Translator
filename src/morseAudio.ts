export class MorseWebAudioEngine {
  private ctx: AudioContext | null = null;
  private activeOsc: OscillatorNode | null = null;
  private activeGain: GainNode | null = null;
  private playbackAborted = false;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    const AudioCtx =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext })
        .webkitAudioContext;
    if (!AudioCtx) return null;
    if (!this.ctx || this.ctx.state === 'closed') {
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === 'suspended') {
      void this.ctx.resume();
    }
    return this.ctx;
  }

  startManualTone(): void {
    const ctx = this.ensureContext();
    if (!ctx) return;
    this.stopManualTone();

    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(650, ctx.currentTime);

    gain.gain.setValueAtTime(0.0001, ctx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.28, ctx.currentTime + 0.01);

    osc.connect(gain);
    gain.connect(ctx.destination);
    osc.start();

    this.activeOsc = osc;
    this.activeGain = gain;
  }

  stopManualTone(): void {
    if (!this.ctx || !this.activeOsc || !this.activeGain) return;
    const now = this.ctx.currentTime;
    try {
      this.activeGain.gain.cancelScheduledValues(now);
      this.activeGain.gain.setValueAtTime(this.activeGain.gain.value, now);
      this.activeGain.gain.exponentialRampToValueAtTime(0.0001, now + 0.015);
      this.activeOsc.stop(now + 0.02);
    } catch {
      // Ignore already-stopped oscillator
    }
    this.activeOsc = null;
    this.activeGain = null;
  }

  triggerHaptic(durationMs: number): void {
    if (typeof navigator !== 'undefined' && 'vibrate' in navigator) {
      try {
        navigator.vibrate(durationMs);
      } catch {
        // Ignore unsupported vibrate
      }
    }
  }

  stopPlayback(): void {
    this.playbackAborted = true;
    this.stopManualTone();
  }

  async playMorseSequence(
    morseCode: string,
    wpm: number,
    onSignalChange: (lit: boolean) => void
  ): Promise<void> {
    this.playbackAborted = false;
    const ctx = this.ensureContext();
    const unitMs = Math.round(1200 / Math.min(30, Math.max(5, wpm)));

    const wait = (ms: number) =>
      new Promise<void>((resolve) => {
        setTimeout(resolve, ms);
      });

    const playTone = async (durationMs: number) => {
      onSignalChange(true);
      this.triggerHaptic(Math.min(durationMs, 180));
      if (ctx) {
        const osc = ctx.createOscillator();
        const gain = ctx.createGain();
        const now = ctx.currentTime;
        const durSec = durationMs / 1000;

        osc.type = 'sine';
        osc.frequency.setValueAtTime(650, now);
        gain.gain.setValueAtTime(0.0001, now);
        gain.gain.exponentialRampToValueAtTime(0.28, now + 0.008);
        gain.gain.setValueAtTime(0.28, Math.max(now + 0.008, now + durSec - 0.008));
        gain.gain.exponentialRampToValueAtTime(0.0001, now + durSec);

        osc.connect(gain);
        gain.connect(ctx.destination);
        osc.start(now);
        osc.stop(now + durSec + 0.005);
      }
      await wait(durationMs);
      onSignalChange(false);
    };

    try {
      for (const ch of morseCode) {
        if (this.playbackAborted) break;
        if (ch === '.') {
          await playTone(unitMs);
          if (this.playbackAborted) break;
          await wait(unitMs);
        } else if (ch === '-') {
          await playTone(unitMs * 3);
          if (this.playbackAborted) break;
          await wait(unitMs);
        } else if (ch === ' ') {
          await wait(unitMs * 2);
        } else if (ch === '/') {
          await wait(unitMs * 4);
        }
      }
    } finally {
      onSignalChange(false);
    }
  }
}
