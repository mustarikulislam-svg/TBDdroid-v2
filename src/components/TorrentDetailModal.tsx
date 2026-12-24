import React from 'react';
import {
  ArrowDownToLine,
  Award,
  Bookmark,
  BookmarkCheck,
  ChevronDown,
  Flag,
  Gift,
  Heart,
  RefreshCcw,
  Share2,
  Star,
  ThumbsUp,
} from 'lucide-react';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import type {
  AppSettings,
  CommentItem,
  TorrentItem,
  UserProfile,
} from '../types/tbd';
import {
  BBCodeComposer,
  ExpressiveModal,
  SplitActionButton,
  SpringButton,
} from './expressive/ExpressiveControls';
import { ExpressivePoster } from './expressive/MaterialShapes';

const GIFT_AMOUNTS = [50, 100, 200, 500, 1000];
const REPORT_REASONS = [
  'Corrupt or broken file',
  'Duplicate Upload',
  'Incorrect MediaInfo / tags',
  'Missing subtitles advertised',
  'Other',
];

export function TorrentDetailModal({
  torrent,
  profile,
  settings,
  isBookmarked,
  hasThanked,
  hasRepped,
  hasReseeded,
  comments,
  onClose,
  onDownload,
  onToggleBookmark,
  onThank,
  onAddRep,
  onGiftBonus,
  onReseed,
  onReport,
  onPostComment,
  onRate,
  onNotify,
}: {
  torrent: TorrentItem | null;
  profile: UserProfile;
  settings: AppSettings;
  isBookmarked: boolean;
  hasThanked: boolean;
  hasRepped: boolean;
  hasReseeded: boolean;
  comments: CommentItem[];
  onClose: () => void;
  onDownload: (t: TorrentItem) => void;
  onToggleBookmark: (id: string) => void;
  onThank: (id: string) => void;
  onAddRep: (id: string) => void;
  onGiftBonus: (id: string, amount: number) => void;
  onReseed: (id: string, bounty: number) => void;
  onReport: (id: string, reason: string, comment: string) => void;
  onPostComment: (id: string, text: string) => void;
  onRate: (id: string, score: number) => void;
  onNotify: (msg: string, tone?: 'info' | 'success' | 'error') => void;
}) {
  const copy = useCopy(settings.language);
  const [expandedMedia, setExpandedMedia] = React.useState<string>('General');
  const [giftOpen, setGiftOpen] = React.useState(false);
  const [giftAmount, setGiftAmount] = React.useState(100);
  const [reseedOpen, setReseedOpen] = React.useState(false);
  const [reseedBounty, setReseedBounty] = React.useState(500);
  const [reportOpen, setReportOpen] = React.useState(false);
  const [reportReason, setReportReason] = React.useState(REPORT_REASONS[0]);
  const [reportNote, setReportNote] = React.useState('');
  const [commentText, setCommentText] = React.useState('');
  const [showAllComments, setShowAllComments] = React.useState(false);
  const [lightboxImg, setLightboxImg] = React.useState<string | null>(null);
  const [cooldown, setCooldown] = React.useState(0);
  const [ratingVal, setRatingVal] = React.useState(90);

  React.useEffect(() => {
    if (cooldown <= 0) return;
    const id = window.setInterval(() => setCooldown((c) => Math.max(0, c - 1)), 1000);
    return () => window.clearInterval(id);
  }, [cooldown]);

  if (!torrent) return null;

  const visibleComments = showAllComments ? comments : comments.slice(0, 4);

  return (
    <>
      <ExpressiveModal
        open={Boolean(torrent)}
        onClose={onClose}
        title={torrent.title}
        subtitle={`${torrent.category} · ${torrent.subCategory} · ${torrent.uploadedAt}`}
        maxWidth="max-w-4xl"
      >
        <div className="space-y-6">
          {/* Hero Visual + Actions */}
          <div className="grid grid-cols-1 md:grid-cols-12 gap-5 items-stretch">
            <div className="md:col-span-7">
              <ExpressivePoster
                image={torrent.image}
                title={torrent.title}
                category={torrent.category}
                shape={torrent.shape}
                accentHue={torrent.accentHue}
                aspectClass="aspect-[16/9] md:h-full"
                className="rounded-[24px]"
              />
            </div>
            <div className="md:col-span-5 flex flex-col justify-between gap-4 rounded-[24px] bg-md-surface-container p-5">
              <div className="space-y-3">
                <div className="grid grid-cols-2 gap-3 font-mono tabular">
                  <div>
                    <div className="text-xs font-sans text-md-on-surface-variant">Size</div>
                    <div className="text-lg font-bold">{torrent.size}</div>
                  </div>
                  <div>
                    <div className="text-xs font-sans text-md-on-surface-variant">Swarm</div>
                    <div className="text-lg font-bold">
                      <span className="text-md-success">{torrent.seeders}</span>
                      <span className="opacity-40 mx-1">/</span>
                      <span>{torrent.leechers}</span>
                    </div>
                  </div>
                  <div>
                    <div className="text-xs font-sans text-md-on-surface-variant">Completed</div>
                    <div className="text-base font-semibold">{torrent.completed.toLocaleString()}</div>
                  </div>
                  <div>
                    <div className="text-xs font-sans text-md-on-surface-variant">SB Gifted</div>
                    <div className="text-base font-semibold text-md-tertiary">
                      {torrent.seedbonusGifted.toLocaleString()}
                    </div>
                  </div>
                </div>
                <div className="text-xs text-md-on-surface-variant pt-2 border-t border-md-outline-variant/40">
                  Uploaded by <span className="font-semibold text-md-on-surface">{torrent.uploader}</span> · {torrent.uploaderRank} · Rep {torrent.uploaderRep}
                </div>
              </div>

              <div className="flex items-center gap-2 flex-wrap">
                <SplitActionButton
                  primaryLabel={copy.downloadTorrent}
                  primaryIcon={<ArrowDownToLine className="w-4 h-4" />}
                  onPrimary={() => onDownload(torrent)}
                  menuItems={[
                    {
                      label: isBookmarked ? copy.bookmarked : copy.bookmark,
                      icon: isBookmarked ? (
                        <BookmarkCheck className="w-4 h-4 text-md-primary" />
                      ) : (
                        <Bookmark className="w-4 h-4" />
                      ),
                      active: isBookmarked,
                      onClick: () => onToggleBookmark(torrent.id),
                    },
                    {
                      label: 'Copy release title',
                      icon: <Share2 className="w-4 h-4" />,
                      onClick: () => {
                        navigator.clipboard?.writeText(torrent.title).catch(() => {});
                        onNotify('Release title copied', 'info');
                      },
                    },
                  ]}
                />
              </div>
            </div>
          </div>

          {/* Participate Action Bar (every action matches TBDdroid 0.12.0!) */}
          <div className="flex items-center gap-2 flex-wrap">
            <SpringButton
              size="sm"
              variant={isBookmarked ? 'filled' : 'tonal'}
              onClick={() => onToggleBookmark(torrent.id)}
            >
              {isBookmarked ? <BookmarkCheck className="w-4 h-4" /> : <Bookmark className="w-4 h-4" />}
              <span>{isBookmarked ? copy.bookmarked : copy.bookmark}</span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant={hasThanked ? 'filled' : 'tonal'}
              disabled={hasThanked}
              onClick={() => onThank(torrent.id)}
            >
              <Heart className="w-4 h-4" />
              <span>{hasThanked ? 'Thanked' : copy.thankUploader}</span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant={hasRepped ? 'filled' : 'tonal'}
              disabled={hasRepped}
              onClick={() => onAddRep(torrent.id)}
            >
              <Award className="w-4 h-4" />
              <span>{hasRepped ? 'Rep added' : copy.addRep}</span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant="tertiary"
              onClick={() => setGiftOpen(true)}
            >
              <Gift className="w-4 h-4" />
              <span>{copy.giftBonus}</span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant="outlined"
              disabled={hasReseeded}
              onClick={() => setReseedOpen(true)}
            >
              <RefreshCcw className="w-4 h-4" />
              <span>{hasReseeded ? 'Requested' : copy.requestReseed}</span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant="text"
              onClick={() => setReportOpen(true)}
              className="text-md-error"
            >
              <Flag className="w-4 h-4" />
              <span>{copy.report}</span>
            </SpringButton>
          </div>

          {/* Ratings Row */}
          {torrent.ratings.length > 0 && (
            <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
              {torrent.ratings.map((r) => (
                <div key={r.source} className="rounded-2xl bg-md-surface-container px-4 py-3">
                  <div className="text-xs text-md-on-surface-variant">{r.source}</div>
                  <div className="font-display-expressive text-xl font-bold tabular mt-0.5">
                    {r.value}
                  </div>
                </div>
              ))}
            </div>
          )}

          {/* Story & Description */}
          <div className="space-y-4">
            <div>
              <h3 className="font-display-expressive text-lg font-bold mb-1.5">Overview</h3>
              <p className="text-sm sm:text-base text-md-on-surface leading-relaxed">
                {torrent.plot}
              </p>
              <p className="text-sm text-md-on-surface-variant leading-relaxed mt-2">
                {torrent.description}
              </p>
            </div>

            {/* Site rating slider */}
            <div className="rounded-2xl bg-md-surface-container p-4 flex flex-col sm:flex-row sm:items-center gap-4">
              <div className="flex items-center gap-2 text-sm font-semibold shrink-0">
                <Star className="w-4 h-4 text-md-tertiary" />
                <span>TBD Score: <span className="font-mono tabular">{ratingVal}/100</span></span>
              </div>
              <input
                type="range"
                min={10}
                max={100}
                step={10}
                value={ratingVal}
                onChange={(e) => setRatingVal(parseInt(e.target.value, 10))}
                className="flex-1 accent-[var(--md-primary)]"
              />
              <SpringButton size="sm" variant="tonal" onClick={() => onRate(torrent.id, ratingVal)}>
                Save
              </SpringButton>
            </div>
          </div>

          {/* Collapsible MediaInfo */}
          {torrent.mediaInfo.length > 0 && (
            <div className="space-y-2">
              <h3 className="font-display-expressive text-lg font-bold">{copy.mediaInfo}</h3>
              <div className="rounded-[24px] bg-md-surface-container overflow-hidden divide-y divide-md-outline-variant/30">
                {torrent.mediaInfo.map((grp) => {
                  const open = expandedMedia === grp.title;
                  return (
                    <div key={grp.title}>
                      <button
                        type="button"
                        onClick={() => {
                          haptics.tick();
                          setExpandedMedia(open ? '' : grp.title);
                        }}
                        className="w-full px-5 py-3.5 flex items-center justify-between text-left cursor-pointer hover:bg-md-surface-high/60"
                      >
                        <span className="font-semibold text-sm">{grp.title}</span>
                        <ChevronDown
                          className={`w-4 h-4 transition-transform duration-300 ${open ? 'rotate-180' : ''}`}
                        />
                      </button>
                      {open && (
                        <div className="px-5 pb-4 space-y-1.5 text-sm">
                          {grp.entries.map((e) => (
                            <div key={e.label} className="flex justify-between gap-4">
                              <span className="text-md-on-surface-variant">{e.label}</span>
                              <span className="font-mono text-xs sm:text-sm text-right">{e.value}</span>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>
          )}

          {/* Screenshots */}
          {torrent.screenshots.length > 0 && (
            <div className="space-y-2">
              <h3 className="font-display-expressive text-lg font-bold">{copy.screenshots}</h3>
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                {torrent.screenshots.map((src, i) => (
                  <button
                    key={`${src}-${i}`}
                    type="button"
                    onClick={() => {
                      haptics.tick();
                      setLightboxImg(src);
                    }}
                    className="rounded-2xl overflow-hidden aspect-[16/9] cursor-pointer m3-card-press"
                  >
                    <img
                      src={src}
                      alt={`${torrent.title} screenshot ${i + 1}`}
                      referrerPolicy="no-referrer"
                      className="w-full h-full object-cover"
                    />
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Files */}
          <div className="space-y-2">
            <h3 className="font-display-expressive text-lg font-bold">
              {copy.files} ({torrent.files.length})
            </h3>
            <div className="rounded-[24px] bg-md-surface-container divide-y divide-md-outline-variant/30 overflow-hidden">
              {torrent.files.map((f) => (
                <div key={f.name} className="px-4 py-3 flex items-center justify-between gap-3 text-sm">
                  <span className="truncate font-mono text-xs sm:text-sm">{f.name}</span>
                  <span className="font-mono tabular text-xs text-md-on-surface-variant shrink-0">
                    {f.size}
                  </span>
                </div>
              ))}
            </div>
          </div>

          {/* Comments */}
          <div className="space-y-3">
            <h3 className="font-display-expressive text-lg font-bold">
              {copy.comments} ({comments.length})
            </h3>
            <BBCodeComposer
              value={commentText}
              onChange={setCommentText}
              placeholder="Share feedback on quality, sync, or seeding..."
              submitLabel="Post comment"
              cooldownSeconds={cooldown}
              onSubmit={() => {
                onPostComment(torrent.id, commentText.trim());
                setCommentText('');
                setCooldown(60);
              }}
            />
            {visibleComments.length > 0 ? (
              <div className="space-y-3 pt-1">
                {visibleComments.map((c) => (
                  <div key={c.id} className="rounded-[22px] bg-md-surface-container p-4 space-y-2">
                    <div className="flex items-center justify-between gap-2 text-xs">
                      <div className="flex items-center gap-1.5">
                        <span className="font-semibold text-md-on-surface text-sm">{c.author}</span>
                        <span className="text-md-on-surface-variant">· {c.rank} · {c.time}</span>
                      </div>
                      <span className="inline-flex items-center gap-1 text-md-on-surface-variant font-mono tabular">
                        <ThumbsUp className="w-3.5 h-3.5" /> {c.upvotes}
                      </span>
                    </div>
                    {c.quoteText && (
                      <div className="rounded-xl bg-md-surface-high/70 px-3 py-2 text-xs text-md-on-surface-variant">
                        <div className="font-semibold mb-0.5">{c.quoteAuthor} wrote:</div>
                        <div>{c.quoteText}</div>
                      </div>
                    )}
                    <p className="text-sm text-md-on-surface leading-relaxed">{c.text}</p>
                  </div>
                ))}
                {comments.length > 4 && !showAllComments && (
                  <SpringButton
                    variant="tonal"
                    size="sm"
                    onClick={() => setShowAllComments(true)}
                  >
                    Show more comments ({comments.length - 4})
                  </SpringButton>
                )}
              </div>
            ) : (
              <p className="text-sm text-md-on-surface-variant">
                No comments yet. Be the first to share a note.
              </p>
            )}
          </div>
        </div>
      </ExpressiveModal>

      {/* Gift Seedbonus Sub-Modal */}
      <ExpressiveModal
        open={giftOpen}
        onClose={() => setGiftOpen(false)}
        title="Gift Seedbonus"
        subtitle={`Transfer SB to ${torrent.uploader} (irreversible)`}
        maxWidth="max-w-md"
      >
        <div className="space-y-4">
          <p className="text-sm text-md-on-surface-variant">
            Your balance: <strong className="font-mono tabular text-md-on-surface">{profile.seedbonus.toLocaleString()} SB</strong>
          </p>
          <div className="grid grid-cols-5 gap-2">
            {GIFT_AMOUNTS.map((amt) => (
              <button
                key={amt}
                type="button"
                onClick={() => {
                  haptics.toggle();
                  setGiftAmount(amt);
                }}
                className={`m3-spring h-11 rounded-2xl active:rounded-full font-mono text-xs sm:text-sm font-bold cursor-pointer ${
                  giftAmount === amt
                    ? 'bg-md-tertiary text-md-on-tertiary'
                    : 'bg-md-surface-container text-md-on-surface'
                }`}
              >
                {amt}
              </button>
            ))}
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <SpringButton variant="text" onClick={() => setGiftOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton
              disabled={profile.seedbonus < giftAmount}
              onClick={() => {
                onGiftBonus(torrent.id, giftAmount);
                setGiftOpen(false);
              }}
            >
              Send {giftAmount} SB
            </SpringButton>
          </div>
        </div>
      </ExpressiveModal>

      {/* Reseed Request Sub-Modal */}
      <ExpressiveModal
        open={reseedOpen}
        onClose={() => setReseedOpen(false)}
        title="Request Reseed"
        subtitle={`Daily quota remaining: ${profile.reseedQuotaLeft}`}
        maxWidth="max-w-md"
      >
        <div className="space-y-4">
          <p className="text-sm text-md-on-surface-variant leading-relaxed">
            Base fee is <strong>300 SB</strong> (non-refundable). Optional bounty is refunded after 7 days if nobody reseeds.
          </p>
          <label className="block space-y-2 text-sm">
            <div className="flex justify-between">
              <span>Optional bounty</span>
              <span className="font-mono tabular font-bold">{reseedBounty} SB</span>
            </div>
            <input
              type="range"
              min={500}
              max={2000}
              step={250}
              value={reseedBounty}
              onChange={(e) => setReseedBounty(parseInt(e.target.value, 10))}
              className="w-full accent-[var(--md-primary)]"
            />
          </label>
          <div className="flex justify-between text-sm font-semibold pt-2 border-t border-md-outline-variant/40">
            <span>Total deducted</span>
            <span className="font-mono tabular">{(300 + reseedBounty).toLocaleString()} SB</span>
          </div>
          <div className="flex justify-end gap-2">
            <SpringButton variant="text" onClick={() => setReseedOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton
              disabled={profile.seedbonus < 300 + reseedBounty || profile.reseedQuotaLeft <= 0}
              onClick={() => {
                onReseed(torrent.id, reseedBounty);
                setReseedOpen(false);
              }}
            >
              Send request
            </SpringButton>
          </div>
        </div>
      </ExpressiveModal>

      {/* Report Sub-Modal */}
      <ExpressiveModal
        open={reportOpen}
        onClose={() => setReportOpen(false)}
        title="Report Torrent"
        maxWidth="max-w-md"
      >
        <div className="space-y-4">
          <select
            value={reportReason}
            onChange={(e) => setReportReason(e.target.value)}
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm"
          >
            {REPORT_REASONS.map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
          <textarea
            rows={3}
            value={reportNote}
            onChange={(e) => setReportNote(e.target.value)}
            placeholder="Add context or duplicate link..."
            className="w-full rounded-2xl bg-md-surface-container p-3.5 text-sm focus:outline-2 focus:outline-md-primary"
          />
          <div className="flex justify-end gap-2">
            <SpringButton variant="text" onClick={() => setReportOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton
              variant="danger"
              onClick={() => {
                onReport(torrent.id, reportReason, reportNote);
                setReportNote('');
                setReportOpen(false);
              }}
            >
              Submit report
            </SpringButton>
          </div>
        </div>
      </ExpressiveModal>

      {/* Screenshot Lightbox */}
      {lightboxImg && (
        <div
          className="fixed inset-0 z-[70] bg-black/90 flex items-center justify-center p-4 cursor-pointer"
          onClick={() => setLightboxImg(null)}
        >
          <img
            src={lightboxImg}
            alt="Full screenshot preview"
            referrerPolicy="no-referrer"
            className="max-w-full max-h-[90vh] rounded-2xl shadow-2xl object-contain"
          />
        </div>
      )}
    </>
  );
}
