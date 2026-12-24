export type NavTab = 'discover' | 'explore' | 'community' | 'vault' | 'settings';

export type PaletteId = 'cobalt' | 'botanical' | 'berry' | 'ochre';
export type ThemeMode = 'system' | 'light' | 'dark';
export type LanguageId = 'en' | 'bn';
export type TorrentCategory =
  | 'All'
  | 'Movies'
  | 'TV'
  | 'Games'
  | 'Music'
  | 'Anime'
  | 'E-books'
  | 'Tutorials';

export type HomeFilter =
  | 'All'
  | 'Staff Picks'
  | 'Top-rated'
  | 'Trending Weekly'
  | 'Trending Monthly';

export type SearchScope = 'torrents' | 'movies' | 'tv' | 'forums' | 'users' | 'faq';

export type MorphShapeKind =
  | 'softBurst'
  | 'cookie7'
  | 'scallop'
  | 'clover'
  | 'arch'
  | 'squircle'
  | 'diamond'
  | 'slanted'
  | 'pill';

export interface MediaRating {
  source: 'IMDb' | 'Rotten Tomatoes' | 'Metacritic' | 'TMDb' | 'TBD Users';
  value: string;
  url?: string;
}

export interface TorrentFile {
  name: string;
  size: string;
}

export interface MediaInfoGroup {
  title: string;
  entries: { label: string; value: string }[];
}

export interface CommentItem {
  id: string;
  author: string;
  rank: string;
  time: string;
  text: string;
  quoteAuthor?: string;
  quoteText?: string;
  upvotes: number;
}

export interface TorrentItem {
  id: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  subCategory: string;
  year: number;
  size: string;
  sizeBytes: number;
  seeders: number;
  leechers: number;
  completed: number;
  uploadedAt: string;
  uploader: string;
  uploaderRank: string;
  uploaderRep: number;
  freeleech: boolean;
  internal: boolean;
  featured?: boolean;
  staffPick?: boolean;
  trendingScore: number;
  rating: number; // 0-10 scale
  resolution?: string;
  audio?: string;
  subtitles?: string[];
  codec?: string;
  runtime?: string;
  image?: string; // Generated asset URL when available
  shape?: MorphShapeKind;
  accentHue?: 'primary' | 'secondary' | 'tertiary';
  plot: string;
  description: string;
  director?: string;
  writer?: string;
  cast?: string[];
  language?: string;
  genres: string[];
  ratings: MediaRating[];
  mediaInfo: MediaInfoGroup[];
  files: TorrentFile[];
  screenshots: string[];
  comments: CommentItem[];
  reseedBountyEligible?: boolean;
  seedbonusGifted: number;
  views: number;
}

export interface ExclusiveItem {
  id: string;
  torrentId: string;
  title: string;
  subtitle: string;
  category: Exclude<TorrentCategory, 'All'>;
  size: string;
  seeders: number;
  leechers: number;
  completed: number;
  rating: string;
  image: string;
  freeleech: boolean;
  internal: boolean;
  badgeText: string;
}

export interface FeaturedArchiveItem {
  id: string;
  torrentId: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  size: string;
  seeders: number;
  completed: number;
  dateRange: string;
  isCurrent: boolean;
  image?: string;
  shape: MorphShapeKind;
  accentHue: 'primary' | 'secondary' | 'tertiary';
}

export interface MediaCatalogItem {
  id: string;
  kind: 'movie' | 'tv';
  title: string;
  year: number;
  genres: string[];
  language: string;
  network?: string;
  imdb: number;
  tbdRating: number;
  seasons?: number;
  status: string;
  runtime: string;
  plot: string;
  director: string;
  cast: string[];
  image?: string;
  shape: MorphShapeKind;
  accentHue: 'primary' | 'secondary' | 'tertiary';
  module: 'new' | 'trending' | 'top';
  relatedTorrentIds: string[];
}

export interface Watchlist {
  id: string;
  name: string;
  type: 'movie' | 'series';
  privacy: 'private' | 'public';
  itemIds: string[];
  updatedAt: string;
}

export interface ForumPost {
  id: string;
  author: string;
  rank: string;
  time: string;
  text: string;
  quoteAuthor?: string;
  quoteText?: string;
  upvotes: number;
  isOp?: boolean;
}

export interface ForumTopic {
  id: string;
  sectionId: string;
  sectionName: string;
  groupName: string;
  title: string;
  author: string;
  replies: number;
  views: number;
  lastPostAt: string;
  pinned?: boolean;
  followed?: boolean;
  bookmarked?: boolean;
  posts: ForumPost[];
}

export interface ForumSection {
  id: string;
  name: string;
  group: string;
  description: string;
  topicCount: number;
  lastTopicTitle: string;
}

export interface RequestItem {
  id: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  requester: string;
  isMine?: boolean;
  bountyGb: number;
  votes: number;
  details: string;
  expiresIn: string;
  filled?: boolean;
  fillUrl?: string;
  createdAt: string;
}

export interface MailMessage {
  id: string;
  sender: string;
  time: string;
  body: string;
  isMine: boolean;
}

export interface MailThread {
  id: string;
  subject: string;
  participant: string;
  rank: string;
  unread: boolean;
  updatedAt: string;
  messages: MailMessage[];
}

export interface ActivityTorrent {
  id: string;
  torrentId: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  mode: 'seeding' | 'leeching';
  size: string;
  uploaded: string;
  downloaded: string;
  ratio: number;
  seedTime: string;
  speed: string;
}

export interface HnrItem {
  id: string;
  torrentId: string;
  title: string;
  size: string;
  seedRemaining: string;
  deadline: string;
  zapCostSb: number;
}

export interface SeedbonusShopItem {
  id: string;
  title: string;
  description: string;
  costSb: number;
  category: 'Upload' | 'Token' | 'Coupon' | 'Invite';
  confirmNote: string;
  available: boolean;
}

export interface BonusHistoryItem {
  id: string;
  label: string;
  delta: number;
  time: string;
}

export interface NotificationItem {
  id: string;
  title: string;
  body: string;
  time: string;
  kind: 'torrent' | 'forum' | 'mail' | 'bonus' | 'hnr';
  unread: boolean;
  targetTab?: NavTab;
}

export interface SavedTorrent {
  id: string;
  torrentId: string;
  title: string;
  size: string;
  savedAt: string;
  category: Exclude<TorrentCategory, 'All'>;
}

export interface DownloadHistoryItem {
  id: string;
  torrentId: string;
  title: string;
  category: Exclude<TorrentCategory, 'All'>;
  size: string;
  downloadedAt: string;
  seeded: boolean;
}

export interface UserResult {
  id: string;
  username: string;
  rank: string;
  ratio: string;
  uploads: number;
  joined: string;
}

export interface ReferenceDoc {
  id: string;
  kind: 'rules' | 'classes' | 'teams' | 'faq';
  title: string;
  summary: string;
  sections: { heading: string; content: string }[];
}

export interface UserProfile {
  id: string;
  username: string;
  rank: string;
  avatar: string;
  uploaded: string;
  downloaded: string;
  ratio: number;
  seedbonus: number;
  hourlyRate: number;
  seedToGoCoupons: number;
  flTokens: number;
  reputation: number;
  joined: string;
  trackerOnline: boolean;
  reseedQuotaLeft: number;
}

export interface AppSettings {
  theme: ThemeMode;
  palette: PaletteId;
  amoled: boolean;
  fontScale: number; // 0.85 to 1.25
  language: LanguageId;
  startTab: Exclude<NavTab, 'settings'>;
  defaultSearchScope: SearchScope;
  dataSaver: boolean;
  hapticsEnabled: boolean;
  soundEnabled: boolean;
  appLockEnabled: boolean;
  updateRepo: string;
  autoCheckUpdates: boolean;
  includePrereleases: boolean;
}

export interface ReleaseAsset {
  name: string;
  size: number;
  downloadUrl: string;
  contentType?: string;
}

export interface GitHubRelease {
  tagName: string;
  version: string;
  title: string;
  notes: string;
  publishedAt: string;
  htmlUrl: string;
  prerelease: boolean;
  isSigned: boolean;
  isPreview?: boolean;
  assets: ReleaseAsset[];
}

export type UpdateStatus =
  | 'idle'
  | 'checking'
  | 'up_to_date'
  | 'available'
  | 'error';

export type InstallStage =
  | 'connecting'
  | 'downloading'
  | 'verifying'
  | 'installing'
  | 'complete';

