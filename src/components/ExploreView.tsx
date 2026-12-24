import React from 'react';
import {
  Clock,
  FolderPlus,
  Plus,
  Search,
  SlidersHorizontal,
  Star,
  X,
} from 'lucide-react';
import {
  FORUM_SECTIONS,
  MEDIA_CATALOG,
  REFERENCE_DOCS,
  USER_DIRECTORY,
} from '../data/seedData';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import type {
  AppSettings,
  ForumTopic,
  MediaCatalogItem,
  SearchScope,
  TorrentItem,
  Watchlist,
} from '../types/tbd';
import {
  ConnectedButtonGroup,
  ExpressiveModal,
  SpringButton,
} from './expressive/ExpressiveControls';
import { ExpressiveLoader } from './expressive/ExpressiveLoader';
import { ExpressivePoster } from './expressive/MaterialShapes';

const SCOPES: { value: SearchScope; label: string }[] = [
  { value: 'torrents', label: 'Torrents' },
  { value: 'movies', label: 'Movies' },
  { value: 'tv', label: 'TV Series' },
  { value: 'forums', label: 'Forums' },
  { value: 'users', label: 'Users' },
  { value: 'faq', label: 'FAQ' },
];

export function ExploreView({
  torrents,
  topics,
  watchlists,
  settings,
  onSelectTorrent,
  onOpenTopic,
  onCreateWatchlist,
  onAddToWatchlist,
  onRateMedia,
  mediaRatings,
}: {
  torrents: TorrentItem[];
  topics: ForumTopic[];
  watchlists: Watchlist[];
  settings: AppSettings;
  onSelectTorrent: (id: string) => void;
  onOpenTopic: (topicId: string) => void;
  onCreateWatchlist: (name: string, type: 'movie' | 'series', privacy: 'private' | 'public') => void;
  onAddToWatchlist: (watchlistId: string, mediaId: string) => void;
  onRateMedia: (mediaId: string, rating: number) => void;
  mediaRatings: Record<string, number>;
}) {
  const copy = useCopy(settings.language);
  const [scope, setScope] = React.useState<SearchScope>(settings.defaultSearchScope);
  const [query, setQuery] = React.useState('');
  const [recentSearches, setRecentSearches] = React.useState<string[]>([
    'Monsoon',
    'Dolby Vision',
    'Cloudglass',
    'FLAC',
  ]);
  const [showFilters, setShowFilters] = React.useState(false);
  const [minRating, setMinRating] = React.useState(0);
  const [freeleechOnly, setFreeleechOnly] = React.useState(false);
  const [mediaModule, setMediaModule] = React.useState<'all' | 'trending' | 'new' | 'top'>('all');
  const [searching, setSearching] = React.useState(false);
  const [selectedMedia, setSelectedMedia] = React.useState<MediaCatalogItem | null>(null);
  const [newWlOpen, setNewWlOpen] = React.useState(false);
  const [wlName, setWlName] = React.useState('');
  const [wlType, setWlType] = React.useState<'movie' | 'series'>('movie');
  const [wlPrivacy, setWlPrivacy] = React.useState<'private' | 'public'>('private');
  const [tempRating, setTempRating] = React.useState(80);

  const q = query.trim().toLowerCase();

  // Gentle expressive contained loading feedback when changing scope
  const switchScope = (next: SearchScope) => {
    setScope(next);
    setSearching(true);
    setTimeout(() => setSearching(false), 320);
  };

  const commitRecent = (text: string) => {
    const clean = text.trim();
    if (!clean) return;
    setRecentSearches((prev) => [clean, ...prev.filter((r) => r !== clean)].slice(0, 6));
  };

  const torrentMatches = torrents.filter((t) => {
    if (freeleechOnly && !t.freeleech) return false;
    if (t.rating < minRating) return false;
    if (!q) return true;
    return (
      t.title.toLowerCase().includes(q) ||
      t.category.toLowerCase().includes(q) ||
      t.genres.some((g) => g.toLowerCase().includes(q))
    );
  });

  const mediaMatches = (kind: 'movie' | 'tv') =>
    MEDIA_CATALOG.filter((m) => m.kind === kind)
      .filter((m) => (mediaModule === 'all' ? true : m.module === mediaModule))
      .filter((m) => m.imdb >= minRating)
      .filter((m) => {
        if (!q) return true;
        return (
          m.title.toLowerCase().includes(q) ||
          m.genres.some((g) => g.toLowerCase().includes(q)) ||
          m.director.toLowerCase().includes(q)
        );
      });

  const forumMatches = topics.filter((t) =>
    !q ? true : t.title.toLowerCase().includes(q) || t.sectionName.toLowerCase().includes(q)
  );

  const userMatches = USER_DIRECTORY.filter((u) =>
    !q ? true : u.username.toLowerCase().includes(q) || u.rank.toLowerCase().includes(q)
  );

  const faqSections = REFERENCE_DOCS.flatMap((d) =>
    d.sections.map((s) => ({ ...s, docTitle: d.title }))
  ).filter((s) =>
    !q
      ? true
      : s.heading.toLowerCase().includes(q) || s.content.toLowerCase().includes(q)
  );

  return (
    <div className="space-y-7 pb-8 m3-screen-enter">
      {/* Header */}
      <div className="flex items-end justify-between gap-4 flex-wrap">
        <div>
          <h1 className="font-display-expressive text-3xl sm:text-4xl font-bold tracking-tight">
            {copy.navExplore}
          </h1>
          <p className="text-sm text-md-on-surface-variant mt-1">
            Unified Khoj search, Movies & TV catalogue, and personal Watchlists
          </p>
        </div>
        <SpringButton
          variant="tonal"
          size="sm"
          onClick={() => setNewWlOpen(true)}
        >
          <FolderPlus className="w-4 h-4" />
          <span>New Watchlist</span>
        </SpringButton>
      </div>

      {/* Expressive Giant Pill Search Bar */}
      <form
        onSubmit={(e) => {
          e.preventDefault();
          commitRecent(query);
          haptics.detent();
        }}
        className="flex items-center gap-2"
      >
        <div className="flex-1 flex items-center gap-3 h-14 px-5 rounded-full bg-md-surface-container focus-within:bg-md-surface-lowest focus-within:ring-2 focus-within:ring-md-primary transition-all">
          <Search className="w-5 h-5 text-md-primary shrink-0" />
          <input
            type="search"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={copy.searchPlaceholder}
            className="flex-1 bg-transparent text-sm sm:text-base text-md-on-surface placeholder:text-md-on-surface-variant/70 focus:outline-none min-w-0"
          />
          {query && (
            <button
              type="button"
              aria-label="Clear search"
              onClick={() => {
                haptics.tick();
                setQuery('');
              }}
              className="w-8 h-8 rounded-full hover:bg-md-surface-high flex items-center justify-center cursor-pointer"
            >
              <X className="w-4 h-4" />
            </button>
          )}
        </div>
        <button
          type="button"
          aria-label="Toggle filters"
          onClick={() => {
            haptics.toggle();
            setShowFilters((s) => !s);
          }}
          className={`m3-spring h-14 w-14 rounded-2xl active:rounded-full flex items-center justify-center shrink-0 cursor-pointer ${
            showFilters
              ? 'bg-md-primary text-md-on-primary'
              : 'bg-md-secondary-container text-md-on-secondary-container'
          }`}
        >
          <SlidersHorizontal className="w-5 h-5" />
        </button>
      </form>

      {/* Scope Connected Switcher */}
      <div className="overflow-x-auto no-scrollbar -mx-1 px-1">
        <ConnectedButtonGroup
          size="md"
          value={scope}
          onChange={switchScope}
          options={SCOPES}
        />
      </div>

      {/* Expandable Filter Panel */}
      {showFilters && (
        <div className="rounded-[28px] bg-md-surface-container p-5 space-y-4 m3-screen-enter">
          <div className="flex items-center justify-between gap-2">
            <h3 className="font-display-expressive font-bold text-base">Filters</h3>
            <button
              type="button"
              onClick={() => {
                setMinRating(0);
                setFreeleechOnly(false);
                setMediaModule('all');
                haptics.tick();
              }}
              className="text-xs font-semibold text-md-primary hover:underline cursor-pointer"
            >
              Reset all
            </button>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 items-center">
            <label className="space-y-1.5 text-sm">
              <div className="flex justify-between">
                <span className="text-md-on-surface-variant">Min Rating</span>
                <span className="font-mono tabular font-semibold">
                  {minRating > 0 ? `${minRating.toFixed(1)}+` : 'Any'}
                </span>
              </div>
              <input
                type="range"
                min={0}
                max={9}
                step={0.5}
                value={minRating}
                onChange={(e) => setMinRating(parseFloat(e.target.value))}
                className="w-full accent-[var(--md-primary)]"
              />
            </label>
            <label className="flex items-center gap-3 cursor-pointer">
              <input
                type="checkbox"
                checked={freeleechOnly}
                onChange={(e) => setFreeleechOnly(e.target.checked)}
                className="w-5 h-5 accent-[var(--md-primary)] rounded"
              />
              <span className="text-sm font-medium">Freeleech torrents only</span>
            </label>
            <div className="flex items-center gap-1.5 flex-wrap">
              {(['all', 'trending', 'new', 'top'] as const).map((mod) => (
                <button
                  key={mod}
                  type="button"
                  onClick={() => {
                    haptics.tick();
                    setMediaModule(mod);
                  }}
                  className={`m3-spring px-3 py-1.5 rounded-full text-xs font-semibold capitalize cursor-pointer ${
                    mediaModule === mod
                      ? 'bg-md-primary text-md-on-primary'
                      : 'bg-md-surface-lowest text-md-on-surface-variant'
                  }`}
                >
                  {mod}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Recent Searches */}
      {!q && recentSearches.length > 0 && (
        <div className="flex items-center gap-2 flex-wrap">
          <span className="text-xs text-md-on-surface-variant inline-flex items-center gap-1 mr-1">
            <Clock className="w-3.5 h-3.5" /> Recent:
          </span>
          {recentSearches.map((term) => (
            <button
              key={term}
              type="button"
              onClick={() => {
                haptics.tick();
                setQuery(term);
              }}
              className="m3-spring h-8 px-3 rounded-full bg-md-surface-container hover:bg-md-surface-high text-xs font-medium text-md-on-surface cursor-pointer"
            >
              {term}
            </button>
          ))}
          <button
            type="button"
            onClick={() => {
              haptics.tick();
              setRecentSearches([]);
            }}
            className="text-xs text-md-primary font-semibold px-2 cursor-pointer hover:underline"
          >
            Clear
          </button>
        </div>
      )}

      {/* Results Area */}
      {searching ? (
        <div className="py-16 flex justify-center">
          <ExpressiveLoader size="md" label={`Searching ${scope}...`} />
        </div>
      ) : (
        <div className="space-y-8">
          {scope === 'torrents' && (
            <div className="space-y-3">
              <div className="text-xs text-md-on-surface-variant tabular">
                {torrentMatches.length} releases found
              </div>
              <div className="rounded-[28px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
                {torrentMatches.map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => {
                      haptics.tick();
                      commitRecent(query);
                      onSelectTorrent(t.id);
                    }}
                    className="w-full p-4 flex items-center gap-4 text-left hover:bg-md-surface-low transition-colors cursor-pointer"
                  >
                    <ExpressivePoster
                      image={t.image}
                      title={t.title}
                      category={t.category}
                      shape={t.shape}
                      accentHue={t.accentHue}
                      dataSaver={settings.dataSaver}
                      aspectClass="w-16 h-12 shrink-0"
                      className="rounded-xl"
                    />
                    <div className="min-w-0 flex-1">
                      <div className="font-display-expressive font-bold text-sm sm:text-base truncate">
                        {t.title}
                      </div>
                      <div className="text-xs text-md-on-surface-variant mt-0.5 tabular">
                        {t.category} · {t.size} · {t.seeders} seeders · IMDb {t.rating}
                      </div>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {(scope === 'movies' || scope === 'tv') && (
            <div className="space-y-8">
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
                {mediaMatches(scope === 'movies' ? 'movie' : 'tv').map((m) => (
                  <article
                    key={m.id}
                    onClick={() => {
                      haptics.tick();
                      setSelectedMedia(m);
                      setTempRating(mediaRatings[m.id] ?? Math.round(m.tbdRating / 10) * 10);
                    }}
                    className="group m3-card-press rounded-[28px] bg-md-surface-lowest overflow-hidden cursor-pointer flex flex-col"
                  >
                    <ExpressivePoster
                      image={m.image}
                      title={m.title}
                      category={m.kind === 'movie' ? 'Movies' : 'TV'}
                      shape={m.shape}
                      accentHue={m.accentHue}
                      dataSaver={settings.dataSaver}
                      aspectClass="aspect-[16/10]"
                    />
                    <div className="p-5 flex flex-col gap-2">
                      <div className="text-xs text-md-on-surface-variant flex items-center gap-1.5">
                        <span>{m.year}</span>
                        <span aria-hidden="true">·</span>
                        <span>{m.genres.join(', ')}</span>
                        <span aria-hidden="true">·</span>
                        <span className="font-mono tabular text-md-tertiary font-semibold">
                          {m.imdb}
                        </span>
                      </div>
                      <h3 className="font-display-expressive text-xl font-bold leading-snug group-hover:text-md-primary transition-colors">
                        {m.title}
                      </h3>
                      <p className="text-sm text-md-on-surface-variant line-clamp-2 leading-relaxed">
                        {m.plot}
                      </p>
                    </div>
                  </article>
                ))}
              </div>

              {/* Watchlists Shelf */}
              <div className="space-y-3">
                <h2 className="font-display-expressive text-2xl font-bold">
                  Your Watchlists
                </h2>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                  {watchlists.map((wl) => (
                    <div
                      key={wl.id}
                      className="rounded-[26px] bg-md-surface-container p-5 flex items-center justify-between gap-4"
                    >
                      <div className="min-w-0">
                        <div className="text-xs text-md-on-surface-variant capitalize">
                          {wl.type} · {wl.privacy} · Updated {wl.updatedAt}
                        </div>
                        <div className="font-display-expressive text-lg font-bold truncate mt-0.5">
                          {wl.name}
                        </div>
                        <div className="text-xs text-md-primary font-semibold mt-1 tabular">
                          {wl.itemIds.length} saved titles
                        </div>
                      </div>
                      <SpringButton
                        variant="tonal"
                        size="sm"
                        onClick={() => {
                          const first = MEDIA_CATALOG.find((m) => wl.itemIds.includes(m.id));
                          if (first) setSelectedMedia(first);
                        }}
                      >
                        Open
                      </SpringButton>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

          {scope === 'forums' && (
            <div className="space-y-4">
              <div className="rounded-[28px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
                {forumMatches.map((t) => (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => {
                      haptics.tick();
                      onOpenTopic(t.id);
                    }}
                    className="w-full p-4 text-left hover:bg-md-surface-low transition-colors cursor-pointer"
                  >
                    <div className="text-xs text-md-primary font-medium">
                      {t.sectionName} · {t.lastPostAt}
                    </div>
                    <div className="font-display-expressive font-bold text-base mt-0.5">
                      {t.title}
                    </div>
                    <div className="text-xs text-md-on-surface-variant mt-1 tabular">
                      {t.replies} replies · {t.views} views · by {t.author}
                    </div>
                  </button>
                ))}
              </div>
              <div className="text-xs text-md-on-surface-variant">
                Sections indexed: {FORUM_SECTIONS.map((s) => s.name).join(' · ')}
              </div>
            </div>
          )}

          {scope === 'users' && (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              {userMatches.map((u) => (
                <div
                  key={u.id}
                  className="rounded-[26px] bg-md-surface-lowest p-5 flex items-center justify-between gap-4"
                >
                  <div>
                    <div className="font-display-expressive text-lg font-bold">
                      {u.username}
                    </div>
                    <div className="text-xs text-md-on-surface-variant mt-0.5">
                      {u.rank} · Joined {u.joined}
                    </div>
                  </div>
                  <div className="text-right font-mono tabular">
                    <div className="text-base font-bold text-md-primary">
                      {u.ratio}
                    </div>
                    <div className="text-xs text-md-on-surface-variant">
                      {u.uploads} uploads
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}

          {scope === 'faq' && (
            <div className="space-y-3">
              {faqSections.map((s) => (
                <div key={s.heading} className="rounded-[24px] bg-md-surface-lowest p-5 space-y-1.5">
                  <div className="text-xs text-md-primary font-medium">{s.docTitle}</div>
                  <h3 className="font-display-expressive font-bold text-lg">{s.heading}</h3>
                  <p className="text-sm text-md-on-surface-variant leading-relaxed">{s.content}</p>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Media Detail Sheet */}
      <ExpressiveModal
        open={Boolean(selectedMedia)}
        onClose={() => setSelectedMedia(null)}
        title={selectedMedia?.title || ''}
        subtitle={
          selectedMedia
            ? `${selectedMedia.year} · ${selectedMedia.genres.join(', ')} · ${selectedMedia.runtime}`
            : ''
        }
      >
        {selectedMedia && (
          <div className="space-y-5">
            <ExpressivePoster
              image={selectedMedia.image}
              title={selectedMedia.title}
              category={selectedMedia.kind === 'movie' ? 'Movies' : 'TV'}
              shape={selectedMedia.shape}
              accentHue={selectedMedia.accentHue}
              aspectClass="aspect-[16/9]"
              className="rounded-[24px]"
            />
            <p className="text-sm sm:text-base text-md-on-surface leading-relaxed">
              {selectedMedia.plot}
            </p>
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-sm">
              <div className="rounded-2xl bg-md-surface-container p-3">
                <div className="text-xs text-md-on-surface-variant">IMDb</div>
                <div className="font-mono tabular font-bold text-lg">{selectedMedia.imdb}</div>
              </div>
              <div className="rounded-2xl bg-md-surface-container p-3">
                <div className="text-xs text-md-on-surface-variant">TBD Users</div>
                <div className="font-mono tabular font-bold text-lg">
                  {mediaRatings[selectedMedia.id] ?? selectedMedia.tbdRating}%
                </div>
              </div>
              <div className="rounded-2xl bg-md-surface-container p-3">
                <div className="text-xs text-md-on-surface-variant">Director</div>
                <div className="font-semibold text-sm truncate mt-1">{selectedMedia.director}</div>
              </div>
              <div className="rounded-2xl bg-md-surface-container p-3">
                <div className="text-xs text-md-on-surface-variant">Status</div>
                <div className="font-semibold text-sm truncate mt-1">{selectedMedia.status}</div>
              </div>
            </div>

            {/* Interactive 10-100 TBD Site Rating Slider */}
            <div className="rounded-[24px] bg-md-surface-container p-4 space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-sm font-semibold inline-flex items-center gap-1.5">
                  <Star className="w-4 h-4 text-md-tertiary" /> Rate this title
                </span>
                <span className="font-mono tabular font-bold text-md-primary">{tempRating} / 100</span>
              </div>
              <input
                type="range"
                min={10}
                max={100}
                step={10}
                value={tempRating}
                onChange={(e) => setTempRating(parseInt(e.target.value, 10))}
                className="w-full accent-[var(--md-primary)]"
              />
              <div className="flex items-center justify-between gap-2 flex-wrap">
                <SpringButton
                  size="sm"
                  onClick={() => onRateMedia(selectedMedia.id, tempRating)}
                >
                  Save rating
                </SpringButton>
                <div className="flex items-center gap-1.5 flex-wrap">
                  {watchlists.map((wl) => {
                    const added = wl.itemIds.includes(selectedMedia.id);
                    return (
                      <SpringButton
                        key={wl.id}
                        size="sm"
                        variant={added ? 'tonal' : 'outlined'}
                        onClick={() => onAddToWatchlist(wl.id, selectedMedia.id)}
                      >
                        <Plus className="w-3.5 h-3.5" />
                        <span>{added ? `In ${wl.name}` : wl.name}</span>
                      </SpringButton>
                    );
                  })}
                </div>
              </div>
            </div>

            {/* Related Torrents */}
            <div className="space-y-2">
              <h4 className="font-display-expressive font-bold text-base">Available releases</h4>
              {selectedMedia.relatedTorrentIds.map((tid) => {
                const t = torrents.find((x) => x.id === tid);
                if (!t) return null;
                return (
                  <button
                    key={t.id}
                    type="button"
                    onClick={() => {
                      setSelectedMedia(null);
                      onSelectTorrent(t.id);
                    }}
                    className="w-full rounded-2xl bg-md-surface-container hover:bg-md-surface-high p-3.5 text-left flex items-center justify-between gap-3 cursor-pointer"
                  >
                    <div className="min-w-0">
                      <div className="font-semibold text-sm truncate">{t.title}</div>
                      <div className="text-xs font-mono tabular text-md-on-surface-variant">
                        {t.size} · {t.seeders} seeders
                      </div>
                    </div>
                    <span className="text-xs font-semibold text-md-primary shrink-0">Open</span>
                  </button>
                );
              })}
            </div>
          </div>
        )}
      </ExpressiveModal>

      {/* New Watchlist Modal */}
      <ExpressiveModal
        open={newWlOpen}
        onClose={() => setNewWlOpen(false)}
        title="Create Watchlist"
        maxWidth="max-w-md"
      >
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!wlName.trim()) return;
            onCreateWatchlist(wlName.trim(), wlType, wlPrivacy);
            setWlName('');
            setNewWlOpen(false);
          }}
          className="space-y-4"
        >
          <label className="block space-y-1.5 text-sm">
            <span className="font-medium">List name</span>
            <input
              type="text"
              value={wlName}
              onChange={(e) => setWlName(e.target.value)}
              placeholder="e.g. Classic Criterion Picks"
              className="w-full h-11 px-4 rounded-2xl bg-md-surface-container focus:outline-2 focus:outline-md-primary"
            />
          </label>
          <div className="flex items-center gap-3 flex-wrap">
            <ConnectedButtonGroup
              value={wlType}
              onChange={setWlType}
              options={[
                { value: 'movie', label: 'Movies' },
                { value: 'series', label: 'Series' },
              ]}
            />
            <ConnectedButtonGroup
              value={wlPrivacy}
              onChange={setWlPrivacy}
              options={[
                { value: 'private', label: 'Private' },
                { value: 'public', label: 'Public' },
              ]}
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <SpringButton variant="text" onClick={() => setNewWlOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton type="submit" disabled={!wlName.trim()}>
              Create
            </SpringButton>
          </div>
        </form>
      </ExpressiveModal>
    </div>
  );
}
