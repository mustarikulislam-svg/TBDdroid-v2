import React from 'react';
import {
  ArrowDownToLine,
  ArrowUpRight,
  Bookmark,
  BookmarkCheck,
  ChevronLeft,
  ChevronRight,
  History,
  LayoutGrid,
  List,
  RefreshCw,
  ShieldCheck,
  Sparkles,
  TrendingUp,
} from 'lucide-react';
import { EXCLUSIVES, FEATURED_ARCHIVE } from '../data/seedData';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import type {
  AppSettings,
  HomeFilter,
  TorrentCategory,
  TorrentItem,
  UserProfile,
} from '../types/tbd';
import {
  ConnectedButtonGroup,
  ExpressiveModal,
  SpringButton,
} from './expressive/ExpressiveControls';
import { ExpressiveLoader } from './expressive/ExpressiveLoader';
import { ExpressivePoster, MaterialShape } from './expressive/MaterialShapes';

const CATEGORIES: TorrentCategory[] = [
  'All',
  'Movies',
  'TV',
  'Games',
  'Music',
  'Anime',
  'E-books',
  'Tutorials',
];

const SORT_OPTIONS: { value: HomeFilter; label: string }[] = [
  { value: 'All', label: 'All' },
  { value: 'Staff Picks', label: 'Staff Picks' },
  { value: 'Top-rated', label: 'Top-rated' },
  { value: 'Trending Weekly', label: 'Weekly' },
  { value: 'Trending Monthly', label: 'Monthly' },
];

export function DiscoverView({
  torrents,
  profile,
  hnrCount,
  seedingCount,
  leechingCount,
  bookmarks,
  settings,
  onSelectTorrent,
  onToggleBookmark,
  onDownload,
  onJumpToVault,
}: {
  torrents: TorrentItem[];
  profile: UserProfile;
  hnrCount: number;
  seedingCount: number;
  leechingCount: number;
  bookmarks: string[];
  settings: AppSettings;
  onSelectTorrent: (id: string) => void;
  onToggleBookmark: (id: string) => void;
  onDownload: (t: TorrentItem) => void;
  onJumpToVault: (section?: 'overview' | 'swarm' | 'hnr' | 'seedbonus') => void;
}) {
  const copy = useCopy(settings.language);
  const [heroIndex, setHeroIndex] = React.useState(0);
  const [category, setCategory] = React.useState<TorrentCategory>('All');
  const [sort, setSort] = React.useState<HomeFilter>('All');
  const [freeleechOnly, setFreeleechOnly] = React.useState(false);
  const [internalOnly, setInternalOnly] = React.useState(false);
  const [activeOnly, setActiveOnly] = React.useState(false);
  const [viewMode, setViewMode] = React.useState<'grid' | 'list'>('grid');
  const [archiveOpen, setArchiveOpen] = React.useState(false);
  const [refreshing, setRefreshing] = React.useState(false);
  const [archiveTab, setArchiveTab] = React.useState<'current' | 'previous'>('current');

  // Auto-advance hero gently unless hovered or reduced-motion
  const [paused, setPaused] = React.useState(false);
  React.useEffect(() => {
    const mq = typeof window !== 'undefined' ? window.matchMedia('(prefers-reduced-motion: reduce)') : null;
    if (paused || mq?.matches) return;
    const t = window.setInterval(() => {
      setHeroIndex((i) => (i + 1) % EXCLUSIVES.length);
    }, 6500);
    return () => window.clearInterval(t);
  }, [paused]);

  const handleRefresh = () => {
    haptics.threshold();
    setRefreshing(true);
    setTimeout(() => {
      setRefreshing(false);
      haptics.confirm();
    }, 780);
  };

  const filtered = React.useMemo(() => {
    return torrents
      .filter((t) => (category === 'All' ? true : t.category === category))
      .filter((t) => (freeleechOnly ? t.freeleech : true))
      .filter((t) => (internalOnly ? t.internal : true))
      .filter((t) => (activeOnly ? t.seeders > 0 : true))
      .filter((t) => {
        if (sort === 'Staff Picks') return Boolean(t.staffPick);
        if (sort === 'Top-rated') return t.rating >= 8.6;
        return true;
      })
      .sort((a, b) => {
        if (sort === 'Top-rated') return b.rating - a.rating;
        if (sort === 'Trending Weekly' || sort === 'Trending Monthly')
          return b.trendingScore - a.trendingScore;
        return 0;
      });
  }, [torrents, category, sort, freeleechOnly, internalOnly, activeOnly]);

  const activeExclusive = EXCLUSIVES[heroIndex];
  const nextExclusive = EXCLUSIVES[(heroIndex + 1) % EXCLUSIVES.length];
  const thirdExclusive = EXCLUSIVES[(heroIndex + 2) % EXCLUSIVES.length];

  const stepHero = (delta: number) => {
    haptics.detent();
    setHeroIndex((i) => (i + delta + EXCLUSIVES.length) % EXCLUSIVES.length);
  };

  return (
    <div className="space-y-8 pb-8 m3-screen-enter">
      {/* Header Row */}
      <div className="flex items-end justify-between gap-4 flex-wrap">
        <div>
          <h1 className="font-display-expressive text-3xl sm:text-4xl font-bold tracking-tight text-md-on-surface">
            {copy.exclusivesTitle}
          </h1>
          <p className="text-sm text-md-on-surface-variant mt-1">
            {copy.exclusivesSub}
          </p>
        </div>
        <div className="flex items-center gap-2 shrink-0">
          <SpringButton
            variant="tonal"
            size="sm"
            onClick={() => setArchiveOpen(true)}
          >
            <History className="w-4 h-4" />
            <span>{copy.featuredArchive}</span>
          </SpringButton>
          <button
            type="button"
            onClick={handleRefresh}
            aria-label="Refresh feed"
            className="m3-spring h-9 w-9 rounded-full bg-md-surface-container hover:bg-md-surface-high text-md-on-surface flex items-center justify-center cursor-pointer"
          >
            <RefreshCw className={`w-4 h-4 ${refreshing ? 'animate-spin' : ''}`} />
          </button>
        </div>
      </div>

      {/* Expressive Contained Pull-Refresh Banner */}
      {refreshing && (
        <div className="flex items-center justify-center py-4 m3-screen-enter">
          <ExpressiveLoader size="md" label="Refreshing TorrentBD feed..." />
        </div>
      )}

      {/* M3 Expressive Multi-Browse Hero Carousel */}
      <section
        aria-label="Exclusives carousel"
        onMouseEnter={() => setPaused(true)}
        onMouseLeave={() => setPaused(false)}
        className="space-y-3"
      >
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-3 lg:gap-4 items-stretch min-h-[290px] sm:min-h-[360px]">
          {/* Active Focal Hero Card (8 cols on desktop) */}
          <div
            onClick={() => {
              haptics.detent();
              onSelectTorrent(activeExclusive.torrentId);
            }}
            className="lg:col-span-8 relative rounded-[32px] overflow-hidden cursor-pointer group min-h-[290px] sm:min-h-[360px] m3-card-press bg-md-surface-container"
          >
            <img
              src={activeExclusive.image}
              alt={activeExclusive.title}
              referrerPolicy="no-referrer"
              className={`absolute inset-0 w-full h-full object-cover transition-transform duration-700 ease-[cubic-bezier(0.22,1.35,0.36,1)] group-hover:scale-105 ${
                activeExclusive.image.includes('botanical_anime')
                  ? 'scale-[1.1]'
                  : activeExclusive.image.includes('river_echoes')
                    ? 'object-top scale-[1.08]'
                    : 'object-center'
              }`}
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/35 to-black/10" />

            {/* Top subtle navigation arrows */}
            <div className="absolute top-4 right-4 flex items-center gap-1.5 z-10">
              <button
                type="button"
                aria-label="Previous release"
                onClick={(e) => {
                  e.stopPropagation();
                  stepHero(-1);
                }}
                className="m3-spring w-10 h-10 rounded-full bg-black/40 backdrop-blur-md text-white hover:bg-black/65 flex items-center justify-center cursor-pointer"
              >
                <ChevronLeft className="w-5 h-5" />
              </button>
              <button
                type="button"
                aria-label="Next release"
                onClick={(e) => {
                  e.stopPropagation();
                  stepHero(1);
                }}
                className="m3-spring w-10 h-10 rounded-full bg-black/40 backdrop-blur-md text-white hover:bg-black/65 flex items-center justify-center cursor-pointer"
              >
                <ChevronRight className="w-5 h-5" />
              </button>
            </div>

            {/* Bottom Content Overlay */}
            <div className="absolute inset-x-0 bottom-0 p-6 sm:p-8 flex flex-col gap-2 text-white">
              <div className="flex items-center gap-2 text-xs text-white/85 font-medium">
                <span>{activeExclusive.badgeText}</span>
                <span aria-hidden="true">·</span>
                <span>{activeExclusive.category}</span>
                {activeExclusive.freeleech && (
                  <>
                    <span aria-hidden="true">·</span>
                    <span className="text-[#ffd49e]">Freeleech</span>
                  </>
                )}
              </div>
              <h2 className="font-display-expressive text-2xl sm:text-4xl font-bold leading-tight max-w-2xl">
                {activeExclusive.title}
              </h2>
              <p className="text-sm text-white/80 max-w-xl truncate">
                {activeExclusive.subtitle}
              </p>
              <div className="flex items-center justify-between gap-4 pt-2 flex-wrap">
                <div className="flex items-center gap-3 text-xs sm:text-sm font-mono tabular text-white/90">
                  <span>{activeExclusive.size}</span>
                  <span aria-hidden="true" className="opacity-50">·</span>
                  <span>{activeExclusive.seeders} seeders</span>
                  <span aria-hidden="true" className="opacity-50">·</span>
                  <span>IMDb {activeExclusive.rating}</span>
                </div>
                <span className="inline-flex items-center gap-1.5 text-sm font-semibold text-white group-hover:translate-x-0.5 transition-transform">
                  <span>Open release</span>
                  <ArrowUpRight className="w-4 h-4" />
                </span>
              </div>
            </div>
          </div>

          {/* Multi-Browse Peek Cards (4 cols on desktop) */}
          <div className="hidden lg:grid lg:col-span-4 grid-rows-2 gap-4">
            {[
              { item: nextExclusive, offset: 1 },
              { item: thirdExclusive, offset: 2 },
            ].map(({ item, offset }) => (
              <button
                key={item.id}
                type="button"
                onClick={() => stepHero(offset)}
                className="relative rounded-[28px] overflow-hidden text-left group cursor-pointer m3-card-press bg-md-surface-container"
              >
                <img
                  src={item.image}
                  alt={item.title}
                  referrerPolicy="no-referrer"
                  className={`absolute inset-0 w-full h-full object-cover transition-transform duration-500 ease-[cubic-bezier(0.22,1.35,0.36,1)] group-hover:scale-105 ${
                    item.image.includes('botanical_anime')
                      ? 'scale-[1.12]'
                      : item.image.includes('river_echoes')
                        ? 'object-top scale-[1.08]'
                        : ''
                  }`}
                />
                <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/30 to-transparent" />
                <div className="absolute inset-x-0 bottom-0 p-4 text-white">
                  <div className="text-[11px] text-white/80 font-medium">
                    {item.category} · {item.size}
                  </div>
                  <div className="font-display-expressive font-semibold text-lg leading-snug line-clamp-1">
                    {item.title}
                  </div>
                </div>
              </button>
            ))}
          </div>
        </div>

        {/* Expressive Morphing Dot / Pill Carousel Indicator */}
        <div className="flex items-center justify-center gap-1.5 pt-1">
          {EXCLUSIVES.map((ex, idx) => {
            const active = idx === heroIndex;
            return (
              <button
                key={ex.id}
                type="button"
                aria-label={`Show ${ex.title}`}
                onClick={() => {
                  haptics.tick();
                  setHeroIndex(idx);
                }}
                className={`m3-spring h-2 rounded-full cursor-pointer ${
                  active
                    ? 'w-7 bg-md-primary'
                    : 'w-2 bg-md-outline-variant hover:bg-md-outline'
                }`}
              />
            );
          })}
        </div>
      </section>

      {/* Account Pulse Strip (replaces buried profile maze!) */}
      <section aria-label={copy.quickPulse} className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        {[
          {
            label: copy.ratio,
            value: profile.ratio.toFixed(2),
            meta: `${profile.uploaded} up`,
            shape: 'softBurst' as const,
            tone: 'bg-md-primary-container text-md-on-primary-container',
            iconColor: 'text-md-primary/25',
            target: 'overview' as const,
          },
          {
            label: copy.seedbonus,
            value: profile.seedbonus.toLocaleString(),
            meta: `+${profile.hourlyRate}/hr`,
            shape: 'cookie7' as const,
            tone: 'bg-md-tertiary-container text-md-on-tertiary-container',
            iconColor: 'text-md-tertiary/25',
            target: 'seedbonus' as const,
          },
          {
            label: copy.swarm,
            value: `${seedingCount} / ${leechingCount}`,
            meta: 'Seeding / Leeching',
            shape: 'clover' as const,
            tone: 'bg-md-secondary-container text-md-on-secondary-container',
            iconColor: 'text-md-secondary/25',
            target: 'swarm' as const,
          },
          {
            label: copy.hnrShield,
            value: hnrCount === 0 ? 'Clear' : `${hnrCount}`,
            meta: hnrCount === 0 ? copy.allCleared : 'Active warning',
            shape: 'scallop' as const,
            tone:
              hnrCount > 0
                ? 'bg-md-warning-container text-md-on-warning-container'
                : 'bg-md-success-container text-md-on-success-container',
            iconColor: hnrCount > 0 ? 'text-md-warning/25' : 'text-md-success/25',
            target: 'hnr' as const,
          },
        ].map((stat) => (
          <button
            key={stat.label}
            type="button"
            onClick={() => {
              haptics.tick();
              onJumpToVault(stat.target);
            }}
            className={`m3-card-press relative overflow-hidden rounded-[26px] p-4 sm:p-5 text-left cursor-pointer ${stat.tone}`}
          >
            <MaterialShape
              shape={stat.shape}
              className={`absolute -right-5 -bottom-5 w-24 h-24 ${stat.iconColor}`}
            />
            <div className="relative z-10">
              <div className="text-xs font-medium opacity-80">{stat.label}</div>
              <div className="font-display-expressive text-2xl sm:text-3xl font-bold mt-1 tabular leading-none">
                {stat.value}
              </div>
              <div className="text-xs opacity-75 mt-2 truncate">{stat.meta}</div>
            </div>
          </button>
        ))}
      </section>

      {/* Torrents Feed Section */}
      <section className="space-y-4">
        <div className="flex items-center justify-between gap-4 flex-wrap">
          <h2 className="font-display-expressive text-2xl font-bold tracking-tight">
            {copy.browseTorrents}
          </h2>
          <div className="flex items-center gap-2">
            <div className="inline-flex items-center p-1 rounded-full bg-md-surface-container">
              <button
                type="button"
                aria-label="Grid view"
                onClick={() => {
                  haptics.toggle();
                  setViewMode('grid');
                }}
                className={`m3-spring w-8 h-8 rounded-full flex items-center justify-center cursor-pointer ${
                  viewMode === 'grid'
                    ? 'bg-md-surface-lowest text-md-primary shadow-sm'
                    : 'text-md-on-surface-variant'
                }`}
              >
                <LayoutGrid className="w-4 h-4" />
              </button>
              <button
                type="button"
                aria-label="List view"
                onClick={() => {
                  haptics.toggle();
                  setViewMode('list');
                }}
                className={`m3-spring w-8 h-8 rounded-full flex items-center justify-center cursor-pointer ${
                  viewMode === 'list'
                    ? 'bg-md-surface-lowest text-md-primary shadow-sm'
                    : 'text-md-on-surface-variant'
                }`}
              >
                <List className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>

        {/* Category Connected Button Group */}
        <div className="flex flex-col gap-3">
          <div className="overflow-x-auto no-scrollbar -mx-1 px-1">
            <ConnectedButtonGroup
              value={category}
              onChange={(c) => setCategory(c)}
              options={CATEGORIES.map((c) => ({ value: c, label: c }))}
            />
          </div>

          {/* Sort + Toggle Filters */}
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <div className="flex items-center gap-1.5 flex-wrap">
              {SORT_OPTIONS.map((opt) => {
                const active = sort === opt.value;
                return (
                  <button
                    key={opt.value}
                    type="button"
                    onClick={() => {
                      haptics.tick();
                      setSort(opt.value);
                    }}
                    className={`m3-spring h-8 px-3 rounded-full text-xs font-semibold cursor-pointer ${
                      active
                        ? 'bg-md-on-surface text-md-surface'
                        : 'bg-md-surface-container text-md-on-surface-variant hover:bg-md-surface-high'
                    }`}
                  >
                    {opt.label}
                  </button>
                );
              })}
            </div>

            <div className="flex items-center gap-1.5 flex-wrap">
              {[
                {
                  active: freeleechOnly,
                  label: copy.freeleech,
                  icon: <Sparkles className="w-3.5 h-3.5" />,
                  toggle: () => setFreeleechOnly((v) => !v),
                },
                {
                  active: internalOnly,
                  label: copy.internal,
                  icon: <ShieldCheck className="w-3.5 h-3.5" />,
                  toggle: () => setInternalOnly((v) => !v),
                },
                {
                  active: activeOnly,
                  label: copy.activeOnly,
                  icon: <TrendingUp className="w-3.5 h-3.5" />,
                  toggle: () => setActiveOnly((v) => !v),
                },
              ].map((f) => (
                <button
                  key={f.label}
                  type="button"
                  onClick={() => {
                    haptics.toggle();
                    f.toggle();
                  }}
                  className={`m3-spring h-8 px-3 rounded-xl active:rounded-full text-xs font-semibold inline-flex items-center gap-1.5 cursor-pointer ${
                    f.active
                      ? 'bg-md-tertiary text-md-on-tertiary'
                      : 'border border-md-outline-variant/70 text-md-on-surface-variant hover:bg-md-surface-container'
                  }`}
                >
                  {f.icon}
                  <span>{f.label}</span>
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Feed Content */}
        {filtered.length === 0 ? (
          <div className="rounded-[28px] bg-md-surface-container py-14 px-6 text-center space-y-3">
            <MaterialShape
              shape="cookie7"
              className="w-16 h-16 mx-auto text-md-primary-container"
            >
              <Sparkles className="w-6 h-6 text-md-primary" />
            </MaterialShape>
            <h3 className="font-display-expressive text-xl font-bold">
              No releases match these filters
            </h3>
            <p className="text-sm text-md-on-surface-variant max-w-sm mx-auto">
              Try switching category or loosening the Freeleech and Internal toggles.
            </p>
            <SpringButton
              variant="tonal"
              size="sm"
              onClick={() => {
                setCategory('All');
                setSort('All');
                setFreeleechOnly(false);
                setInternalOnly(false);
                setActiveOnly(false);
              }}
            >
              Reset filters
            </SpringButton>
          </div>
        ) : viewMode === 'grid' ? (
          <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-4 sm:gap-5">
            {filtered.map((item) => {
              const saved = bookmarks.includes(item.id);
              return (
                <article
                  key={item.id}
                  className="group m3-card-press rounded-[28px] bg-md-surface-lowest overflow-hidden flex flex-col cursor-pointer shadow-[0_1px_2px_rgba(0,0,0,0.04)] hover:shadow-[0_10px_28px_rgba(0,0,0,0.07)] dark:hover:shadow-none"
                  onClick={() => {
                    haptics.tick();
                    onSelectTorrent(item.id);
                  }}
                >
                  <ExpressivePoster
                    image={item.image}
                    title={item.title}
                    category={item.category}
                    shape={item.shape}
                    accentHue={item.accentHue}
                    dataSaver={settings.dataSaver}
                    aspectClass="aspect-[16/9]"
                    className="rounded-b-[20px]"
                  />
                  <div className="p-4 sm:p-5 flex-1 flex flex-col gap-2.5">
                    <div className="text-xs text-md-on-surface-variant flex items-center gap-1.5 flex-wrap">
                      <span className="font-medium text-md-primary">{item.category}</span>
                      <span aria-hidden="true">·</span>
                      <span>{item.subCategory}</span>
                      {item.freeleech && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span className="text-md-tertiary font-semibold">Freeleech</span>
                        </>
                      )}
                      {item.internal && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span>Internal</span>
                        </>
                      )}
                    </div>
                    <h3 className="font-display-expressive text-base sm:text-lg font-bold leading-snug line-clamp-2 text-md-on-surface group-hover:text-md-primary transition-colors">
                      {item.title}
                    </h3>
                    <div className="mt-auto pt-3 border-t border-md-outline-variant/30 flex items-center justify-between gap-2">
                      <div className="text-xs font-mono tabular text-md-on-surface-variant flex items-center gap-2">
                        <span>{item.size}</span>
                        <span aria-hidden="true">·</span>
                        <span className="text-md-success font-medium">{item.seeders} S</span>
                        <span>/</span>
                        <span>{item.leechers} L</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          aria-label={saved ? 'Remove bookmark' : 'Bookmark'}
                          onClick={(e) => {
                            e.stopPropagation();
                            haptics.toggle();
                            onToggleBookmark(item.id);
                          }}
                          className={`m3-spring w-9 h-9 rounded-full flex items-center justify-center cursor-pointer ${
                            saved
                              ? 'bg-md-primary-container text-md-primary'
                              : 'hover:bg-md-surface-container text-md-on-surface-variant'
                          }`}
                        >
                          {saved ? (
                            <BookmarkCheck className="w-4 h-4" />
                          ) : (
                            <Bookmark className="w-4 h-4" />
                          )}
                        </button>
                        <button
                          type="button"
                          aria-label={`Download ${item.title}`}
                          onClick={(e) => {
                            e.stopPropagation();
                            haptics.confirm();
                            onDownload(item);
                          }}
                          className="m3-spring w-9 h-9 rounded-xl active:rounded-full bg-md-primary text-md-on-primary flex items-center justify-center cursor-pointer hover:brightness-105"
                        >
                          <ArrowDownToLine className="w-4 h-4" />
                        </button>
                      </div>
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        ) : (
          <div className="rounded-[28px] bg-md-surface-lowest overflow-hidden divide-y divide-md-outline-variant/30">
            {filtered.map((item) => {
              const saved = bookmarks.includes(item.id);
              return (
                <div
                  key={item.id}
                  onClick={() => {
                    haptics.tick();
                    onSelectTorrent(item.id);
                  }}
                  className="p-4 flex items-center gap-4 hover:bg-md-surface-low/80 transition-colors cursor-pointer"
                >
                  <ExpressivePoster
                    image={item.image}
                    title={item.title}
                    category={item.category}
                    shape={item.shape}
                    accentHue={item.accentHue}
                    dataSaver={settings.dataSaver}
                    aspectClass="w-16 h-16 sm:w-20 sm:h-14 shrink-0"
                    className="rounded-2xl"
                  />
                  <div className="min-w-0 flex-1">
                    <div className="text-xs text-md-on-surface-variant flex items-center gap-1.5 flex-wrap">
                      <span className="font-medium text-md-primary">{item.category}</span>
                      <span aria-hidden="true">·</span>
                      <span>{item.uploadedAt}</span>
                      {item.freeleech && (
                        <>
                          <span aria-hidden="true">·</span>
                          <span className="text-md-tertiary font-semibold">Freeleech</span>
                        </>
                      )}
                    </div>
                    <h3 className="font-display-expressive text-sm sm:text-base font-bold truncate mt-0.5">
                      {item.title}
                    </h3>
                    <div className="text-xs font-mono tabular text-md-on-surface-variant mt-1">
                      {item.size} · {item.seeders} seeders · {item.completed} done
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      aria-label={saved ? 'Remove bookmark' : 'Bookmark'}
                      onClick={(e) => {
                        e.stopPropagation();
                        haptics.toggle();
                        onToggleBookmark(item.id);
                      }}
                      className={`m3-spring w-9 h-9 rounded-full flex items-center justify-center cursor-pointer ${
                        saved
                          ? 'bg-md-primary-container text-md-primary'
                          : 'hover:bg-md-surface-container text-md-on-surface-variant'
                      }`}
                    >
                      {saved ? (
                        <BookmarkCheck className="w-4 h-4" />
                      ) : (
                        <Bookmark className="w-4 h-4" />
                      )}
                    </button>
                    <SpringButton
                      size="sm"
                      onClick={(e) => {
                        e.stopPropagation();
                        onDownload(item);
                      }}
                    >
                      <ArrowDownToLine className="w-4 h-4" />
                      <span className="hidden sm:inline">Get</span>
                    </SpringButton>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* Featured Torrents Archive Modal */}
      <ExpressiveModal
        open={archiveOpen}
        onClose={() => setArchiveOpen(false)}
        title={copy.featuredArchive}
        subtitle="Current spotlight queue and previous weekly picks"
      >
        <div className="space-y-4">
          <ConnectedButtonGroup
            value={archiveTab}
            onChange={setArchiveTab}
            options={[
              { value: 'current', label: 'Current Queue' },
              { value: 'previous', label: 'Previous Picks' },
            ]}
          />
          <div className="space-y-3">
            {FEATURED_ARCHIVE.filter((f) =>
              archiveTab === 'current' ? f.isCurrent : !f.isCurrent
            ).map((f) => (
              <div
                key={f.id}
                onClick={() => {
                  setArchiveOpen(false);
                  onSelectTorrent(f.torrentId);
                }}
                className="m3-card-press flex items-center gap-4 p-3 rounded-[24px] bg-md-surface-container hover:bg-md-surface-high cursor-pointer"
              >
                <ExpressivePoster
                  image={f.image}
                  title={f.title}
                  category={f.category}
                  shape={f.shape}
                  accentHue={f.accentHue}
                  dataSaver={settings.dataSaver}
                  aspectClass="w-20 h-14 shrink-0"
                  className="rounded-2xl"
                />
                <div className="min-w-0 flex-1">
                  <div className="text-xs text-md-on-surface-variant">
                    {f.dateRange} · {f.category}
                  </div>
                  <div className="font-display-expressive font-bold text-base truncate">
                    {f.title}
                  </div>
                  <div className="text-xs font-mono tabular text-md-on-surface-variant">
                    {f.size} · {f.seeders} seeders · {f.completed} completed
                  </div>
                </div>
                <ArrowUpRight className="w-4 h-4 text-md-primary shrink-0 mr-1" />
              </div>
            ))}
          </div>
        </div>
      </ExpressiveModal>
    </div>
  );
}
