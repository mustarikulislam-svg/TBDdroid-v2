import type { GitHubRelease, ReleaseAsset } from '../types/tbd';

export const APP_DEFAULT_VERSION = '1.0.1';
export const DEFAULT_UPDATE_REPO = 'mustarikulislam-svg/TBDdroid-v2';

export function normalizeVersion(raw: string): string {
  return raw.trim().replace(/^v/i, '');
}

export function compareVersions(a: string, b: string): number {
  const pa = normalizeVersion(a)
    .split(/[.-]/)
    .map((p) => ( /^\d+$/.test(p) ? parseInt(p, 10) : 0 ));
  const pb = normalizeVersion(b)
    .split(/[.-]/)
    .map((p) => ( /^\d+$/.test(p) ? parseInt(p, 10) : 0 ));
  const len = Math.max(pa.length, pb.length, 3);
  for (let i = 0; i < len; i++) {
    const da = pa[i] ?? 0;
    const db = pb[i] ?? 0;
    if (da > db) return 1;
    if (da < db) return -1;
  }
  return 0;
}

export function formatBytes(bytes: number): string {
  if (!bytes || bytes <= 0) return '—';
  const units = ['B', 'KB', 'MB', 'GB'];
  let val = bytes;
  let i = 0;
  while (val >= 1024 && i < units.length - 1) {
    val /= 1024;
    i++;
  }
  return `${val.toFixed(val >= 10 || i === 0 ? 0 : 1)} ${units[i]}`;
}

export function pickPrimaryAsset(release: GitHubRelease): ReleaseAsset | null {
  if (!release.assets.length) return null;
  const apk = release.assets.find((a) => a.name.toLowerCase().endsWith('.apk'));
  if (apk) return apk;
  const jar = release.assets.find((a) => a.name.toLowerCase().endsWith('.jar'));
  if (jar) return jar;
  return release.assets[0];
}

export function createPreviewRelease(currentVersion: string): GitHubRelease {
  const parts = normalizeVersion(currentVersion).split('.').map((n) => parseInt(n, 10) || 0);
  const nextMinor = (parts[1] ?? 0) + 1;
  const nextVer = `${parts[0] || 1}.${nextMinor}.0`;
  return {
    tagName: `v${nextVer}`,
    version: nextVer,
    title: `TBD Flow ${nextVer}`,
    notes:
      '• Upgraded Material 3 Expressive full-screen update experience with live wavy progress bar.\n• Improved GitHub Releases verification using your repository signing keystore.\n• Faster carousel settling, crisper haptic detents, and smoother Bengali typography.',
    publishedAt: new Date().toISOString(),
    htmlUrl: `https://github.com/${DEFAULT_UPDATE_REPO}/releases`,
    prerelease: false,
    isSigned: true,
    isPreview: true,
    assets: [
      {
        name: `TBD-Flow-${nextVer}.apk`,
        size: 18_420_000,
        downloadUrl: '',
        contentType: 'application/vnd.android.package-archive',
      },
    ],
  };
}

interface RawGhAsset {
  name: string;
  size: number;
  browser_download_url: string;
  content_type?: string;
}

interface RawGhRelease {
  tag_name: string;
  name?: string;
  body?: string;
  published_at?: string;
  html_url: string;
  prerelease?: boolean;
  assets?: RawGhAsset[];
}

function mapRelease(raw: RawGhRelease): GitHubRelease {
  const version = normalizeVersion(raw.tag_name || '1.0.0');
  const assets: ReleaseAsset[] = (raw.assets || []).map((a) => ({
    name: a.name,
    size: a.size,
    downloadUrl: a.browser_download_url,
    contentType: a.content_type,
  }));
  const hasChecksum = assets.some((a) => a.name.toLowerCase().endsWith('.sha256'));
  const hasSignedPackage = assets.some(
    (a) => a.name.toLowerCase().endsWith('.apk') || a.name.toLowerCase().endsWith('.jar')
  );
  return {
    tagName: raw.tag_name,
    version,
    title: raw.name || `Release ${raw.tag_name}`,
    notes: raw.body?.trim() || 'Signed release built automatically via GitHub Actions.',
    publishedAt: raw.published_at || new Date().toISOString(),
    htmlUrl: raw.html_url,
    prerelease: Boolean(raw.prerelease),
    isSigned: hasChecksum || hasSignedPackage,
    assets,
  };
}

export async function fetchLatestGitHubRelease(
  repoInput: string,
  includePrereleases: boolean
): Promise<GitHubRelease> {
  const cleanRepo = repoInput.trim().replace(/^https?:\/\/github\.com\//i, '').replace(/\/+$/, '');
  if (!/^[\w.-]+\/[\w.-]+$/.test(cleanRepo)) {
    throw new Error('Enter a valid repository in owner/repo format.');
  }

  const endpoint = includePrereleases
    ? `https://api.github.com/repos/${cleanRepo}/releases?per_page=10`
    : `https://api.github.com/repos/${cleanRepo}/releases/latest`;

  const res = await fetch(endpoint, {
    headers: { Accept: 'application/vnd.github+json' },
  });

  if (!res.ok) {
    if (res.status === 404) {
      throw new Error(`No published releases found on ${cleanRepo}.`);
    }
    if (res.status === 403) {
      throw new Error('GitHub API rate limit reached. Try again in a few minutes.');
    }
    throw new Error(`GitHub check failed (HTTP ${res.status}).`);
  }

  const data = await res.json();
  if (Array.isArray(data)) {
    if (data.length === 0) {
      throw new Error(`No releases found on ${cleanRepo}.`);
    }
    return mapRelease(data[0] as RawGhRelease);
  }
  return mapRelease(data as RawGhRelease);
}
