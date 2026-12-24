import React from 'react';
import {
  ArrowLeft,
  Bell,
  BellOff,
  Bookmark,
  BookmarkCheck,
  CheckCircle2,
  Mail,
  MessageSquare,
  Plus,
  Quote,
  Send,
  ThumbsUp,
  Trash2,
} from 'lucide-react';
import { FORUM_SECTIONS, USER_DIRECTORY } from '../data/seedData';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import type {
  AppSettings,
  ForumTopic,
  MailThread,
  RequestItem,
  TorrentCategory,
} from '../types/tbd';
import {
  BBCodeComposer,
  ConnectedButtonGroup,
  ExpressiveModal,
  SpringButton,
} from './expressive/ExpressiveControls';
import { ExpressiveAvatar } from './expressive/MaterialShapes';

type CommunityTab = 'forums' | 'requests' | 'mailbox';

export function CommunityView({
  topics,
  activeTopicId,
  requests,
  mailThreads,
  votedRequestIds,
  upvotedPostIds,
  settings,
  onSelectTopic,
  onToggleTopicFollow,
  onToggleTopicBookmark,
  onUpvotePost,
  onReplyTopic,
  onCreateTopic,
  onVoteRequest,
  onCreateRequest,
  onFillRequest,
  onDeleteRequest,
  onSendMailReply,
  onComposeMail,
  onMarkThreadRead,
  onDeleteThread,
}: {
  topics: ForumTopic[];
  activeTopicId: string | null;
  requests: RequestItem[];
  mailThreads: MailThread[];
  votedRequestIds: string[];
  upvotedPostIds: string[];
  settings: AppSettings;
  onSelectTopic: (id: string | null) => void;
  onToggleTopicFollow: (id: string) => void;
  onToggleTopicBookmark: (id: string) => void;
  onUpvotePost: (topicId: string, postId: string) => void;
  onReplyTopic: (topicId: string, text: string, quote?: { author: string; text: string }) => void;
  onCreateTopic: (sectionId: string, title: string, body: string) => void;
  onVoteRequest: (id: string) => void;
  onCreateRequest: (
    title: string,
    category: Exclude<TorrentCategory, 'All'>,
    details: string,
    bountyGb: number
  ) => void;
  onFillRequest: (id: string, url: string) => void;
  onDeleteRequest: (id: string) => void;
  onSendMailReply: (threadId: string, body: string) => void;
  onComposeMail: (to: string, subject: string, body: string) => void;
  onMarkThreadRead: (threadId: string) => void;
  onDeleteThread: (threadId: string) => void;
}) {
  const copy = useCopy(settings.language);
  const [tab, setTab] = React.useState<CommunityTab>('forums');
  const [replyText, setReplyText] = React.useState('');
  const [quoteTarget, setQuoteTarget] = React.useState<{ author: string; text: string } | null>(null);
  const [newTopicOpen, setNewTopicOpen] = React.useState(false);
  const [newTopicTitle, setNewTopicTitle] = React.useState('');
  const [newTopicSection, setNewTopicSection] = React.useState(FORUM_SECTIONS[0].id);
  const [newTopicBody, setNewTopicBody] = React.useState('');

  const [newReqOpen, setNewReqOpen] = React.useState(false);
  const [reqTitle, setReqTitle] = React.useState('');
  const [reqCat, setReqCat] = React.useState<Exclude<TorrentCategory, 'All'>>('Movies');
  const [reqBounty, setReqBounty] = React.useState(10);
  const [reqDetails, setReqDetails] = React.useState('');
  const [fillTargetId, setFillTargetId] = React.useState<string | null>(null);
  const [fillUrl, setFillUrl] = React.useState('');

  const [selectedThreadId, setSelectedThreadId] = React.useState<string | null>(
    mailThreads[0]?.id ?? null
  );
  const [mailReply, setMailReply] = React.useState('');
  const [composeOpen, setComposeOpen] = React.useState(false);
  const [mailTo, setMailTo] = React.useState('');
  const [mailSubject, setMailSubject] = React.useState('');
  const [mailBody, setMailBody] = React.useState('');

  React.useEffect(() => {
    if (activeTopicId) setTab('forums');
  }, [activeTopicId]);

  const activeTopic = topics.find((t) => t.id === activeTopicId) || null;
  const unreadMail = mailThreads.filter((m) => m.unread).length;
  const activeThread = mailThreads.find((m) => m.id === selectedThreadId) || mailThreads[0] || null;
  const validReceiver = USER_DIRECTORY.some(
    (u) => u.username.toLowerCase() === mailTo.trim().toLowerCase()
  );

  return (
    <div className="space-y-6 pb-8 m3-screen-enter">
      {/* Header */}
      <div className="flex items-end justify-between gap-4 flex-wrap">
        <div>
          <h1 className="font-display-expressive text-3xl sm:text-4xl font-bold tracking-tight">
            {copy.navCommunity}
          </h1>
          <p className="text-sm text-md-on-surface-variant mt-1">
            Forums, bounty requests, and private mailbox in one calm space
          </p>
        </div>
        <SpringButton
          size="sm"
          onClick={() => {
            if (tab === 'forums') setNewTopicOpen(true);
            else if (tab === 'requests') setNewReqOpen(true);
            else setComposeOpen(true);
          }}
        >
          <Plus className="w-4 h-4" />
          <span>
            {tab === 'forums'
              ? copy.newTopic
              : tab === 'requests'
                ? copy.newRequest
                : copy.newMessage}
          </span>
        </SpringButton>
      </div>

      {/* Connected Hub Switcher */}
      <ConnectedButtonGroup
        size="md"
        value={tab}
        onChange={(next) => {
          setTab(next);
          if (next !== 'forums') onSelectTopic(null);
        }}
        options={[
          { value: 'forums', label: copy.forums, icon: <MessageSquare className="w-4 h-4" /> },
          { value: 'requests', label: copy.requests, badge: requests.filter((r) => !r.filled).length },
          { value: 'mailbox', label: copy.mailbox, icon: <Mail className="w-4 h-4" />, badge: unreadMail },
        ]}
      />

      {/* FORUMS */}
      {tab === 'forums' && !activeTopic && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
          <div className="lg:col-span-8 space-y-3">
            <h2 className="font-display-expressive text-xl font-bold">Latest Discussions</h2>
            <div className="rounded-[28px] bg-md-surface-lowest divide-y divide-md-outline-variant/30 overflow-hidden">
              {topics.map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => {
                    haptics.tick();
                    onSelectTopic(t.id);
                  }}
                  className="w-full p-5 text-left hover:bg-md-surface-low transition-colors cursor-pointer space-y-1.5"
                >
                  <div className="flex items-center gap-2 text-xs text-md-on-surface-variant flex-wrap">
                    <span className="font-semibold text-md-primary">{t.sectionName}</span>
                    {t.pinned && (
                      <>
                        <span aria-hidden="true">·</span>
                        <span className="text-md-tertiary font-semibold">Pinned</span>
                      </>
                    )}
                    <span aria-hidden="true">·</span>
                    <span>{t.lastPostAt}</span>
                  </div>
                  <h3 className="font-display-expressive text-base sm:text-lg font-bold leading-snug">
                    {t.title}
                  </h3>
                  <div className="text-xs text-md-on-surface-variant tabular">
                    Started by {t.author} · {t.replies} replies · {t.views} views
                  </div>
                </button>
              ))}
            </div>
          </div>

          <div className="lg:col-span-4 space-y-3">
            <h2 className="font-display-expressive text-xl font-bold">Forum Sections</h2>
            <div className="space-y-3">
              {FORUM_SECTIONS.map((sec) => (
                <div
                  key={sec.id}
                  className="rounded-[24px] bg-md-surface-container p-4 space-y-1"
                >
                  <div className="text-xs text-md-on-surface-variant">{sec.group}</div>
                  <div className="font-display-expressive font-bold text-base">{sec.name}</div>
                  <p className="text-xs text-md-on-surface-variant leading-relaxed">
                    {sec.description}
                  </p>
                  <div className="text-xs font-mono tabular text-md-primary pt-1">
                    {sec.topicCount} topics
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* FORUM TOPIC VIEWER */}
      {tab === 'forums' && activeTopic && (
        <div className="space-y-5 m3-screen-enter">
          <div className="flex items-center justify-between gap-3 flex-wrap">
            <SpringButton
              variant="tonal"
              size="sm"
              onClick={() => {
                onSelectTopic(null);
                setQuoteTarget(null);
              }}
            >
              <ArrowLeft className="w-4 h-4" />
              <span>All topics</span>
            </SpringButton>
            <div className="flex items-center gap-2">
              <SpringButton
                variant={activeTopic.followed ? 'filled' : 'outlined'}
                size="sm"
                onClick={() => onToggleTopicFollow(activeTopic.id)}
              >
                {activeTopic.followed ? (
                  <Bell className="w-4 h-4" />
                ) : (
                  <BellOff className="w-4 h-4" />
                )}
                <span>{activeTopic.followed ? 'Following' : 'Follow'}</span>
              </SpringButton>
              <SpringButton
                variant={activeTopic.bookmarked ? 'filled' : 'outlined'}
                size="sm"
                onClick={() => onToggleTopicBookmark(activeTopic.id)}
              >
                {activeTopic.bookmarked ? (
                  <BookmarkCheck className="w-4 h-4" />
                ) : (
                  <Bookmark className="w-4 h-4" />
                )}
                <span>{activeTopic.bookmarked ? 'Saved' : 'Save'}</span>
              </SpringButton>
            </div>
          </div>

          <div className="rounded-[28px] bg-md-surface-lowest p-5 sm:p-7 space-y-2">
            <div className="text-xs text-md-primary font-semibold">
              {activeTopic.groupName} · {activeTopic.sectionName}
            </div>
            <h2 className="font-display-expressive text-2xl sm:text-3xl font-bold leading-snug">
              {activeTopic.title}
            </h2>
          </div>

          <div className="space-y-3">
            {activeTopic.posts.map((post) => {
              const upvoted = upvotedPostIds.includes(post.id);
              return (
                <article
                  key={post.id}
                  className="rounded-[26px] bg-md-surface-lowest p-5 space-y-3"
                >
                  <div className="flex items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                      <ExpressiveAvatar alt={post.author} size="sm" shape={post.isOp ? 'softBurst' : 'squircle'} />
                      <div>
                        <div className="font-semibold text-sm flex items-center gap-1.5">
                          <span>{post.author}</span>
                          {post.isOp && <span className="text-xs text-md-primary">OP</span>}
                        </div>
                        <div className="text-xs text-md-on-surface-variant">
                          {post.rank} · {post.time}
                        </div>
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <button
                        type="button"
                        disabled={upvoted}
                        onClick={() => {
                          haptics.confirm();
                          onUpvotePost(activeTopic.id, post.id);
                        }}
                        className={`m3-spring h-8 px-3 rounded-full text-xs font-mono tabular font-semibold inline-flex items-center gap-1 cursor-pointer disabled:cursor-default ${
                          upvoted
                            ? 'bg-md-primary-container text-md-primary'
                            : 'bg-md-surface-container text-md-on-surface-variant hover:bg-md-surface-high'
                        }`}
                      >
                        <ThumbsUp className="w-3.5 h-3.5" />
                        {post.upvotes}
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          haptics.tick();
                          setQuoteTarget({ author: post.author, text: post.text });
                        }}
                        aria-label="Quote post"
                        className="m3-spring w-8 h-8 rounded-full bg-md-surface-container hover:bg-md-surface-high flex items-center justify-center cursor-pointer"
                      >
                        <Quote className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>

                  {post.quoteText && (
                    <div className="rounded-2xl bg-md-surface-container px-4 py-3 text-xs sm:text-sm text-md-on-surface-variant">
                      <div className="font-semibold text-md-on-surface mb-1">
                        {post.quoteAuthor} wrote:
                      </div>
                      <p className="leading-relaxed">{post.quoteText}</p>
                    </div>
                  )}

                  <p className="text-sm sm:text-base leading-relaxed whitespace-pre-wrap">
                    {post.text}
                  </p>
                </article>
              );
            })}
          </div>

          <div className="space-y-2">
            {quoteTarget && (
              <div className="rounded-2xl bg-md-secondary-container text-md-on-secondary-container px-4 py-2.5 flex items-center justify-between gap-2 text-xs">
                <span className="truncate">
                  Quoting <strong>{quoteTarget.author}</strong>: {quoteTarget.text}
                </span>
                <button
                  type="button"
                  onClick={() => setQuoteTarget(null)}
                  className="font-semibold underline shrink-0 cursor-pointer"
                >
                  Clear
                </button>
              </div>
            )}
            <BBCodeComposer
              value={replyText}
              onChange={setReplyText}
              placeholder="Write a helpful reply..."
              submitLabel="Post reply"
              onSubmit={() => {
                onReplyTopic(activeTopic.id, replyText.trim(), quoteTarget || undefined);
                setReplyText('');
                setQuoteTarget(null);
              }}
            />
          </div>
        </div>
      )}

      {/* REQUESTS */}
      {tab === 'requests' && (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {requests.map((req) => {
            const voted = votedRequestIds.includes(req.id);
            return (
              <article
                key={req.id}
                className="rounded-[28px] bg-md-surface-lowest p-5 flex flex-col gap-3"
              >
                <div className="flex items-start justify-between gap-3">
                  <div className="text-xs text-md-on-surface-variant">
                    <span className="font-semibold text-md-primary">{req.category}</span> · {req.expiresIn} · by {req.requester}
                  </div>
                  <div className="font-mono tabular text-xs font-bold px-2.5 py-1 rounded-full bg-md-tertiary-container text-md-on-tertiary-container shrink-0">
                    {req.bountyGb} GB bounty
                  </div>
                </div>
                <h3 className="font-display-expressive text-lg font-bold leading-snug">
                  {req.title}
                </h3>
                <p className="text-sm text-md-on-surface-variant leading-relaxed">
                  {req.details}
                </p>
                {req.filled && (
                  <div className="inline-flex items-center gap-1.5 text-xs font-semibold text-md-success">
                    <CheckCircle2 className="w-4 h-4" /> Filled
                  </div>
                )}
                <div className="mt-auto pt-3 border-t border-md-outline-variant/30 flex items-center justify-between gap-2 flex-wrap">
                  <div className="flex items-center gap-2">
                    <SpringButton
                      size="sm"
                      variant={voted ? 'filled' : 'tonal'}
                      disabled={voted || req.filled}
                      onClick={() => onVoteRequest(req.id)}
                    >
                      <ThumbsUp className="w-3.5 h-3.5" />
                      <span className="tabular">{voted ? 'Voted' : `Vote (${req.votes})`}</span>
                    </SpringButton>
                    {!req.filled && (
                      <SpringButton
                        size="sm"
                        variant="outlined"
                        onClick={() => {
                          setFillTargetId(req.id);
                          setFillUrl('');
                        }}
                      >
                        Fill
                      </SpringButton>
                    )}
                  </div>
                  {req.isMine && (
                    <button
                      type="button"
                      aria-label="Delete request"
                      onClick={() => {
                        haptics.reject();
                        onDeleteRequest(req.id);
                      }}
                      className="m3-spring w-9 h-9 rounded-full hover:bg-md-error-container text-md-error flex items-center justify-center cursor-pointer"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}

      {/* MAILBOX */}
      {tab === 'mailbox' && (
        <div className="grid grid-cols-1 lg:grid-cols-12 gap-5 items-stretch">
          <div className="lg:col-span-4 rounded-[28px] bg-md-surface-lowest overflow-hidden divide-y divide-md-outline-variant/30">
            {mailThreads.length === 0 ? (
              <div className="p-6 text-sm text-md-on-surface-variant text-center">
                Inbox is empty.
              </div>
            ) : (
              mailThreads.map((th) => {
                const selected = activeThread?.id === th.id;
                return (
                  <button
                    key={th.id}
                    type="button"
                    onClick={() => {
                      haptics.tick();
                      setSelectedThreadId(th.id);
                      onMarkThreadRead(th.id);
                    }}
                    className={`w-full p-4 text-left transition-colors cursor-pointer space-y-1 ${
                      selected ? 'bg-md-primary-container/60' : 'hover:bg-md-surface-low'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2 text-xs">
                      <span className="font-semibold text-md-on-surface">
                        {th.participant} {th.unread && '· New'}
                      </span>
                      <span className="text-md-on-surface-variant">{th.updatedAt}</span>
                    </div>
                    <div className="font-display-expressive font-bold text-sm truncate">
                      {th.subject}
                    </div>
                  </button>
                );
              })
            )}
          </div>

          <div className="lg:col-span-8 rounded-[28px] bg-md-surface-lowest p-5 sm:p-6 flex flex-col gap-4">
            {activeThread ? (
              <>
                <div className="flex items-start justify-between gap-4 border-b border-md-outline-variant/40 pb-3">
                  <div>
                    <h3 className="font-display-expressive text-xl font-bold">
                      {activeThread.subject}
                    </h3>
                    <div className="text-xs text-md-on-surface-variant">
                      With {activeThread.participant} · {activeThread.rank}
                    </div>
                  </div>
                  <button
                    type="button"
                    aria-label="Delete thread"
                    onClick={() => {
                      haptics.reject();
                      onDeleteThread(activeThread.id);
                      setSelectedThreadId(null);
                    }}
                    className="m3-spring w-9 h-9 rounded-full hover:bg-md-error-container text-md-error flex items-center justify-center cursor-pointer"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>

                <div className="flex-1 space-y-3 min-h-[160px]">
                  {activeThread.messages.map((m) => (
                    <div
                      key={m.id}
                      className={`max-w-[85%] rounded-[22px] p-4 text-sm leading-relaxed ${
                        m.isMine
                          ? 'ml-auto bg-md-primary text-md-on-primary rounded-br-md'
                          : 'bg-md-surface-container text-md-on-surface rounded-bl-md'
                      }`}
                    >
                      <p>{m.body}</p>
                      <div className={`text-[11px] mt-1.5 opacity-70`}>{m.time}</div>
                    </div>
                  ))}
                </div>

                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    if (!mailReply.trim()) return;
                    haptics.confirm();
                    onSendMailReply(activeThread.id, mailReply.trim());
                    setMailReply('');
                  }}
                  className="flex items-center gap-2 pt-2"
                >
                  <input
                    type="text"
                    value={mailReply}
                    onChange={(e) => setMailReply(e.target.value)}
                    placeholder="Write a reply..."
                    className="flex-1 h-11 px-4 rounded-full bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
                  />
                  <SpringButton type="submit" size="md" disabled={!mailReply.trim()}>
                    <Send className="w-4 h-4" />
                    <span className="hidden sm:inline">Send</span>
                  </SpringButton>
                </form>
              </>
            ) : (
              <div className="flex-1 flex items-center justify-center text-sm text-md-on-surface-variant py-16">
                Select a conversation or compose a new message.
              </div>
            )}
          </div>
        </div>
      )}

      {/* New Forum Topic Modal */}
      <ExpressiveModal
        open={newTopicOpen}
        onClose={() => setNewTopicOpen(false)}
        title={copy.newTopic}
      >
        <div className="space-y-4">
          <select
            value={newTopicSection}
            onChange={(e) => setNewTopicSection(e.target.value)}
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm"
          >
            {FORUM_SECTIONS.map((s) => (
              <option key={s.id} value={s.id}>
                {s.group} — {s.name}
              </option>
            ))}
          </select>
          <input
            type="text"
            value={newTopicTitle}
            onChange={(e) => setNewTopicTitle(e.target.value)}
            placeholder="Topic headline"
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
          />
          <BBCodeComposer
            value={newTopicBody}
            onChange={setNewTopicBody}
            placeholder="Start the discussion..."
            submitLabel="Publish topic"
            disabled={!newTopicTitle.trim()}
            onSubmit={() => {
              onCreateTopic(newTopicSection, newTopicTitle.trim(), newTopicBody.trim());
              setNewTopicTitle('');
              setNewTopicBody('');
              setNewTopicOpen(false);
            }}
          />
        </div>
      </ExpressiveModal>

      {/* New Request Modal */}
      <ExpressiveModal
        open={newReqOpen}
        onClose={() => setNewReqOpen(false)}
        title={copy.newRequest}
        maxWidth="max-w-lg"
      >
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!reqTitle.trim()) return;
            onCreateRequest(reqTitle.trim(), reqCat, reqDetails.trim() || 'Clean release requested.', reqBounty);
            setReqTitle('');
            setReqDetails('');
            setNewReqOpen(false);
          }}
          className="space-y-4"
        >
          <input
            type="text"
            value={reqTitle}
            onChange={(e) => setReqTitle(e.target.value)}
            placeholder="Release name, year, preferred quality..."
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
          />
          <select
            value={reqCat}
            onChange={(e) => setReqCat(e.target.value as Exclude<TorrentCategory, 'All'>)}
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm"
          >
            {(['Movies', 'TV', 'Games', 'Music', 'Anime', 'E-books', 'Tutorials'] as const).map((c) => (
              <option key={c} value={c}>
                {c}
              </option>
            ))}
          </select>
          <label className="block space-y-1.5 text-sm">
            <div className="flex justify-between">
              <span>Upload bounty</span>
              <span className="font-mono tabular font-bold">{reqBounty} GB</span>
            </div>
            <input
              type="range"
              min={0}
              max={50}
              step={5}
              value={reqBounty}
              onChange={(e) => setReqBounty(parseInt(e.target.value, 10))}
              className="w-full accent-[var(--md-primary)]"
            />
          </label>
          <textarea
            rows={3}
            value={reqDetails}
            onChange={(e) => setReqDetails(e.target.value)}
            placeholder="Preferred subtitles, audio, or source notes..."
            className="w-full rounded-2xl bg-md-surface-container p-3.5 text-sm focus:outline-2 focus:outline-md-primary"
          />
          <div className="flex justify-end gap-2">
            <SpringButton variant="text" onClick={() => setNewReqOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton type="submit" disabled={!reqTitle.trim()}>
              Post request
            </SpringButton>
          </div>
        </form>
      </ExpressiveModal>

      {/* Fill Request Modal */}
      <ExpressiveModal
        open={Boolean(fillTargetId)}
        onClose={() => setFillTargetId(null)}
        title="Fill Request"
        maxWidth="max-w-md"
      >
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!fillTargetId || !fillUrl.trim()) return;
            onFillRequest(fillTargetId, fillUrl.trim());
            setFillTargetId(null);
          }}
          className="space-y-4"
        >
          <input
            type="url"
            value={fillUrl}
            onChange={(e) => setFillUrl(e.target.value)}
            placeholder="https://www.torrentbd.net/torrents-details.php?id=..."
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
          />
          <div className="flex justify-end gap-2">
            <SpringButton variant="text" onClick={() => setFillTargetId(null)}>
              Cancel
            </SpringButton>
            <SpringButton type="submit" disabled={!fillUrl.trim()}>
              Submit fill
            </SpringButton>
          </div>
        </form>
      </ExpressiveModal>

      {/* Compose Mail Modal */}
      <ExpressiveModal
        open={composeOpen}
        onClose={() => setComposeOpen(false)}
        title="New Private Message"
        maxWidth="max-w-md"
      >
        <form
          onSubmit={(e) => {
            e.preventDefault();
            if (!mailTo.trim() || !mailSubject.trim() || !mailBody.trim()) return;
            onComposeMail(mailTo.trim(), mailSubject.trim(), mailBody.trim());
            setMailTo('');
            setMailSubject('');
            setMailBody('');
            setComposeOpen(false);
          }}
          className="space-y-4"
        >
          <div className="space-y-1">
            <input
              type="text"
              value={mailTo}
              onChange={(e) => setMailTo(e.target.value)}
              placeholder="Recipient username (e.g. sakura_bd)"
              className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
            />
            {mailTo.trim() && (
              <div className="text-xs px-1 text-md-on-surface-variant">
                {validReceiver ? 'Member verified' : 'Will check recipient on send'}
              </div>
            )}
          </div>
          <input
            type="text"
            value={mailSubject}
            onChange={(e) => setMailSubject(e.target.value)}
            placeholder="Subject"
            className="w-full h-11 px-4 rounded-2xl bg-md-surface-container text-sm focus:outline-2 focus:outline-md-primary"
          />
          <textarea
            rows={4}
            value={mailBody}
            onChange={(e) => setMailBody(e.target.value)}
            placeholder="Write your message..."
            className="w-full rounded-2xl bg-md-surface-container p-3.5 text-sm focus:outline-2 focus:outline-md-primary"
          />
          <div className="flex justify-end gap-2">
            <SpringButton variant="text" onClick={() => setComposeOpen(false)}>
              Cancel
            </SpringButton>
            <SpringButton type="submit" disabled={!mailTo.trim() || !mailSubject.trim() || !mailBody.trim()}>
              Send PM
            </SpringButton>
          </div>
        </form>
      </ExpressiveModal>
    </div>
  );
}
