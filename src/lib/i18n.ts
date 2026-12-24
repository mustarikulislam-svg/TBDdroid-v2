import type { LanguageId } from '../types/tbd';

type CopyDict = {
  brand: string;
  navDiscover: string;
  navExplore: string;
  navCommunity: string;
  navVault: string;
  navSettings: string;
  exclusivesTitle: string;
  exclusivesSub: string;
  featuredArchive: string;
  browseTorrents: string;
  quickPulse: string;
  ratio: string;
  seedbonus: string;
  swarm: string;
  hnrShield: string;
  searchPlaceholder: string;
  forums: string;
  requests: string;
  mailbox: string;
  settingsTitle: string;
  appearance: string;
  theme: string;
  palette: string;
  amoled: string;
  textSize: string;
  language: string;
  behaviour: string;
  haptics: string;
  soundFeedback: string;
  dataSaver: string;
  appLock: string;
  privacyTitle: string;
  privacyBody: string;
  downloadTorrent: string;
  bookmarked: string;
  bookmark: string;
  thankUploader: string;
  addRep: string;
  giftBonus: string;
  requestReseed: string;
  report: string;
  comments: string;
  files: string;
  mediaInfo: string;
  screenshots: string;
  freeleech: string;
  internal: string;
  activeOnly: string;
  allCleared: string;
  newRequest: string;
  newTopic: string;
  newMessage: string;
  clearCache: string;
  notifications: string;
  updatesTitle: string;
  updatesDesc: string;
  checkUpdates: string;
  checkingUpdates: string;
  installUpdate: string;
  openApp: string;
  upToDate: string;
};

const EN: CopyDict = {
  brand: 'TBD Flow',
  navDiscover: 'Discover',
  navExplore: 'Explore',
  navCommunity: 'Community',
  navVault: 'Vault',
  navSettings: 'Settings',
  exclusivesTitle: 'Exclusives',
  exclusivesSub: 'Hand-picked TorrentBD releases',
  featuredArchive: 'Featured Archive',
  browseTorrents: 'Browse Feed',
  quickPulse: 'Account Pulse',
  ratio: 'Ratio',
  seedbonus: 'Seedbonus',
  swarm: 'Active Swarm',
  hnrShield: 'H&R Shield',
  searchPlaceholder: 'Search torrents, movies, TV, forums, users...',
  forums: 'Forums',
  requests: 'Requests',
  mailbox: 'Mailbox',
  settingsTitle: 'Settings',
  appearance: 'Appearance',
  theme: 'Theme',
  palette: 'Expressive Palette',
  amoled: 'AMOLED Pure Black',
  textSize: 'Text Size',
  language: 'Language',
  behaviour: 'Behaviour & Feedback',
  haptics: 'Haptic Feedback',
  soundFeedback: 'Tactile Micro-Clicks',
  dataSaver: 'Data Saver',
  appLock: 'App Lock Preview',
  privacyTitle: 'Keep your torrents private',
  privacyBody: 'Every .torrent file carries your personal passkey. Never share downloaded torrent files publicly.',
  downloadTorrent: 'Download .torrent',
  bookmarked: 'Bookmarked',
  bookmark: 'Bookmark',
  thankUploader: 'Thank',
  addRep: 'Add Rep',
  giftBonus: 'Gift SB',
  requestReseed: 'Reseed',
  report: 'Report',
  comments: 'Comments',
  files: 'Files',
  mediaInfo: 'MediaInfo',
  screenshots: 'Screenshots',
  freeleech: 'Freeleech',
  internal: 'Internal',
  activeOnly: 'Active',
  allCleared: 'Zero active warnings',
  newRequest: 'New Request',
  newTopic: 'New Topic',
  newMessage: 'Compose',
  clearCache: 'Clear Local Cache',
  notifications: 'Notifications',
  updatesTitle: 'Updates & Releases',
  updatesDesc: 'Checks signed GitHub releases and installs with a guided update screen.',
  checkUpdates: 'Check for updates',
  checkingUpdates: 'Checking…',
  installUpdate: 'Install update',
  openApp: 'Open app',
  upToDate: 'You are up to date',
};

const BN: CopyDict = {
  brand: 'TBD Flow',
  navDiscover: 'ডিসকভার',
  navExplore: 'এক্সপ্লোর',
  navCommunity: 'কমিউনিটি',
  navVault: 'ভল্ট',
  navSettings: 'সেটিংস',
  exclusivesTitle: 'এক্সক্লুসিভ',
  exclusivesSub: 'বাছাইকৃত টরেন্টবিডি রিলিজ',
  featuredArchive: 'ফিচার্ড আর্কাইভ',
  browseTorrents: 'টরেন্ট ফিড',
  quickPulse: 'অ্যাকাউন্ট পালস',
  ratio: 'রেশিও',
  seedbonus: 'সিডবোনাস',
  swarm: 'সক্রিয় সোয়ার্ম',
  hnrShield: 'এইচঅ্যান্ডআর',
  searchPlaceholder: 'টরেন্ট, মুভি, টিভি, ফোরাম বা সদস্য খুঁজুন...',
  forums: 'ফোরাম',
  requests: 'রিকোয়েস্ট',
  mailbox: 'মেইলবক্স',
  settingsTitle: 'সেটিংস',
  appearance: 'অ্যাপিয়ারেন্স',
  theme: 'থিম',
  palette: 'রঙের প্যালেট',
  amoled: 'AMOLED খাঁটি কালো',
  textSize: 'লেখার আকার',
  language: 'ভাষা',
  behaviour: 'আচরণ ও ফিডব্যাক',
  haptics: 'হ্যাপটিক ফিডব্যাক',
  soundFeedback: 'ট্যাকটাইল সাউন্ড',
  dataSaver: 'ডেটা সেভার',
  appLock: 'অ্যাপ লক প্রিভিউ',
  privacyTitle: 'আপনার টরেন্ট গোপন রাখুন',
  privacyBody: 'প্রতিটি .torrent ফাইলে আপনার ব্যক্তিগত পাসকি থাকে। এটি কখনো কারো সাথে শেয়ার করবেন না।',
  downloadTorrent: '.torrent ডাউনলোড',
  bookmarked: 'বুকমার্ক করা',
  bookmark: 'বুকমার্ক',
  thankUploader: 'ধন্যবাদ',
  addRep: 'রেপ দিন',
  giftBonus: 'SB গিফট',
  requestReseed: 'রিসিড',
  report: 'রিপোর্ট',
  comments: 'মন্তব্য',
  files: 'ফাইল',
  mediaInfo: 'মিডিয়া ইনফো',
  screenshots: 'স্ক্রিনশট',
  freeleech: 'ফ্রিলিচ',
  internal: 'ইন্টারনাল',
  activeOnly: 'সক্রিয়',
  allCleared: 'কোনো সক্রিয় সতর্কতা নেই',
  newRequest: 'নতুন রিকোয়েস্ট',
  newTopic: 'নতুন টপিক',
  newMessage: 'নতুন মেসেজ',
  clearCache: 'ক্যাশে মুছুন',
  notifications: 'নোটিফিকেশন',
  updatesTitle: 'আপডেট ও রিলিজ',
  updatesDesc: 'GitHub থেকে সাইন করা নতুন রিলিজ যাচাই করে আধুনিক স্ক্রিনে ইনস্টল করুন।',
  checkUpdates: 'আপডেট যাচাই করুন',
  checkingUpdates: 'যাচাই হচ্ছে…',
  installUpdate: 'আপডেট ইনস্টল করুন',
  openApp: 'অ্যাপ খুলুন',
  upToDate: 'আপনার অ্যাপ আপ টু ডেট',
};

export function useCopy(lang: LanguageId): CopyDict {
  return lang === 'bn' ? BN : EN;
}
