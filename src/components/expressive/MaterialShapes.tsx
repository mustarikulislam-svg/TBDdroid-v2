import React from 'react';
import {
  BookOpen,
  Clover,
  Film,
  Gamepad2,
  GraduationCap,
  Music,
  Tv,
} from 'lucide-react';
import type { MorphShapeKind, TorrentCategory } from '../../types/tbd';

// Authentic Material 3 Expressive geometric/organic SVG paths (viewBox 0 0 100 100)
const SHAPE_PATHS: Record<MorphShapeKind, string> = {
  softBurst:
    'M50 3 C57 3 60 12 67 14 C74 16 82 11 87 17 C92 23 87 31 89 38 C91 45 98 48 98 55 C98 62 90 65 88 72 C86 79 90 87 84 92 C78 97 70 91 63 93 C56 95 53 98 46 98 C39 98 36 91 29 89 C22 87 14 92 9 86 C4 80 10 72 8 65 C6 58 2 55 2 48 C2 41 9 38 11 31 C13 24 9 16 15 11 C21 6 29 12 36 10 C43 8 43 3 50 3 Z',
  cookie7:
    'M50 4 C60 4 65 13 74 16 C83 19 92 17 95 27 C98 37 90 45 90 54 C90 63 96 72 90 81 C84 90 74 87 65 91 C56 95 49 98 40 94 C31 90 22 92 15 84 C8 76 13 66 10 56 C7 46 3 38 8 28 C13 18 23 20 32 15 C41 10 40 4 50 4 Z',
  scallop:
    'M50 2 C56 2 59 8 65 9 C71 10 76 6 81 10 C86 14 85 20 89 25 C93 30 98 33 98 39 C98 45 94 49 94 55 C94 61 98 66 95 72 C92 78 86 78 82 83 C78 88 76 94 70 96 C64 98 59 94 53 94 C47 94 42 98 36 96 C30 94 28 88 23 84 C18 80 12 79 9 73 C6 67 10 62 9 56 C8 50 2 46 3 40 C4 34 9 31 12 25 C15 19 14 13 20 9 C26 5 31 9 37 8 C43 7 44 2 50 2 Z',
  clover:
    'M28 8 C41 8 47 18 50 23 C53 18 59 8 72 8 C85 8 92 17 92 29 C92 41 82 47 77 50 C82 53 92 59 92 71 C92 83 85 92 72 92 C59 92 53 82 50 77 C47 82 41 92 28 92 C15 92 8 83 8 71 C8 59 18 53 23 50 C18 47 8 41 8 29 C8 17 15 8 28 8 Z',
  arch: 'M12 52 C12 22 29 6 50 6 C71 6 88 22 88 52 L88 78 C88 89 79 94 68 94 L32 94 C21 94 12 89 12 78 Z',
  squircle:
    'M50 5 C78 5 95 17 95 50 C95 83 78 95 50 95 C22 95 5 83 5 50 C5 17 22 5 50 5 Z',
  diamond:
    'M43 10 Q50 2 57 10 L90 43 Q98 50 90 57 L57 90 Q50 98 43 90 L10 57 Q2 50 10 43 Z',
  slanted:
    'M24 10 L82 14 Q94 15 91 27 L80 82 Q78 92 66 91 L16 86 Q6 85 9 73 L19 19 Q21 10 24 10 Z',
  pill: 'M50 16 C75 16 94 31 94 50 C94 69 75 84 50 84 C25 84 6 69 6 50 C6 31 25 16 50 16 Z',
};

export function MaterialShape({
  shape = 'cookie7',
  className = '',
  style,
  children,
}: {
  shape?: MorphShapeKind;
  className?: string;
  style?: React.CSSProperties;
  children?: React.ReactNode;
}) {
  return (
    <div className={`relative flex items-center justify-center ${className}`} style={style}>
      <svg
        viewBox="0 0 100 100"
        className="absolute inset-0 w-full h-full fill-current transition-all duration-500 ease-[cubic-bezier(0.34,1.56,0.64,1)]"
        aria-hidden="true"
      >
        <path d={SHAPE_PATHS[shape]} />
      </svg>
      <div className="relative z-10 flex items-center justify-center">{children}</div>
    </div>
  );
}

export function getCategoryIcon(category: Exclude<TorrentCategory, 'All'>, className = 'w-6 h-6') {
  switch (category) {
    case 'Movies':
      return <Film className={className} />;
    case 'TV':
      return <Tv className={className} />;
    case 'Games':
      return <Gamepad2 className={className} />;
    case 'Music':
      return <Music className={className} />;
    case 'Anime':
      return <Clover className={className} />;
    case 'E-books':
      return <BookOpen className={className} />;
    case 'Tutorials':
      return <GraduationCap className={className} />;
  }
}

export function ExpressiveAvatar({
  src,
  alt,
  size = 'md',
  shape = 'scallop',
  className = '',
}: {
  src?: string;
  alt: string;
  size?: 'sm' | 'md' | 'lg' | 'xl';
  shape?: MorphShapeKind;
  className?: string;
}) {
  const sizeClass = {
    sm: 'w-9 h-9',
    md: 'w-12 h-12',
    lg: 'w-16 h-16',
    xl: 'w-24 h-24',
  }[size];
  const clipId = React.useId().replace(/:/g, '');
  const [imgError, setImgError] = React.useState(false);

  return (
    <div className={`relative shrink-0 ${sizeClass} ${className}`}>
      <svg viewBox="0 0 100 100" className="w-full h-full block">
        <defs>
          <clipPath id={clipId}>
            <path d={SHAPE_PATHS[shape]} />
          </clipPath>
        </defs>
        <path d={SHAPE_PATHS[shape]} fill="var(--md-primary-container)" />
        {src && !imgError ? (
          <image
            href={src}
            width="100"
            height="100"
            preserveAspectRatio="xMidYMid slice"
            clipPath={`url(#${clipId})`}
            onError={() => setImgError(true)}
          />
        ) : (
          <text
            x="50"
            y="58"
            textAnchor="middle"
            fontSize="36"
            fontWeight="700"
            fill="var(--md-on-primary-container)"
            fontFamily="var(--font-display)"
          >
            {alt.slice(0, 1).toUpperCase()}
          </text>
        )}
      </svg>
    </div>
  );
}

export function ExpressivePoster({
  image,
  title,
  category,
  shape = 'cookie7',
  accentHue = 'primary',
  dataSaver = false,
  className = '',
  aspectClass = 'aspect-[16/10]',
  imageFocus = 'object-center',
}: {
  image?: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  shape?: MorphShapeKind;
  accentHue?: 'primary' | 'secondary' | 'tertiary';
  dataSaver?: boolean;
  className?: string;
  aspectClass?: string;
  imageFocus?: string;
}) {
  const [failed, setFailed] = React.useState(false);
  const showPhoto = Boolean(image) && !dataSaver && !failed;

  const toneBg =
    accentHue === 'tertiary'
      ? 'bg-md-tertiary-container text-md-on-tertiary-container'
      : accentHue === 'secondary'
        ? 'bg-md-secondary-container text-md-on-secondary-container'
        : 'bg-md-primary-container text-md-on-primary-container';

  const shapeTone =
    accentHue === 'tertiary'
      ? 'text-md-tertiary/20'
      : accentHue === 'secondary'
        ? 'text-md-secondary/20'
        : 'text-md-primary/20';

  const isAnimeFramed = image?.includes('botanical_anime');
  const isRiverBar = image?.includes('river_echoes');

  return (
    <div
      className={`relative overflow-hidden ${aspectClass} ${toneBg} ${className}`}
    >
      {showPhoto ? (
        <img
          src={image}
          alt={title}
          referrerPolicy="no-referrer"
          onError={() => setFailed(true)}
          className={`w-full h-full object-cover transition-transform duration-500 ease-[cubic-bezier(0.22,1.35,0.36,1)] group-hover:scale-105 ${
            isAnimeFramed ? 'scale-[1.12] group-hover:scale-[1.17]' : isRiverBar ? 'object-top scale-[1.08]' : imageFocus
          }`}
        />
      ) : (
        <div className="w-full h-full flex items-center justify-center relative p-4 overflow-hidden">
          <MaterialShape
            shape={shape}
            className={`w-36 h-36 -rotate-6 group-hover:rotate-12 group-hover:scale-110 transition-transform duration-700 ease-[cubic-bezier(0.34,1.56,0.64,1)] ${shapeTone}`}
          />
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 p-3 text-center">
            <div className="w-11 h-11 rounded-2xl bg-md-surface-lowest/60 dark:bg-md-surface-lowest/30 flex items-center justify-center shadow-sm">
              {getCategoryIcon(category, 'w-5 h-5')}
            </div>
            <span className="text-[11px] font-semibold opacity-80 truncate max-w-[90%]">
              {category}
            </span>
          </div>
        </div>
      )}
    </div>
  );
}
