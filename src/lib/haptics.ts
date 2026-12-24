// Expressive haptic & subtle tactile audio vocabulary inspired by TBDdroid's Haptics.kt

let audioCtx: AudioContext | null = null;
let hapticsEnabled = true;
let soundEnabled = false;

export function configureFeedback(haptics: boolean, sound: boolean) {
  hapticsEnabled = haptics;
  soundEnabled = sound;
}

function playSoftClick(freq: number, durationMs: number, gainPeak = 0.03) {
  if (!soundEnabled || typeof window === 'undefined') return;
  try {
    const AudioContextClass = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
    if (!AudioContextClass) return;
    if (!audioCtx) audioCtx = new AudioContextClass();
    if (audioCtx.state === 'suspended') {
      audioCtx.resume().catch(() => {});
    }
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(freq, audioCtx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(freq * 0.65, audioCtx.currentTime + durationMs / 1000);
    gain.gain.setValueAtTime(gainPeak, audioCtx.currentTime);
    gain.gain.exponentialRampToValueAtTime(0.0001, audioCtx.currentTime + durationMs / 1000);
    osc.connect(gain);
    gain.connect(audioCtx.destination);
    osc.start();
    osc.stop(audioCtx.currentTime + durationMs / 1000);
  } catch {
    // Ignore audio context errors on restricted browsers
  }
}

function vibrate(pattern: number | number[]) {
  if (!hapticsEnabled || typeof navigator === 'undefined') return;
  try {
    if (typeof navigator.vibrate === 'function') {
      navigator.vibrate(pattern);
    }
  } catch {
    // Ignore unsupported vibration APIs
  }
}

export const haptics = {
  tick: () => {
    vibrate(8);
    playSoftClick(520, 18, 0.02);
  },
  detent: () => {
    vibrate(14);
    playSoftClick(380, 24, 0.025);
  },
  toggle: () => {
    vibrate([10, 18, 8]);
    playSoftClick(640, 22, 0.022);
  },
  threshold: () => {
    vibrate(24);
    playSoftClick(300, 34, 0.032);
  },
  confirm: () => {
    vibrate([12, 24, 18]);
    playSoftClick(580, 26, 0.028);
    setTimeout(() => playSoftClick(780, 32, 0.024), 48);
  },
  reject: () => {
    vibrate([26, 30, 26]);
    playSoftClick(210, 48, 0.035);
  },
  longPress: () => {
    vibrate(32);
    playSoftClick(260, 40, 0.03);
  },
};
