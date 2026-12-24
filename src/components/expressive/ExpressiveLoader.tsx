import React from 'react';

// Signature Material 3 Expressive Contained Loading Indicator:
// A soft rounded/pill tonal container housing a continuously rotating & breathing
// multi-lobe organic bloom shape. Respects prefers-reduced-motion.

const MORPH_FRAMES = [
  // 7-lobe cookie bloom
  'M50 8 C59 8 63 17 72 20 C81 23 90 21 93 30 C96 39 87 46 87 55 C87 64 93 72 87 80 C81 88 72 85 63 89 C54 93 48 96 39 92 C30 88 22 90 15 82 C8 74 13 64 10 55 C7 46 4 38 9 29 C14 20 24 22 33 17 C42 12 41 8 50 8 Z',
  // 4-lobe soft clover
  'M30 14 C44 14 48 24 50 28 C52 24 56 14 70 14 C82 14 88 22 88 33 C88 44 79 48 73 50 C79 52 88 56 88 67 C88 78 82 86 70 86 C56 86 52 76 50 72 C48 76 44 86 30 86 C18 86 12 78 12 67 C12 56 21 52 27 50 C21 48 12 44 12 33 C12 22 18 14 30 14 Z',
  // 9-lobe soft burst
  'M50 5 C57 5 59 13 66 15 C73 17 80 12 85 18 C90 24 85 31 87 38 C89 45 96 48 96 55 C96 62 88 65 86 72 C84 79 88 86 82 91 C76 96 69 90 62 92 C55 94 52 97 45 97 C38 97 35 90 28 88 C21 86 14 91 9 85 C4 79 10 72 8 65 C6 58 4 55 4 48 C4 41 11 38 13 31 C15 24 11 17 17 12 C23 7 30 13 37 11 C44 9 43 5 50 5 Z',
];

export function ExpressiveLoader({
  size = 'md',
  contained = true,
  label,
  className = '',
}: {
  size?: 'xs' | 'sm' | 'md' | 'lg';
  contained?: boolean;
  label?: string;
  className?: string;
}) {
  const [frame, setFrame] = React.useState(0);

  React.useEffect(() => {
    const mq = typeof window !== 'undefined' ? window.matchMedia('(prefers-reduced-motion: reduce)') : null;
    if (mq?.matches) return;
    const id = window.setInterval(() => {
      setFrame((f) => (f + 1) % MORPH_FRAMES.length);
    }, 680);
    return () => window.clearInterval(id);
  }, []);

  const dim = {
    xs: 'w-5 h-5',
    sm: 'w-9 h-9',
    md: 'w-14 h-14',
    lg: 'w-20 h-20',
  }[size];

  const innerDim = contained ? 'w-[58%] h-[58%]' : 'w-full h-full';

  return (
    <div
      className={`inline-flex flex-col items-center justify-center gap-2.5 ${className}`}
      role="status"
      aria-live="polite"
      aria-label={label || 'Loading'}
    >
      <div
        className={`relative flex items-center justify-center shrink-0 ${dim} ${
          contained
            ? 'rounded-[38%] bg-md-primary-container text-md-primary shadow-sm'
            : 'text-md-primary'
        }`}
      >
        <svg
          viewBox="0 0 100 100"
          className={`${innerDim} fill-current m3-loader-breathe`}
          aria-hidden="true"
        >
          <path
            d={MORPH_FRAMES[frame]}
            className="transition-all duration-500 ease-[cubic-bezier(0.34,1.56,0.64,1)]"
          />
        </svg>
      </div>
      {label && (
        <span className="text-xs font-medium text-md-on-surface-variant tracking-tight">
          {label}
        </span>
      )}
    </div>
  );
}
