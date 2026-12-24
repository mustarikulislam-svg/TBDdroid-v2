import React from 'react';
import {
  BookOpen,
  Coins,
  FolderDown,
  Lock,
  ShieldCheck,
  Sparkles,
  Trash2,
  Zap,
} from 'lucide-react';
import {
  ACTIVITY_TORRENTS,
  REFERENCE_DOCS,
  SEEDBONUS_SHOP,
} from '../data/seedData';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import type {
  AppSettings,
  BonusHistoryItem,
  DownloadHistoryItem,
  HnrItem,
  SavedTorrent,
  SeedbonusShopItem,
  TorrentItem,
  UserProfile,
} from '../types/tbd';
import {
  ConnectedButtonGroup,
  ExpressiveModal,
  SpringButton,
} from './expressive/ExpressiveControls';
import { ExpressiveAvatar, MaterialShape } from './expressive/MaterialShapes';

export type VaultSection =
  | 'overview'
  | 'swarm'
  | 'hnr'
  | 'seedbonus'
  | 'library'
  | 'guide';

export function VaultView({
  initialSection = 'overview',
  profile,
  hnrItems,
  bonusHistory,
  savedTorrents,
  downloadHistory,
  bookmarkedIds,
  torrents,
  settings,
  onSelectTorrent,
  onZapHnr,
  onRedeemShop,
  onRemoveSaved,
}: {
  initialSection?: VaultSection;
  profile: UserProfile;
  hnrItems: HnrItem[];
  bonusHistory: BonusHistoryItem[];
  savedTorrents: SavedTorrent[];
  downloadHistory: DownloadHistoryItem[];
  bookmarkedIds: string[];
  torrents: TorrentItem[];
  settings: AppSettings;
  onSelectTorrent: (id: string) => void;
  onZapHnr: (id: string, method: 'seedbonus' | 'coupon') => void;
  onRedeemShop: (item: SeedbonusShopItem) => void;
  onRemoveSaved: (id: string) => void;
}) {
  const copy = useCopy(settings.language);
  const [section, setSection] = React.useState<VaultSection>(initialSection);
  const [zapTarget, setZapTarget] = React.useState<HnrItem | null>(null);
  const [shopConfirm, setShopConfirm] = React.useState<SeedbonusShopItem | null>(null);
  const [guideKind, setGuideKind] = React.useState<'rules' | 'classes' | 'teams' | 'faq'>('rules');

  React.useEffect(() => {
    setSection(initialSection);
  }, [initialSection]);

  const seeding = ACTIVITY_TORRENTS.filter((a) => a.mode === 'seeding');
  const leeching = ACTIVITY_TORRENTS.filter((a) => a.mode === 'leeching');
  const bookmarkedTorrents = torrents.filter((t) => bookmarkedIds.includes(t.id));
  const activeDoc = REFERENCE_DOCS.find((d) => d.kind === guideKind) || REFERENCE_DOCS[0];

  return (
    <div className="space-y-7 pb-8 m3-screen-enter">
      {/* Expressive Profile Hero Card */}
      <section className="relative overflow-hidden rounded-[32px] bg-md-primary-container text-md-on-primary-container p-6 sm:p-8 flex flex-col sm:flex-row sm:items-center justify-between gap-6">
        <MaterialShape
          shape="softBurst"
          className="absolute -right-12 -top-12 w-56 h-56 text-md-primary/15 pointer-events-none"
        />
        <div className="relative z-10 flex items-center gap-5">
          <ExpressiveAvatar src={profile.avatar} alt={profile.username} size="xl" shape="scallop" />
          <div>
            <div className="text-xs font-semibold opacity-80">
              {profile.rank} · Joined {profile.joined}
            </div>
            <h1 className="font-display-expressive text-3xl sm:text-4xl font-bold tracking-tight leading-tight">
              {profile.username}
            </h1>
            <div className="text-xs sm:text-sm font-mono tabular opacity-85 mt-1">
              Rep {profile.reputation} · {profile.flTokens} FL tokens · {profile.seedToGoCoupons} STG coupons
            </div>
          </div>
        </div>

        <div className="relative z-10 grid grid-cols-3 gap-4 sm:gap-6 font-mono tabular">
          <div>
            <div className="text-xs font-sans opacity-75">Uploaded</div>
            <div className="text-lg sm:text-xl font-bold">{profile.uploaded}</div>
          </div>
          <div>
            <div className="text-xs font-sans opacity-75">Downloaded</div>
            <div className="text-lg sm:text-xl font-bold">{profile.downloaded}</div>
          </div>
          <div>
            <div className="text-xs font-sans opacity-75">Ratio</div>
            <div className="text-lg sm:text-xl font-bold">{profile.ratio.toFixed(2)}</div>
          </div>
        </div>
      </section>

      {/* Section Switcher */}
      <div className="overflow-x-auto no-scrollbar -mx-1 px-1">
        <ConnectedButtonGroup
          size="md"
          value={section}
          onChange={setSection}
          options={[
            { value: 'overview', label: 'Overview' },
            { value: 'swarm', label: 'Swarm', badge: ACTIVITY_TORRENTS.length },
            { value: 'hnr', label: 'H&R Shield', badge: hnrItems.length },
            { value: 'seedbonus', label: 'Seedbonus' },
            { value: 'library', label: 'Library', badge: bookmarkedIds.length },
            { value: 'guide', label: 'Guide' },
          ]}
        />
      </div>

      {/* OVERVIEW */}
      {section === 'overview' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          <button
            type="button"
            onClick={() => {
              haptics.tick();
              setSection('seedbonus');
            }}
            className="m3-card-press rounded-[28px] bg-md-tertiary-container text-md-on-tertiary-container p-6 text-left space-y-2 cursor-pointer"
          >
            <Coins className="w-6 h-6" />
            <div className="text-xs font-medium opacity-80">Seedbonus Balance</div>
            <div className="font-display-expressive text-3xl font-bold tabular">
              {profile.seedbonus.toLocaleString()} SB
            </div>
            <div className="text-xs opacity-80 tabular">Earning +{profile.hourlyRate} SB / hour</div>
          </button>

          <button
            type="button"
            onClick={() => {
              haptics.tick();
              setSection('hnr');
            }}
            className={`m3-card-press rounded-[28px] p-6 text-left space-y-2 cursor-pointer ${
              hnrItems.length > 0
                ? 'bg-md-warning-container text-md-on-warning-container'
                : 'bg-md-success-container text-md-on-success-container'
            }`}
          >
            <ShieldCheck className="w-6 h-6" />
            <div className="text-xs font-medium opacity-80">H&R Shield</div>
            <div className="font-display-expressive text-3xl font-bold">
              {hnrItems.length === 0 ? 'All Clear' : `${hnrItems.length} Warning`}
            </div>
            <div className="text-xs opacity-80">
              {hnrItems.length === 0 ? copy.allCleared : 'Tap to zap with Seedbonus or coupon'}
            </div>
          </button>

          <button
            type="button"
            onClick={() => {
              haptics.tick();
              setSection('library');
            }}
            className="m3-card-press rounded-[28px] bg-md-secondary-container text-md-on-secondary-container p-6 text-left space-y-2 cursor-pointer"
          >
            <FolderDown className="w-6 h-6" />
            <div className="text-xs font-medium opacity-80">Saved Library</div>
            <div className="font-display-expressive text-3xl font-bold tabular">
              {bookmarkedIds.length} Saved
            </div>
            <div className="text-xs opacity-80 tabular">
              {savedTorrents.length} .torrent files queued
            </div>
          </button>
        </div>
      )}

      {/* SWARM */}
      {section === 'swarm' && (
        <div className="space-y-6">
          {[
            { label: `Currently Seeding (${seeding.length})`, rows: seeding },
            { label: `Currently Leeching (${leeching.length})`, rows: leeching },
          ].map((grp) => (
            <div key={grp.label} className="space-y-3">
              <h2 className="font-display-expressive text-xl font-bold">{grp.label}</h2>
              <div className="rounded-[28px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
                {grp.rows.map((a) => (
                  <button
                    key={a.id}
                    type="button"
                    onClick={() => onSelectTorrent(a.torrentId)}
                    className="w-full p-4 sm:p-5 text-left flex flex-col sm:flex-row sm:items-center justify-between gap-3 hover:bg-md-surface-low cursor-pointer"
                  >
                    <div className="min-w-0">
                      <div className="text-xs text-md-primary font-medium">
                        {a.category} · {a.size} · {a.seedTime}
                      </div>
                      <div className="font-display-expressive font-bold text-base truncate mt-0.5">
                        {a.title}
                      </div>
                    </div>
                    <div className="font-mono tabular text-xs sm:text-sm flex items-center gap-4 shrink-0">
                      <span>↑ {a.uploaded}</span>
                      <span>Ratio {a.ratio.toFixed(2)}</span>
                      <span className="font-semibold text-md-primary">{a.speed}</span>
                    </div>
                  </button>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      {/* H&R SHIELD */}
      {section === 'hnr' && (
        <div className="space-y-4">
          {hnrItems.length === 0 ? (
            <div className="rounded-[28px] bg-md-success-container text-md-on-success-container p-10 text-center space-y-2">
              <ShieldCheck className="w-10 h-10 mx-auto" />
              <h3 className="font-display-expressive text-2xl font-bold">Clean Record</h3>
              <p className="text-sm opacity-85">
                Every completed download is seeded cleanly with zero Hit & Run warnings.
              </p>
            </div>
          ) : (
            hnrItems.map((h) => (
              <div
                key={h.id}
                className="rounded-[28px] bg-md-surface-lowest p-5 sm:p-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
              >
                <div className="min-w-0 space-y-1">
                  <div className="text-xs font-semibold text-md-warning">
                    {h.deadline} · {h.seedRemaining}
                  </div>
                  <div className="font-display-expressive text-lg font-bold truncate">
                    {h.title}
                  </div>
                  <div className="text-xs font-mono tabular text-md-on-surface-variant">
                    Size: {h.size} · Zap cost: {h.zapCostSb.toLocaleString()} SB (or 1 Seed To Go coupon)
                  </div>
                </div>
                <SpringButton
                  variant="tertiary"
                  onClick={() => setZapTarget(h)}
                >
                  <Zap className="w-4 h-4" />
                  <span>Zap H&R</span>
                </SpringButton>
              </div>
            ))
          )}
        </div>
      )}

      {/* SEEDBONUS LAB */}
      {section === 'seedbonus' && (
        <div className="space-y-7">
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
            {SEEDBONUS_SHOP.map((item) => (
              <div
                key={item.id}
                className="rounded-[28px] bg-md-surface-lowest p-5 flex flex-col gap-3"
              >
                <div className="text-xs font-semibold text-md-primary">{item.category}</div>
                <h3 className="font-display-expressive text-lg font-bold leading-snug">
                  {item.title}
                </h3>
                <p className="text-xs text-md-on-surface-variant leading-relaxed flex-1">
                  {item.description}
                </p>
                <div className="pt-2 border-t border-md-outline-variant/30 flex items-center justify-between gap-2">
                  <span className="font-mono tabular text-sm font-bold text-md-tertiary">
                    {item.costSb.toLocaleString()} SB
                  </span>
                  <SpringButton
                    size="sm"
                    variant="tonal"
                    disabled={profile.seedbonus < item.costSb}
                    onClick={() => setShopConfirm(item)}
                  >
                    Redeem
                  </SpringButton>
                </div>
              </div>
            ))}
          </div>

          <div className="space-y-3">
            <h2 className="font-display-expressive text-xl font-bold">Recent Activity</h2>
            <div className="rounded-[28px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
              {bonusHistory.map((bh) => (
                <div key={bh.id} className="px-5 py-3.5 flex items-center justify-between gap-4 text-sm">
                  <div>
                    <div className="font-medium">{bh.label}</div>
                    <div className="text-xs text-md-on-surface-variant">{bh.time}</div>
                  </div>
                  <div
                    className={`font-mono tabular font-bold ${
                      bh.delta >= 0 ? 'text-md-success' : 'text-md-tertiary'
                    }`}
                  >
                    {bh.delta >= 0 ? `+${bh.delta}` : bh.delta} SB
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* LIBRARY */}
      {section === 'library' && (
        <div className="space-y-6">
          <div className="rounded-[24px] bg-md-tertiary-container text-md-on-tertiary-container p-4 flex items-start gap-3">
            <Lock className="w-5 h-5 shrink-0 mt-0.5" />
            <div className="text-xs sm:text-sm leading-relaxed">
              <strong>{copy.privacyTitle}:</strong> {copy.privacyBody}
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <div className="space-y-3">
              <h2 className="font-display-expressive text-xl font-bold">
                Bookmarked Releases ({bookmarkedTorrents.length})
              </h2>
              <div className="rounded-[26px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
                {bookmarkedTorrents.length === 0 ? (
                  <div className="p-6 text-sm text-md-on-surface-variant">
                    Tap the bookmark button on any torrent to keep it here.
                  </div>
                ) : (
                  bookmarkedTorrents.map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => onSelectTorrent(t.id)}
                      className="w-full p-4 text-left hover:bg-md-surface-low cursor-pointer"
                    >
                      <div className="font-semibold text-sm truncate">{t.title}</div>
                      <div className="text-xs font-mono tabular text-md-on-surface-variant mt-0.5">
                        {t.category} · {t.size} · {t.seeders} seeders
                      </div>
                    </button>
                  ))
                )}
              </div>
            </div>

            <div className="space-y-3">
              <h2 className="font-display-expressive text-xl font-bold">
                Saved .torrent Queue ({savedTorrents.length})
              </h2>
              <div className="rounded-[26px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
                {savedTorrents.length === 0 ? (
                  <div className="p-6 text-sm text-md-on-surface-variant">
                    No downloaded .torrent files saved yet.
                  </div>
                ) : (
                  savedTorrents.map((s) => (
                    <div key={s.id} className="p-4 flex items-center justify-between gap-3">
                      <button
                        type="button"
                        onClick={() => onSelectTorrent(s.torrentId)}
                        className="min-w-0 text-left cursor-pointer"
                      >
                        <div className="font-semibold text-sm truncate">{s.title}</div>
                        <div className="text-xs text-md-on-surface-variant mt-0.5 tabular">
                          {s.size} · {s.savedAt}
                        </div>
                      </button>
                      <button
                        type="button"
                        aria-label="Remove saved torrent"
                        onClick={() => {
                          haptics.tick();
                          onRemoveSaved(s.id);
                        }}
                        className="w-9 h-9 rounded-full hover:bg-md-error-container text-md-error flex items-center justify-center shrink-0 cursor-pointer"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))
                )}
              </div>
            </div>
          </div>

          <div className="space-y-3">
            <h2 className="font-display-expressive text-xl font-bold">Download History</h2>
            <div className="rounded-[26px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
              {downloadHistory.map((d) => (
                <div key={d.id} className="px-5 py-3.5 flex items-center justify-between gap-4 text-sm">
                  <div className="min-w-0">
                    <div className="font-medium truncate">{d.title}</div>
                    <div className="text-xs text-md-on-surface-variant">{d.downloadedAt} · {d.size}</div>
                  </div>
                  <span className={`text-xs font-semibold shrink-0 ${d.seeded ? 'text-md-success' : 'text-md-warning'}`}>
                    {d.seeded ? 'Seeded' : 'Pending'}
                  </span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* REFERENCE GUIDE */}
      {section === 'guide' && (
        <div className="space-y-5">
          <ConnectedButtonGroup
            value={guideKind}
            onChange={setGuideKind}
            options={[
              { value: 'rules', label: 'Rules', icon: <BookOpen className="w-3.5 h-3.5" /> },
              { value: 'classes', label: 'Classes' },
              { value: 'teams', label: 'Teams' },
              { value: 'faq', label: 'FAQ' },
            ]}
          />
          <div className="rounded-[28px] bg-md-surface-lowest p-6 sm:p-8 space-y-5">
            <div>
              <h2 className="font-display-expressive text-2xl font-bold">{activeDoc.title}</h2>
              <p className="text-sm text-md-on-surface-variant mt-1">{activeDoc.summary}</p>
            </div>
            <div className="space-y-4">
              {activeDoc.sections.map((s) => (
                <div key={s.heading} className="rounded-[22px] bg-md-surface-container p-4 sm:p-5 space-y-1.5">
                  <h3 className="font-display-expressive font-bold text-base">{s.heading}</h3>
                  <p className="text-sm text-md-on-surface-variant leading-relaxed">{s.content}</p>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Zap H&R Confirmation Modal */}
      <ExpressiveModal
        open={Boolean(zapTarget)}
        onClose={() => setZapTarget(null)}
        title="Zap Hit & Run Warning"
        subtitle={zapTarget?.title}
        maxWidth="max-w-md"
      >
        {zapTarget && (
          <div className="space-y-4">
            <p className="text-sm text-md-on-surface-variant leading-relaxed">
              Zapping with Seedbonus deducts <strong>{zapTarget.zapCostSb.toLocaleString()} SB</strong> and increases the next Seedbonus zap cost by 50%. Using a Seed To Go coupon avoids the escalation.
            </p>
            <div className="flex flex-col gap-2">
              <SpringButton
                disabled={profile.seedToGoCoupons <= 0}
                onClick={() => {
                  onZapHnr(zapTarget.id, 'coupon');
                  setZapTarget(null);
                }}
              >
                <Sparkles className="w-4 h-4" />
                <span>Use 1 Seed To Go Coupon ({profile.seedToGoCoupons} left)</span>
              </SpringButton>
              <SpringButton
                variant="tertiary"
                disabled={profile.seedbonus < zapTarget.zapCostSb}
                onClick={() => {
                  onZapHnr(zapTarget.id, 'seedbonus');
                  setZapTarget(null);
                }}
              >
                <Coins className="w-4 h-4" />
                <span>Pay {zapTarget.zapCostSb.toLocaleString()} Seedbonus</span>
              </SpringButton>
            </div>
          </div>
        )}
      </ExpressiveModal>

      {/* Shop Confirmation Modal */}
      <ExpressiveModal
        open={Boolean(shopConfirm)}
        onClose={() => setShopConfirm(null)}
        title={shopConfirm?.title || ''}
        subtitle={shopConfirm ? `${shopConfirm.costSb.toLocaleString()} Seedbonus` : ''}
        maxWidth="max-w-md"
      >
        {shopConfirm && (
          <div className="space-y-4">
            <p className="text-sm text-md-on-surface-variant leading-relaxed">
              {shopConfirm.confirmNote}
            </p>
            <div className="flex justify-end gap-2">
              <SpringButton variant="text" onClick={() => setShopConfirm(null)}>
                Cancel
              </SpringButton>
              <SpringButton
                onClick={() => {
                  onRedeemShop(shopConfirm);
                  setShopConfirm(null);
                }}
              >
                Confirm trade
              </SpringButton>
            </div>
          </div>
        )}
      </ExpressiveModal>
    </div>
  );
}
