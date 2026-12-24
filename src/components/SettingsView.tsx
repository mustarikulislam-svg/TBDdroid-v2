import React from 'react';
import {
  Check,
  CheckCircle2,
  Download,
  ExternalLink,
  GitBranch,
  Info,
  Lock,
  Monitor,
  Moon,
  RefreshCw,
  ShieldCheck,
  Sparkles,
  Sun,
  Trash2,
} from 'lucide-react';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import { formatBytes, pickPrimaryAsset } from '../lib/updater';
import type {
  AppSettings,
  GitHubRelease,
  LanguageId,
  NavTab,
  PaletteId,
  SearchScope,
  ThemeMode,
  UpdateStatus,
} from '../types/tbd';
import { ConnectedButtonGroup, SpringButton } from './expressive/ExpressiveControls';
import { ExpressiveLoader } from './expressive/ExpressiveLoader';
import { MaterialShape } from './expressive/MaterialShapes';

const PALETTES: {
  id: PaletteId;
  name: string;
  primary: string;
  tertiary: string;
  surface: string;
}[] = [
  { id: 'cobalt', name: 'Cobalt', primary: '#2948d6', tertiary: '#c45400', surface: '#dde2ff' },
  { id: 'botanical', name: 'Botanical', primary: '#3b691d', tertiary: '#b0433a', surface: '#c3f19b' },
  { id: 'berry', name: 'Berry', primary: '#a4265d', tertiary: '#8f5c00', surface: '#ffd8e6' },
  { id: 'ochre', name: 'Ochre', primary: '#8c5300', tertiary: '#29598d', surface: '#ffddba' },
];

function SettingRow({
  title,
  description,
  control,
}: {
  title: string;
  description: string;
  control: React.ReactNode;
}) {
  return (
    <div className="py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div className="min-w-0">
        <div className="font-semibold text-sm sm:text-base">{title}</div>
        <div className="text-xs text-md-on-surface-variant leading-relaxed mt-0.5">
          {description}
        </div>
      </div>
      <div className="shrink-0">{control}</div>
    </div>
  );
}

function ExpressiveToggle({
  checked,
  onChange,
  label,
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
  label: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={() => {
        haptics.toggle();
        onChange(!checked);
      }}
      className={`m3-spring relative w-14 h-8 rounded-full cursor-pointer p-1 flex items-center ${
        checked
          ? 'bg-md-primary justify-end'
          : 'bg-md-surface-highest border border-md-outline justify-start'
      }`}
    >
      <span
        className={`m3-spring rounded-full flex items-center justify-center ${
          checked
            ? 'w-6 h-6 bg-md-on-primary text-md-primary'
            : 'w-4 h-4 bg-md-outline'
        }`}
      >
        {checked && <Check className="w-3.5 h-3.5 stroke-[3]" />}
      </span>
    </button>
  );
}

export function SettingsView({
  settings,
  currentVersion,
  updateStatus,
  latestRelease,
  updateError,
  lastCheckedAt,
  onUpdate,
  onClearCache,
  onCheckUpdates,
  onOpenUpdateDialog,
  onPreviewUpdate,
}: {
  settings: AppSettings;
  currentVersion: string;
  updateStatus: UpdateStatus;
  latestRelease: GitHubRelease | null;
  updateError: string | null;
  lastCheckedAt: string | null;
  onUpdate: (patch: Partial<AppSettings>) => void;
  onClearCache: () => void;
  onCheckUpdates: () => void;
  onOpenUpdateDialog: () => void;
  onPreviewUpdate: () => void;
}) {
  const copy = useCopy(settings.language);
  const asset = latestRelease ? pickPrimaryAsset(latestRelease) : null;

  return (
    <div className="space-y-7 pb-8 max-w-4xl m3-screen-enter">
      <div>
        <h1 className="font-display-expressive text-3xl sm:text-4xl font-bold tracking-tight">
          {copy.settingsTitle}
        </h1>
        <p className="text-sm text-md-on-surface-variant mt-1">
          Personalize dynamic color palettes, motion, language, and feedback
        </p>
      </div>

      {/* Appearance & Expressive Palette */}
      <section className="rounded-[32px] bg-md-surface-lowest p-5 sm:p-7 space-y-5">
        <h2 className="font-display-expressive text-xl font-bold">{copy.appearance}</h2>

        <div className="space-y-3">
          <div className="text-sm font-semibold">{copy.palette}</div>
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
            {PALETTES.map((p) => {
              const active = settings.palette === p.id;
              return (
                <button
                  key={p.id}
                  type="button"
                  onClick={() => {
                    haptics.detent();
                    onUpdate({ palette: p.id });
                  }}
                  className={`m3-card-press rounded-[24px] p-4 flex flex-col items-center gap-3 cursor-pointer border-2 ${
                    active
                      ? 'border-md-primary bg-md-surface-container'
                      : 'border-transparent bg-md-surface-low hover:bg-md-surface-container'
                  }`}
                >
                  <MaterialShape
                    shape={active ? 'softBurst' : 'cookie7'}
                    className="w-14 h-14"
                    style={{ color: p.surface }}
                  >
                    <div className="flex items-center gap-1">
                      <span
                        className="w-4 h-4 rounded-full"
                        style={{ backgroundColor: p.primary }}
                      />
                      <span
                        className="w-4 h-4 rounded-full"
                        style={{ backgroundColor: p.tertiary }}
                      />
                    </div>
                  </MaterialShape>
                  <span className="text-sm font-semibold">{p.name}</span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="divide-y divide-md-outline-variant/30 pt-2">
          <SettingRow
            title={copy.theme}
            description="Switch between Light, Dark, or match your system preference."
            control={
              <ConnectedButtonGroup<ThemeMode>
                value={settings.theme}
                onChange={(theme) => onUpdate({ theme })}
                options={[
                  { value: 'light', label: 'Light', icon: <Sun className="w-3.5 h-3.5" /> },
                  { value: 'dark', label: 'Dark', icon: <Moon className="w-3.5 h-3.5" /> },
                  { value: 'system', label: 'System', icon: <Monitor className="w-3.5 h-3.5" /> },
                ]}
              />
            }
          />
          <SettingRow
            title={copy.amoled}
            description="Use pure black surfaces when Dark theme is active."
            control={
              <ExpressiveToggle
                checked={settings.amoled}
                onChange={(amoled) => onUpdate({ amoled })}
                label={copy.amoled}
              />
            }
          />
          <SettingRow
            title={copy.language}
            description="App interface labels in English or বাংলা."
            control={
              <ConnectedButtonGroup<LanguageId>
                value={settings.language}
                onChange={(language) => onUpdate({ language })}
                options={[
                  { value: 'en', label: 'English' },
                  { value: 'bn', label: 'বাংলা' },
                ]}
              />
            }
          />
          <div className="py-4 space-y-2.5">
            <div className="flex items-center justify-between text-sm">
              <span className="font-semibold">{copy.textSize}</span>
              <span className="font-mono tabular text-md-primary font-bold">
                {Math.round(settings.fontScale * 100)}%
              </span>
            </div>
            <input
              type="range"
              min={0.85}
              max={1.2}
              step={0.05}
              value={settings.fontScale}
              onChange={(e) => onUpdate({ fontScale: parseFloat(e.target.value) })}
              className="w-full accent-[var(--md-primary)]"
            />
          </div>
        </div>
      </section>

      {/* Behaviour & Haptics */}
      <section className="rounded-[32px] bg-md-surface-lowest p-5 sm:p-7 space-y-2 divide-y divide-md-outline-variant/30">
        <h2 className="font-display-expressive text-xl font-bold pb-2">{copy.behaviour}</h2>

        <SettingRow
          title={copy.haptics}
          description="Tactile vibration vocabulary for buttons, switches, and confirmations."
          control={
            <ExpressiveToggle
              checked={settings.hapticsEnabled}
              onChange={(hapticsEnabled) => onUpdate({ hapticsEnabled })}
              label={copy.haptics}
            />
          }
        />
        <SettingRow
          title={copy.soundFeedback}
          description="Subtle soft audio micro-clicks for spring interactions."
          control={
            <ExpressiveToggle
              checked={settings.soundEnabled}
              onChange={(soundEnabled) => onUpdate({ soundEnabled })}
              label={copy.soundFeedback}
            />
          }
        />
        <SettingRow
          title={copy.dataSaver}
          description="Replaces posters with lightweight expressive shape cards."
          control={
            <ExpressiveToggle
              checked={settings.dataSaver}
              onChange={(dataSaver) => onUpdate({ dataSaver })}
              label={copy.dataSaver}
            />
          }
        />
        <SettingRow
          title="Start Hub"
          description="Destination opened when launching TBD Flow."
          control={
            <select
              value={settings.startTab}
              onChange={(e) => onUpdate({ startTab: e.target.value as Exclude<NavTab, 'settings'> })}
              className="h-10 px-3.5 rounded-full bg-md-surface-container text-sm font-medium"
            >
              <option value="discover">Discover</option>
              <option value="explore">Explore</option>
              <option value="community">Community</option>
              <option value="vault">Vault</option>
            </select>
          }
        />
        <SettingRow
          title="Default Search Scope"
          description="Scope selected first when opening Explore."
          control={
            <select
              value={settings.defaultSearchScope}
              onChange={(e) => onUpdate({ defaultSearchScope: e.target.value as SearchScope })}
              className="h-10 px-3.5 rounded-full bg-md-surface-container text-sm font-medium"
            >
              <option value="torrents">Torrents</option>
              <option value="movies">Movies</option>
              <option value="tv">TV Series</option>
              <option value="forums">Forums</option>
              <option value="users">Users</option>
              <option value="faq">FAQ</option>
            </select>
          }
        />
        <SettingRow
          title={copy.appLock}
          description="Require unlock confirmation before browsing (demo overlay)."
          control={
            <ExpressiveToggle
              checked={settings.appLockEnabled}
              onChange={(appLockEnabled) => onUpdate({ appLockEnabled })}
              label={copy.appLock}
            />
          }
        />
      </section>

      {/* GitHub Updates & Signed Releases */}
      <section className="rounded-[32px] bg-md-surface-lowest p-5 sm:p-7 space-y-5">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="flex items-center gap-4 min-w-0">
            <MaterialShape
              shape={updateStatus === 'available' ? 'softBurst' : 'cookie7'}
              className={`w-14 h-14 shrink-0 ${
                updateStatus === 'available'
                  ? 'text-md-tertiary-container'
                  : 'text-md-primary-container'
              }`}
            >
              {updateStatus === 'checking' ? (
                <ExpressiveLoader size="xs" contained={false} />
              ) : updateStatus === 'available' ? (
                <Sparkles className="w-6 h-6 text-md-tertiary" />
              ) : (
                <CheckCircle2 className="w-6 h-6 text-md-primary" />
              )}
            </MaterialShape>
            <div className="min-w-0">
              <h2 className="font-display-expressive text-xl font-bold leading-snug">
                {copy.updatesTitle}
              </h2>
              <p className="text-xs sm:text-sm text-md-on-surface-variant mt-0.5">
                {copy.updatesDesc}
              </p>
              <div className="text-xs text-md-on-surface-variant font-mono tabular mt-1">
                Installed v{currentVersion}
                {lastCheckedAt ? ` · Checked ${lastCheckedAt}` : ''}
              </div>
            </div>
          </div>
          <div className="flex items-center gap-2 flex-wrap shrink-0">
            <SpringButton
              size="sm"
              variant="tonal"
              disabled={updateStatus === 'checking'}
              onClick={onCheckUpdates}
            >
              <RefreshCw
                className={`w-4 h-4 ${updateStatus === 'checking' ? 'animate-spin' : ''}`}
              />
              <span>
                {updateStatus === 'checking' ? copy.checkingUpdates : copy.checkUpdates}
              </span>
            </SpringButton>
            <SpringButton
              size="sm"
              variant="outlined"
              onClick={onPreviewUpdate}
            >
              <Download className="w-4 h-4" />
              <span>Preview install</span>
            </SpringButton>
          </div>
        </div>

        {/* Status Banner */}
        {updateStatus === 'available' && latestRelease && (
          <div className="rounded-[24px] bg-md-tertiary-container text-md-on-tertiary-container p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div className="space-y-1 min-w-0">
              <div className="text-xs font-semibold opacity-85">
                New signed release available
                {asset ? ` · ${formatBytes(asset.size)}` : ''}
              </div>
              <div className="font-display-expressive text-lg font-bold truncate">
                {latestRelease.title} (v{latestRelease.version})
              </div>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <SpringButton size="sm" variant="filled" onClick={onOpenUpdateDialog}>
                <Download className="w-4 h-4" />
                <span>{copy.installUpdate}</span>
              </SpringButton>
            </div>
          </div>
        )}

        {updateStatus === 'up_to_date' && (
          <div className="rounded-2xl bg-md-success-container text-md-on-success-container px-4 py-3 text-sm font-medium flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4 shrink-0" />
            <span>{copy.upToDate} (v{currentVersion}).</span>
          </div>
        )}

        {updateStatus === 'error' && updateError && (
          <div className="rounded-2xl bg-md-error-container text-md-on-error-container px-4 py-3 text-sm font-medium flex items-center justify-between gap-3 flex-wrap">
            <span>{updateError}</span>
            <button
              type="button"
              onClick={onPreviewUpdate}
              className="text-xs font-bold underline cursor-pointer shrink-0"
            >
              Preview install flow
            </button>
          </div>
        )}

        {/* Signing Key Verification & Repo Controls */}
        <div className="divide-y divide-md-outline-variant/30 pt-1">
          <div className="py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
            <div className="min-w-0">
              <div className="font-semibold text-sm flex items-center gap-1.5">
                <GitBranch className="w-4 h-4 text-md-primary" />
                <span>GitHub Repository</span>
              </div>
              <div className="text-xs text-md-on-surface-variant mt-0.5">
                Source checked for published releases (owner/repo).
              </div>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              <input
                type="text"
                value={settings.updateRepo}
                onChange={(e) => onUpdate({ updateRepo: e.target.value })}
                placeholder="owner/repo"
                className="h-10 w-52 px-3.5 rounded-full bg-md-surface-container text-sm font-mono focus:outline-2 focus:outline-md-primary"
              />
              <a
                href={`https://github.com/${settings.updateRepo.trim().replace(/^https?:\/\/github\.com\//i, '')}/releases`}
                target="_blank"
                rel="noopener noreferrer"
                aria-label="Open GitHub releases"
                className="m3-spring w-10 h-10 rounded-full bg-md-surface-container hover:bg-md-surface-high flex items-center justify-center shrink-0"
              >
                <ExternalLink className="w-4 h-4" />
              </a>
            </div>
          </div>

          <SettingRow
            title="Auto-check on launch"
            description="Quietly look for new signed GitHub releases when opening TBD Flow."
            control={
              <ExpressiveToggle
                checked={settings.autoCheckUpdates}
                onChange={(autoCheckUpdates) => onUpdate({ autoCheckUpdates })}
                label="Auto-check on launch"
              />
            }
          />
          <SettingRow
            title="Include pre-releases"
            description="Offer beta and release-candidate tags alongside stable releases."
            control={
              <ExpressiveToggle
                checked={settings.includePrereleases}
                onChange={(includePrereleases) => onUpdate({ includePrereleases })}
                label="Include pre-releases"
              />
            }
          />
          <div className="pt-4 flex items-start gap-3 text-xs text-md-on-surface-variant leading-relaxed">
            <ShieldCheck className="w-4 h-4 text-md-primary shrink-0 mt-0.5" />
            <span>
              Release workflow signs every build strictly using your configured repository secrets: <span className="font-mono text-md-on-surface">KEYSTORE_BASE64</span>, <span className="font-mono text-md-on-surface">KEYSTORE_PASSWORD</span>, <span className="font-mono text-md-on-surface">KEY_ALIAS</span>, and <span className="font-mono text-md-on-surface">KEY_PASSWORD</span>.
            </span>
          </div>
        </div>
      </section>

      {/* Privacy & Data */}
      <section className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div className="rounded-[28px] bg-md-tertiary-container text-md-on-tertiary-container p-5 space-y-2">
          <Lock className="w-5 h-5" />
          <h3 className="font-display-expressive font-bold text-lg">{copy.privacyTitle}</h3>
          <p className="text-xs sm:text-sm opacity-90 leading-relaxed">{copy.privacyBody}</p>
        </div>
        <div className="rounded-[28px] bg-md-surface-container p-5 flex flex-col justify-between gap-4">
          <div className="space-y-1.5">
            <div className="flex items-center gap-2 font-display-expressive font-bold text-lg">
              <Info className="w-5 h-5 text-md-primary" />
              <span>Local Preview Mode</span>
            </div>
            <p className="text-xs text-md-on-surface-variant leading-relaxed">
              Populated with interactive TorrentBD-structured catalog data because Cloudflare protects automated logins on torrentbd.net.
            </p>
          </div>
          <SpringButton variant="danger" size="sm" onClick={onClearCache}>
            <Trash2 className="w-4 h-4" />
            <span>{copy.clearCache}</span>
          </SpringButton>
        </div>
      </section>
    </div>
  );
}
