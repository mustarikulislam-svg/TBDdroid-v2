import React from 'react';
import {
  Bell,
  Compass,
  Flame,
  Lock,
  MessageSquare,
  Moon,
  Search,
  Settings,
  Shield,
  Sun,
} from 'lucide-react';
import {
  INITIAL_BONUS_HISTORY,
  INITIAL_DOWNLOAD_HISTORY,
  INITIAL_FORUM_TOPICS,
  INITIAL_HNR,
  INITIAL_MAIL_THREADS,
  INITIAL_NOTIFICATIONS,
  INITIAL_PROFILE,
  INITIAL_REQUESTS,
  INITIAL_SAVED_TORRENTS,
  INITIAL_WATCHLISTS,
  FORUM_SECTIONS,
  TORRENTS,
} from './data/seedData';
import { CommunityView } from './components/CommunityView';
import { DiscoverView } from './components/DiscoverView';
import { ExploreView } from './components/ExploreView';
import {
  ExpressiveModal,
  ExpressiveToast,
  SpringButton,
  type ToastMessage,
} from './components/expressive/ExpressiveControls';
import { ExpressiveLoader } from './components/expressive/ExpressiveLoader';
import { MaterialShape } from './components/expressive/MaterialShapes';
import { SettingsView } from './components/SettingsView';
import { TorrentDetailModal } from './components/TorrentDetailModal';
import { UpdatesOverlay } from './components/UpdatesOverlay';
import { VaultView, type VaultSection } from './components/VaultView';
import { configureFeedback, haptics } from './lib/haptics';
import { useCopy } from './lib/i18n';
import {
  APP_DEFAULT_VERSION,
  compareVersions,
  createPreviewRelease,
  DEFAULT_UPDATE_REPO,
  fetchLatestGitHubRelease,
} from './lib/updater';
import type {
  AppSettings,
  BonusHistoryItem,
  CommentItem,
  DownloadHistoryItem,
  ForumTopic,
  GitHubRelease,
  HnrItem,
  MailThread,
  NavTab,
  NotificationItem,
  RequestItem,
  SavedTorrent,
  SeedbonusShopItem,
  TorrentCategory,
  TorrentItem,
  UpdateStatus,
  UserProfile,
  Watchlist,
} from './types/tbd';

const STORAGE_KEY = 'tbdflow_state_v1';

const DEFAULT_SETTINGS: AppSettings = {
  theme: 'light',
  palette: 'cobalt',
  amoled: false,
  fontScale: 1,
  language: 'en',
  startTab: 'discover',
  defaultSearchScope: 'torrents',
  dataSaver: false,
  hapticsEnabled: true,
  soundEnabled: false,
  appLockEnabled: false,
  updateRepo: DEFAULT_UPDATE_REPO,
  autoCheckUpdates: true,
  includePrereleases: false,
};

function loadState<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return fallback;
    const parsed = JSON.parse(raw);
    return parsed[key] ?? fallback;
  } catch {
    return fallback;
  }
}

export default function App() {
  const [settings, setSettings] = React.useState<AppSettings>(() => {
    const saved = loadState<Partial<AppSettings>>('settings', {});
    const merged = { ...DEFAULT_SETTINGS, ...saved };
    if (!merged.updateRepo || merged.updateRepo === 'mustarikul/TBDdroid') {
      merged.updateRepo = DEFAULT_UPDATE_REPO;
    }
    return merged;
  });
  const [activeTab, setActiveTab] = React.useState<NavTab>(settings.startTab);
  const [switching, setSwitching] = React.useState(false);
  const [vaultSection, setVaultSection] = React.useState<VaultSection>('overview');
  const [locked, setLocked] = React.useState(false);

  const [profile, setProfile] = React.useState<UserProfile>(() =>
    loadState('profile', INITIAL_PROFILE)
  );
  const [bookmarks, setBookmarks] = React.useState<string[]>(() =>
    loadState('bookmarks', ['t-1001', 't-1005'])
  );
  const [thankedIds, setThankedIds] = React.useState<string[]>(() =>
    loadState('thankedIds', [])
  );
  const [reppedIds, setReppedIds] = React.useState<string[]>(() =>
    loadState('reppedIds', [])
  );
  const [reseededIds, setReseededIds] = React.useState<string[]>(() =>
    loadState('reseededIds', [])
  );
  const [commentsByTorrent, setCommentsByTorrent] = React.useState<
    Record<string, CommentItem[]>
  >(() =>
    Object.fromEntries(TORRENTS.map((t) => [t.id, t.comments]))
  );
  const [mediaRatings, setMediaRatings] = React.useState<Record<string, number>>(() =>
    loadState('mediaRatings', {})
  );
  const [watchlists, setWatchlists] = React.useState<Watchlist[]>(() =>
    loadState('watchlists', INITIAL_WATCHLISTS)
  );
  const [topics, setTopics] = React.useState<ForumTopic[]>(() =>
    loadState('topics', INITIAL_FORUM_TOPICS)
  );
  const [activeTopicId, setActiveTopicId] = React.useState<string | null>(null);
  const [upvotedPostIds, setUpvotedPostIds] = React.useState<string[]>(() =>
    loadState('upvotedPostIds', [])
  );
  const [requests, setRequests] = React.useState<RequestItem[]>(() =>
    loadState('requests', INITIAL_REQUESTS)
  );
  const [votedRequestIds, setVotedRequestIds] = React.useState<string[]>(() =>
    loadState('votedRequestIds', [])
  );
  const [mailThreads, setMailThreads] = React.useState<MailThread[]>(() =>
    loadState('mailThreads', INITIAL_MAIL_THREADS)
  );
  const [hnrItems, setHnrItems] = React.useState<HnrItem[]>(() =>
    loadState('hnrItems', INITIAL_HNR)
  );
  const [bonusHistory, setBonusHistory] = React.useState<BonusHistoryItem[]>(() =>
    loadState('bonusHistory', INITIAL_BONUS_HISTORY)
  );
  const [savedTorrents, setSavedTorrents] = React.useState<SavedTorrent[]>(() =>
    loadState('savedTorrents', INITIAL_SAVED_TORRENTS)
  );
  const [downloadHistory, setDownloadHistory] = React.useState<DownloadHistoryItem[]>(() =>
    loadState('downloadHistory', INITIAL_DOWNLOAD_HISTORY)
  );
  const [notifications, setNotifications] = React.useState<NotificationItem[]>(() =>
    loadState('notifications', INITIAL_NOTIFICATIONS)
  );

  const [selectedTorrentId, setSelectedTorrentId] = React.useState<string | null>(null);
  const [notifOpen, setNotifOpen] = React.useState(false);
  const [toast, setToast] = React.useState<ToastMessage | null>(null);

  // GitHub Releases Updater state
  const [currentVersion, setCurrentVersion] = React.useState<string>(() =>
    loadState('currentVersion', APP_DEFAULT_VERSION)
  );
  const [updateStatus, setUpdateStatus] = React.useState<UpdateStatus>('idle');
  const [latestRelease, setLatestRelease] = React.useState<GitHubRelease | null>(null);
  const [updateError, setUpdateError] = React.useState<string | null>(null);
  const [lastCheckedAt, setLastCheckedAt] = React.useState<string | null>(null);
  const [updateDialogOpen, setUpdateDialogOpen] = React.useState(false);
  const [installerOpen, setInstallerOpen] = React.useState(false);
  const autoCheckedRef = React.useRef(false);

  const copy = useCopy(settings.language);
  const unreadNotifs = notifications.filter((n) => n.unread).length;
  const selectedTorrent = TORRENTS.find((t) => t.id === selectedTorrentId) || null;

  const notify = React.useCallback((text: string, tone: 'info' | 'success' | 'error' = 'info') => {
    setToast({ id: Date.now(), text, tone });
  }, []);

  React.useEffect(() => {
    if (!toast) return;
    const id = window.setTimeout(() => setToast(null), 3200);
    return () => window.clearTimeout(id);
  }, [toast]);

  // Apply dynamic palette, theme, AMOLED, font scale
  React.useEffect(() => {
    const root = document.documentElement;
    root.setAttribute('data-palette', settings.palette);
    root.style.setProperty('--app-font-scale', String(settings.fontScale));

    const applyDark = () => {
      const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
      const isDark =
        settings.theme === 'dark' || (settings.theme === 'system' && prefersDark);
      root.classList.toggle('dark', isDark);
      root.classList.toggle('amoled', isDark && settings.amoled);
    };
    applyDark();
    configureFeedback(settings.hapticsEnabled, settings.soundEnabled);
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    mq.addEventListener('change', applyDark);
    return () => mq.removeEventListener('change', applyDark);
  }, [settings]);

  // Persist user state
  React.useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({
          settings,
          profile,
          bookmarks,
          thankedIds,
          reppedIds,
          reseededIds,
          mediaRatings,
          watchlists,
          topics,
          upvotedPostIds,
          requests,
          votedRequestIds,
          mailThreads,
          hnrItems,
          bonusHistory,
          savedTorrents,
          downloadHistory,
          notifications,
          currentVersion,
        })
      );
    } catch {
      // ignore storage quota errors
    }
  }, [
    settings,
    profile,
    bookmarks,
    thankedIds,
    reppedIds,
    reseededIds,
    mediaRatings,
    watchlists,
    topics,
    upvotedPostIds,
    requests,
    votedRequestIds,
    mailThreads,
    hnrItems,
    bonusHistory,
    savedTorrents,
    downloadHistory,
    notifications,
    currentVersion,
  ]);

  const navigate = (next: NavTab) => {
    if (next === activeTab) return;
    haptics.detent();
    setSwitching(true);
    setActiveTab(next);
    window.scrollTo({ top: 0, behavior: 'smooth' });
    setTimeout(() => setSwitching(false), 260);
  };

  const toggleThemeQuick = () => {
    haptics.toggle();
    const isDark = document.documentElement.classList.contains('dark');
    setSettings((s) => ({ ...s, theme: isDark ? 'light' : 'dark' }));
  };

  const handleToggleBookmark = (id: string) => {
    setBookmarks((prev) => {
      const exists = prev.includes(id);
      notify(exists ? 'Removed from bookmarks' : 'Added to bookmarks', 'success');
      return exists ? prev.filter((x) => x !== id) : [id, ...prev];
    });
  };

  const handleDownload = (t: TorrentItem) => {
    if (!savedTorrents.some((s) => s.torrentId === t.id)) {
      setSavedTorrents((prev) => [
        {
          id: `sv-${Date.now()}`,
          torrentId: t.id,
          title: t.title,
          size: t.size,
          savedAt: 'Just now',
          category: t.category,
        },
        ...prev,
      ]);
    }
    setDownloadHistory((prev) => [
      {
        id: `dh-${Date.now()}`,
        torrentId: t.id,
        title: t.title,
        category: t.category,
        size: t.size,
        downloadedAt: 'Just now',
        seeded: false,
      },
      ...prev,
    ]);
    notify(`Queued .torrent for ${t.title.slice(0, 32)}…`, 'success');
  };

  const handleGiftBonus = (torrentId: string, amount: number) => {
    if (profile.seedbonus < amount) {
      notify('Insufficient Seedbonus balance', 'error');
      return;
    }
    setProfile((p) => ({ ...p, seedbonus: p.seedbonus - amount }));
    setBonusHistory((prev) => [
      {
        id: `bh-${Date.now()}`,
        label: `Gifted to ${TORRENTS.find((t) => t.id === torrentId)?.title.slice(0, 32) || 'release'}`,
        delta: -amount,
        time: 'Just now',
      },
      ...prev,
    ]);
    notify(`Sent ${amount} Seedbonus to uploader`, 'success');
  };

  const handleReseed = (torrentId: string, bounty: number) => {
    const total = 300 + bounty;
    if (profile.seedbonus < total || profile.reseedQuotaLeft <= 0) {
      notify('Cannot submit reseed request right now', 'error');
      return;
    }
    setProfile((p) => ({
      ...p,
      seedbonus: p.seedbonus - total,
      reseedQuotaLeft: Math.max(0, p.reseedQuotaLeft - 1),
    }));
    setReseededIds((prev) => [...prev, torrentId]);
    setBonusHistory((prev) => [
      { id: `bh-${Date.now()}`, label: 'Reseed request + bounty', delta: -total, time: 'Just now' },
      ...prev,
    ]);
    notify(`Reseed request posted (${total} SB deducted)`, 'success');
  };

  const handleZapHnr = (id: string, method: 'seedbonus' | 'coupon') => {
    const target = hnrItems.find((h) => h.id === id);
    if (!target) return;
    if (method === 'coupon') {
      if (profile.seedToGoCoupons <= 0) return;
      setProfile((p) => ({ ...p, seedToGoCoupons: p.seedToGoCoupons - 1 }));
      notify('H&R cleared using 1 Seed To Go coupon', 'success');
    } else {
      if (profile.seedbonus < target.zapCostSb) return;
      setProfile((p) => ({ ...p, seedbonus: p.seedbonus - target.zapCostSb }));
      setBonusHistory((prev) => [
        { id: `bh-${Date.now()}`, label: `H&R zap: ${target.title.slice(0, 26)}`, delta: -target.zapCostSb, time: 'Just now' },
        ...prev,
      ]);
      notify(`H&R zapped (${target.zapCostSb} SB deducted)`, 'success');
    }
    setHnrItems((prev) => prev.filter((h) => h.id !== id));
  };

  const handleRedeemShop = (item: SeedbonusShopItem) => {
    if (profile.seedbonus < item.costSb) {
      notify('Not enough Seedbonus', 'error');
      return;
    }
    setProfile((p) => ({
      ...p,
      seedbonus: p.seedbonus - item.costSb,
      flTokens: item.category === 'Token' ? p.flTokens + 1 : p.flTokens,
      seedToGoCoupons: item.category === 'Coupon' ? p.seedToGoCoupons + 1 : p.seedToGoCoupons,
    }));
    setBonusHistory((prev) => [
      { id: `bh-${Date.now()}`, label: `Shop: ${item.title}`, delta: -item.costSb, time: 'Just now' },
      ...prev,
    ]);
    notify(`Redeemed ${item.title}`, 'success');
  };

  const handleClearCache = () => {
    localStorage.removeItem(STORAGE_KEY);
    setBookmarks(['t-1001', 't-1005']);
    setThankedIds([]);
    setReppedIds([]);
    setReseededIds([]);
    setWatchlists(INITIAL_WATCHLISTS);
    notify('Local cache cleared', 'info');
  };

  const handleCheckUpdates = React.useCallback(
    async (silent = false) => {
      setUpdateStatus('checking');
      setUpdateError(null);
      try {
        const rel = await fetchLatestGitHubRelease(
          settings.updateRepo,
          settings.includePrereleases
        );
        const nowLabel = new Date().toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        setLastCheckedAt(nowLabel);
        setLatestRelease(rel);
        if (compareVersions(rel.version, currentVersion) > 0) {
          setUpdateStatus('available');
          if (!silent) {
            setUpdateDialogOpen(true);
            haptics.confirm();
          }
        } else {
          setUpdateStatus('up_to_date');
          if (!silent) notify(`Up to date on v${currentVersion}`, 'success');
        }
      } catch (err) {
        const msg = err instanceof Error ? err.message : 'Unable to reach GitHub.';
        setUpdateStatus('error');
        setUpdateError(msg);
        if (!silent) notify(msg, 'error');
      }
    },
    [settings.updateRepo, settings.includePrereleases, currentVersion, notify]
  );

  const handlePreviewUpdate = () => {
    const preview = createPreviewRelease(currentVersion);
    setLatestRelease(preview);
    setUpdateStatus('available');
    setUpdateError(null);
    setUpdateDialogOpen(true);
  };

  React.useEffect(() => {
    if (!settings.autoCheckUpdates || autoCheckedRef.current) return;
    autoCheckedRef.current = true;
    const id = window.setTimeout(() => {
      handleCheckUpdates(true);
    }, 1200);
    return () => window.clearTimeout(id);
  }, [settings.autoCheckUpdates, handleCheckUpdates]);

  const navItems: { id: NavTab; label: string; icon: React.ReactNode; badge?: number }[] = [
    { id: 'discover', label: copy.navDiscover, icon: <Flame className="w-5 h-5" /> },
    { id: 'explore', label: copy.navExplore, icon: <Search className="w-5 h-5" /> },
    {
      id: 'community',
      label: copy.navCommunity,
      icon: <MessageSquare className="w-5 h-5" />,
      badge: mailThreads.filter((m) => m.unread).length,
    },
    {
      id: 'vault',
      label: copy.navVault,
      icon: <Shield className="w-5 h-5" />,
      badge: hnrItems.length,
    },
    {
      id: 'settings',
      label: copy.navSettings,
      icon: <Settings className="w-5 h-5" />,
      badge: updateStatus === 'available' ? 1 : undefined,
    },
  ];

  // App Lock Preview Screen
  if (locked) {
    return (
      <div className="min-h-screen bg-md-surface text-md-on-surface flex items-center justify-center p-6">
        <div className="max-w-sm w-full rounded-[36px] bg-md-surface-lowest p-8 text-center space-y-5 shadow-xl">
          <MaterialShape shape="cookie7" className="w-20 h-20 mx-auto text-md-primary-container">
            <Lock className="w-8 h-8 text-md-primary" />
          </MaterialShape>
          <div>
            <h1 className="font-display-expressive text-2xl font-bold">TBD Flow is locked</h1>
            <p className="text-sm text-md-on-surface-variant mt-1">
              Confirm to resume your session.
            </p>
          </div>
          <SpringButton className="w-full" onClick={() => setLocked(false)}>
            Unlock
          </SpringButton>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-md-surface text-md-on-surface flex flex-col lg:flex-row">
      {/* Desktop Material 3 Expressive Navigation Rail */}
      <aside className="hidden lg:flex lg:flex-col lg:w-24 xl:w-64 lg:shrink-0 sticky top-0 h-screen bg-md-surface-low border-r border-md-outline-variant/30 px-3 xl:px-4 py-5 justify-between z-30">
        <div className="space-y-7">
          {/* Brand Wordmark */}
          <button
            type="button"
            onClick={() => navigate('discover')}
            className="flex items-center gap-3 px-2 cursor-pointer group"
          >
            <MaterialShape
              shape="softBurst"
              className="w-11 h-11 text-md-primary shrink-0 group-hover:rotate-12 transition-transform duration-500 ease-[cubic-bezier(0.34,1.56,0.64,1)]"
            >
              <Compass className="w-5 h-5 text-md-on-primary" />
            </MaterialShape>
            <span className="hidden xl:inline font-display-expressive text-xl font-extrabold tracking-tight whitespace-nowrap">
              {copy.brand}
            </span>
          </button>

          {/* Expressive Navigation Destinations */}
          <nav className="flex flex-col gap-1.5" aria-label="Primary navigation">
            {navItems.map((item) => {
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => navigate(item.id)}
                  className={`m3-spring relative flex flex-col xl:flex-row items-center gap-1 xl:gap-3.5 px-2 xl:px-4 py-2.5 xl:h-12 cursor-pointer ${
                    active
                      ? 'bg-md-primary-container text-md-on-primary-container rounded-full font-bold'
                      : 'text-md-on-surface-variant hover:bg-md-surface-container rounded-2xl font-medium'
                  }`}
                >
                  <div className="relative flex items-center justify-center">
                    {item.icon}
                    {typeof item.badge === 'number' && item.badge > 0 && (
                      <span className="absolute -top-1 -right-1.5 min-w-[16px] h-4 px-1 rounded-full bg-md-tertiary text-md-on-tertiary text-[10px] font-mono tabular font-bold flex items-center justify-center">
                        {item.badge}
                      </span>
                    )}
                  </div>
                  <span className="text-[11px] xl:text-sm whitespace-nowrap">{item.label}</span>
                </button>
              );
            })}
          </nav>
        </div>

        {/* Bottom Utility Actions */}
        <div className="flex flex-col gap-2">
          <button
            type="button"
            onClick={() => {
              haptics.tick();
              setNotifOpen(true);
            }}
            className="m3-spring flex flex-col xl:flex-row items-center gap-1 xl:gap-3.5 px-2 xl:px-4 py-2.5 xl:h-11 rounded-2xl text-md-on-surface-variant hover:bg-md-surface-container cursor-pointer"
          >
            <div className="relative">
              <Bell className="w-5 h-5" />
              {unreadNotifs > 0 && (
                <span className="absolute -top-1 -right-1.5 min-w-[15px] h-[15px] px-1 rounded-full bg-md-primary text-md-on-primary text-[9px] font-bold flex items-center justify-center">
                  {unreadNotifs}
                </span>
              )}
            </div>
            <span className="text-[11px] xl:text-sm whitespace-nowrap">{copy.notifications}</span>
          </button>

          <button
            type="button"
            onClick={toggleThemeQuick}
            aria-label="Toggle theme"
            className="m3-spring flex flex-col xl:flex-row items-center gap-1 xl:gap-3.5 px-2 xl:px-4 py-2.5 xl:h-11 rounded-2xl text-md-on-surface-variant hover:bg-md-surface-container cursor-pointer"
          >
            <Sun className="w-5 h-5 hidden dark:block" />
            <Moon className="w-5 h-5 block dark:hidden" />
            <span className="text-[11px] xl:text-sm whitespace-nowrap">Switch theme</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 min-w-0 flex flex-col">
        {/* Compact Mobile Top App Bar */}
        <header className="lg:hidden sticky top-0 z-30 h-12 px-4 bg-md-surface/90 backdrop-blur-md border-b border-md-outline-variant/30 flex items-center justify-between gap-3">
          <button
            type="button"
            onClick={() => navigate('discover')}
            className="flex items-center gap-2 cursor-pointer"
          >
            <MaterialShape shape="softBurst" className="w-7 h-7 text-md-primary">
              <Compass className="w-3.5 h-3.5 text-md-on-primary" />
            </MaterialShape>
            <span className="font-display-expressive text-base font-extrabold tracking-tight">
              {copy.brand}
            </span>
          </button>
          <div className="flex items-center gap-0.5">
            <button
              type="button"
              aria-label="Notifications"
              onClick={() => {
                haptics.tick();
                setNotifOpen(true);
              }}
              className="relative m3-spring w-9 h-9 rounded-full hover:bg-md-surface-container flex items-center justify-center cursor-pointer"
            >
              <Bell className="w-4 h-4" />
              {unreadNotifs > 0 && (
                <span className="absolute top-1 right-1 min-w-[14px] h-[14px] px-0.5 rounded-full bg-md-tertiary text-md-on-tertiary text-[9px] font-bold flex items-center justify-center">
                  {unreadNotifs}
                </span>
              )}
            </button>
            <button
              type="button"
              aria-label="Toggle theme"
              onClick={toggleThemeQuick}
              className="m3-spring w-9 h-9 rounded-full hover:bg-md-surface-container flex items-center justify-center cursor-pointer"
            >
              <Sun className="w-4 h-4 hidden dark:block" />
              <Moon className="w-4 h-4 block dark:hidden" />
            </button>
          </div>
        </header>

        {/* Scrollable Viewport */}
        <main className="flex-1 w-full max-w-[1280px] mx-auto px-4 sm:px-6 lg:px-8 pt-5 sm:pt-7 pb-24 lg:pb-10">
          {switching ? (
            <div className="min-h-[55vh] flex items-center justify-center">
              <ExpressiveLoader size="lg" />
            </div>
          ) : (
            <>
              {activeTab === 'discover' && (
                <DiscoverView
                  torrents={TORRENTS}
                  profile={profile}
                  hnrCount={hnrItems.length}
                  seedingCount={2}
                  leechingCount={1}
                  bookmarks={bookmarks}
                  settings={settings}
                  onSelectTorrent={setSelectedTorrentId}
                  onToggleBookmark={handleToggleBookmark}
                  onDownload={handleDownload}
                  onJumpToVault={(sec) => {
                    setVaultSection(sec || 'overview');
                    navigate('vault');
                  }}
                />
              )}

              {activeTab === 'explore' && (
                <ExploreView
                  torrents={TORRENTS}
                  topics={topics}
                  watchlists={watchlists}
                  settings={settings}
                  mediaRatings={mediaRatings}
                  onSelectTorrent={setSelectedTorrentId}
                  onOpenTopic={(topicId) => {
                    setActiveTopicId(topicId);
                    navigate('community');
                  }}
                  onCreateWatchlist={(name, type, privacy) => {
                    setWatchlists((prev) => [
                      {
                        id: `wl-${Date.now()}`,
                        name,
                        type,
                        privacy,
                        itemIds: [],
                        updatedAt: 'Just now',
                      },
                      ...prev,
                    ]);
                    notify(`Created watchlist "${name}"`, 'success');
                  }}
                  onAddToWatchlist={(wlId, mediaId) => {
                    setWatchlists((prev) =>
                      prev.map((w) =>
                        w.id === wlId && !w.itemIds.includes(mediaId)
                          ? { ...w, itemIds: [...w.itemIds, mediaId], updatedAt: 'Just now' }
                          : w
                      )
                    );
                    notify('Updated watchlist', 'success');
                  }}
                  onRateMedia={(mediaId, rating) => {
                    setMediaRatings((prev) => ({ ...prev, [mediaId]: rating }));
                    notify(`Saved TBD rating: ${rating}/100`, 'success');
                  }}
                />
              )}

              {activeTab === 'community' && (
                <CommunityView
                  topics={topics}
                  activeTopicId={activeTopicId}
                  requests={requests}
                  mailThreads={mailThreads}
                  votedRequestIds={votedRequestIds}
                  upvotedPostIds={upvotedPostIds}
                  settings={settings}
                  onSelectTopic={setActiveTopicId}
                  onToggleTopicFollow={(id) => {
                    setTopics((prev) =>
                      prev.map((t) => (t.id === id ? { ...t, followed: !t.followed } : t))
                    );
                    notify('Updated topic follow state', 'info');
                  }}
                  onToggleTopicBookmark={(id) => {
                    setTopics((prev) =>
                      prev.map((t) => (t.id === id ? { ...t, bookmarked: !t.bookmarked } : t))
                    );
                    notify('Updated topic bookmark', 'info');
                  }}
                  onUpvotePost={(topicId, postId) => {
                    if (upvotedPostIds.includes(postId)) return;
                    setUpvotedPostIds((prev) => [...prev, postId]);
                    setTopics((prev) =>
                      prev.map((t) =>
                        t.id === topicId
                          ? {
                              ...t,
                              posts: t.posts.map((p) =>
                                p.id === postId ? { ...p, upvotes: p.upvotes + 1 } : p
                              ),
                            }
                          : t
                      )
                    );
                  }}
                  onReplyTopic={(topicId, text, quote) => {
                    setTopics((prev) =>
                      prev.map((t) =>
                        t.id === topicId
                          ? {
                              ...t,
                              replies: t.replies + 1,
                              lastPostAt: 'Just now',
                              posts: [
                                ...t.posts,
                                {
                                  id: `fp-${Date.now()}`,
                                  author: profile.username,
                                  rank: profile.rank,
                                  time: 'Just now',
                                  text,
                                  quoteAuthor: quote?.author,
                                  quoteText: quote?.text,
                                  upvotes: 0,
                                },
                              ],
                            }
                          : t
                      )
                    );
                    notify('Reply posted', 'success');
                  }}
                  onCreateTopic={(sectionId, title, body) => {
                    const sec = FORUM_SECTIONS.find((s) => s.id === sectionId) || FORUM_SECTIONS[0];
                    const id = `ft-${Date.now()}`;
                    setTopics((prev) => [
                      {
                        id,
                        sectionId: sec.id,
                        sectionName: sec.name,
                        groupName: sec.group,
                        title,
                        author: profile.username,
                        replies: 0,
                        views: 1,
                        lastPostAt: 'Just now',
                        posts: [
                          {
                            id: `fp-${Date.now()}`,
                            author: profile.username,
                            rank: profile.rank,
                            time: 'Just now',
                            text: body,
                            upvotes: 0,
                            isOp: true,
                          },
                        ],
                      },
                      ...prev,
                    ]);
                    setActiveTopicId(id);
                    notify('Topic published', 'success');
                  }}
                  onVoteRequest={(id) => {
                    if (votedRequestIds.includes(id)) return;
                    setVotedRequestIds((prev) => [...prev, id]);
                    setRequests((prev) =>
                      prev.map((r) => (r.id === id ? { ...r, votes: r.votes + 1 } : r))
                    );
                    notify('Vote recorded', 'success');
                  }}
                  onCreateRequest={(title, category: Exclude<TorrentCategory, 'All'>, details, bountyGb) => {
                    setRequests((prev) => [
                      {
                        id: `req-${Date.now()}`,
                        title,
                        category,
                        requester: profile.username,
                        isMine: true,
                        bountyGb,
                        votes: 1,
                        details,
                        expiresIn: '14 days left',
                        createdAt: 'Just now',
                      },
                      ...prev,
                    ]);
                    notify('Request posted', 'success');
                  }}
                  onFillRequest={(id, url) => {
                    setRequests((prev) =>
                      prev.map((r) => (r.id === id ? { ...r, filled: true, fillUrl: url } : r))
                    );
                    notify('Request marked filled', 'success');
                  }}
                  onDeleteRequest={(id) => {
                    setRequests((prev) => prev.filter((r) => r.id !== id));
                    notify('Request removed', 'info');
                  }}
                  onSendMailReply={(threadId, body) => {
                    setMailThreads((prev) =>
                      prev.map((m) =>
                        m.id === threadId
                          ? {
                              ...m,
                              updatedAt: 'Just now',
                              messages: [
                                ...m.messages,
                                {
                                  id: `mm-${Date.now()}`,
                                  sender: profile.username,
                                  time: 'Just now',
                                  body,
                                  isMine: true,
                                },
                              ],
                            }
                          : m
                      )
                    );
                    notify('Message sent', 'success');
                  }}
                  onComposeMail={(to, subject, body) => {
                    setMailThreads((prev) => [
                      {
                        id: `ml-${Date.now()}`,
                        subject,
                        participant: to,
                        rank: 'Member',
                        unread: false,
                        updatedAt: 'Just now',
                        messages: [
                          {
                            id: `mm-${Date.now()}`,
                            sender: profile.username,
                            time: 'Just now',
                            body,
                            isMine: true,
                          },
                        ],
                      },
                      ...prev,
                    ]);
                    notify(`Sent PM to ${to}`, 'success');
                  }}
                  onMarkThreadRead={(threadId) => {
                    setMailThreads((prev) =>
                      prev.map((m) => (m.id === threadId ? { ...m, unread: false } : m))
                    );
                  }}
                  onDeleteThread={(threadId) => {
                    setMailThreads((prev) => prev.filter((m) => m.id !== threadId));
                    notify('Conversation deleted', 'info');
                  }}
                />
              )}

              {activeTab === 'vault' && (
                <VaultView
                  initialSection={vaultSection}
                  profile={profile}
                  hnrItems={hnrItems}
                  bonusHistory={bonusHistory}
                  savedTorrents={savedTorrents}
                  downloadHistory={downloadHistory}
                  bookmarkedIds={bookmarks}
                  torrents={TORRENTS}
                  settings={settings}
                  onSelectTorrent={setSelectedTorrentId}
                  onZapHnr={handleZapHnr}
                  onRedeemShop={handleRedeemShop}
                  onRemoveSaved={(id) => {
                    setSavedTorrents((prev) => prev.filter((s) => s.id !== id));
                    notify('Removed from saved queue', 'info');
                  }}
                />
              )}

              {activeTab === 'settings' && (
                <SettingsView
                  settings={settings}
                  currentVersion={currentVersion}
                  updateStatus={updateStatus}
                  latestRelease={latestRelease}
                  updateError={updateError}
                  lastCheckedAt={lastCheckedAt}
                  onUpdate={(patch) => {
                    setSettings((prev) => ({ ...prev, ...patch }));
                    if (patch.appLockEnabled) setLocked(true);
                  }}
                  onClearCache={handleClearCache}
                  onCheckUpdates={() => handleCheckUpdates(false)}
                  onOpenUpdateDialog={() => setUpdateDialogOpen(true)}
                  onPreviewUpdate={handlePreviewUpdate}
                />
              )}
            </>
          )}
        </main>
      </div>

      {/* Mobile Floating M3 Expressive Pill Navigation Bar */}
      <nav
        aria-label="Mobile navigation"
        className="lg:hidden fixed bottom-2 inset-x-3 z-40 max-w-md mx-auto h-14 px-1.5 rounded-full bg-md-surface-lowest/95 dark:bg-md-surface-high/95 backdrop-blur-xl shadow-[0_8px_28px_rgba(0,0,0,0.16)] border border-md-outline-variant/40 flex items-center justify-between gap-1"
      >
        {navItems.map((item) => {
          const active = activeTab === item.id;
          return (
            <button
              key={item.id}
              type="button"
              onClick={() => navigate(item.id)}
              aria-label={item.label}
              title={item.label}
              className={`m3-spring relative flex-1 min-w-0 h-11 px-1 rounded-full flex items-center justify-center cursor-pointer ${
                active
                  ? 'bg-md-primary-container text-md-on-primary-container'
                  : 'text-md-on-surface-variant'
              }`}
            >
              <div className="relative flex flex-col items-center justify-center gap-0.5 max-w-full">
                {item.icon}
                <span className="sr-only sm:not-sr-only text-[10px] font-semibold leading-none truncate max-w-full">
                  {item.label}
                </span>
                {typeof item.badge === 'number' && item.badge > 0 && (
                  <span className="absolute -top-1 -right-2 min-w-[14px] h-[14px] px-0.5 rounded-full bg-md-tertiary text-md-on-tertiary text-[9px] font-bold flex items-center justify-center">
                    {item.badge}
                  </span>
                )}
              </div>
            </button>
          );
        })}
      </nav>

      {/* Torrent Detail Expressive Sheet */}
      <TorrentDetailModal
        torrent={selectedTorrent}
        profile={profile}
        settings={settings}
        isBookmarked={selectedTorrent ? bookmarks.includes(selectedTorrent.id) : false}
        hasThanked={selectedTorrent ? thankedIds.includes(selectedTorrent.id) : false}
        hasRepped={selectedTorrent ? reppedIds.includes(selectedTorrent.id) : false}
        hasReseeded={selectedTorrent ? reseededIds.includes(selectedTorrent.id) : false}
        comments={selectedTorrent ? commentsByTorrent[selectedTorrent.id] || [] : []}
        onClose={() => setSelectedTorrentId(null)}
        onDownload={handleDownload}
        onToggleBookmark={handleToggleBookmark}
        onThank={(id) => {
          setThankedIds((prev) => [...prev, id]);
          setProfile((p) => ({ ...p, seedbonus: p.seedbonus + 10 }));
          notify('Thanked uploader (+10 SB)', 'success');
        }}
        onAddRep={(id) => {
          setReppedIds((prev) => [...prev, id]);
          notify('Added reputation point', 'success');
        }}
        onGiftBonus={handleGiftBonus}
        onReseed={handleReseed}
        onReport={(_id, reason) => {
          notify(`Report sent: ${reason}`, 'info');
        }}
        onPostComment={(id, text) => {
          setCommentsByTorrent((prev) => ({
            ...prev,
            [id]: [
              {
                id: `c-${Date.now()}`,
                author: profile.username,
                rank: profile.rank,
                time: 'Just now',
                text,
                upvotes: 0,
              },
              ...(prev[id] || []),
            ],
          }));
          notify('Comment posted', 'success');
        }}
        onRate={(_id, score) => {
          notify(`Saved TBD score: ${score}/100`, 'success');
        }}
        onNotify={notify}
      />

      {/* Notifications Drawer */}
      <ExpressiveModal
        open={notifOpen}
        onClose={() => setNotifOpen(false)}
        title={copy.notifications}
        maxWidth="max-w-md"
      >
        <div className="space-y-3">
          <div className="flex justify-end">
            <button
              type="button"
              onClick={() => {
                haptics.tick();
                setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
              }}
              className="text-xs font-semibold text-md-primary hover:underline cursor-pointer"
            >
              Mark all read
            </button>
          </div>
          {notifications.map((n) => (
            <button
              key={n.id}
              type="button"
              onClick={() => {
                setNotifications((prev) =>
                  prev.map((x) => (x.id === n.id ? { ...x, unread: false } : x))
                );
                setNotifOpen(false);
                if (n.targetTab) navigate(n.targetTab);
              }}
              className={`w-full rounded-[22px] p-4 text-left space-y-1 cursor-pointer transition-colors ${
                n.unread ? 'bg-md-primary-container/50' : 'bg-md-surface-container'
              }`}
            >
              <div className="flex items-center justify-between gap-2 text-xs">
                <span className="font-semibold text-md-primary">{n.title}</span>
                <span className="text-md-on-surface-variant">{n.time}</span>
              </div>
              <p className="text-sm text-md-on-surface leading-relaxed">{n.body}</p>
            </button>
          ))}
        </div>
      </ExpressiveModal>

      <UpdatesOverlay
        dialogOpen={updateDialogOpen}
        installerOpen={installerOpen}
        currentVersion={currentVersion}
        release={latestRelease}
        settings={settings}
        onCloseDialog={() => setUpdateDialogOpen(false)}
        onStartInstall={() => {
          // Immediately hide the update dialog before showing the full-screen installer card
          setUpdateDialogOpen(false);
          setInstallerOpen(true);
        }}
        onCompleteOpenApp={(newVersion) => {
          setInstallerOpen(false);
          setCurrentVersion(newVersion);
          setUpdateStatus('up_to_date');
          setActiveTab(settings.startTab);
          window.scrollTo({ top: 0, behavior: 'smooth' });
          notify(`TBD Flow updated to v${newVersion}`, 'success');
        }}
      />

      <ExpressiveToast toast={toast} />
    </div>
  );
}
