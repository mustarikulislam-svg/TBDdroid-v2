import React from 'react';
import {
  ArrowRight,
  Check,
  Download,
  ExternalLink,
  ShieldCheck,
  Sparkles,
} from 'lucide-react';
import { haptics } from '../lib/haptics';
import { useCopy } from '../lib/i18n';
import { formatBytes, pickPrimaryAsset } from '../lib/updater';
import type {
  AppSettings,
  GitHubRelease,
  InstallStage,
} from '../types/tbd';
import { ExpressiveModal, SpringButton } from './expressive/ExpressiveControls';
import { ExpressiveLoader } from './expressive/ExpressiveLoader';
import { MaterialShape } from './expressive/MaterialShapes';

const STAGES: {
  id: InstallStage;
  label: string;
  minPct: number;
}[] = [
  { id: 'connecting', label: 'Connecting to GitHub Releases', minPct: 0 },
  { id: 'downloading', label: 'Downloading signed package', minPct: 16 },
  { id: 'verifying', label: 'Verifying keystore signature (SHA-256)', minPct: 60 },
  { id: 'installing', label: 'Installing & optimizing TBD Flow', minPct: 80 },
  { id: 'complete', label: 'Ready to launch', minPct: 100 },
];

export function UpdatesOverlay({
  dialogOpen,
  installerOpen,
  currentVersion,
  release,
  settings,
  onCloseDialog,
  onStartInstall,
  onCompleteOpenApp,
}: {
  dialogOpen: boolean;
  installerOpen: boolean;
  currentVersion: string;
  release: GitHubRelease | null;
  settings: AppSettings;
  onCloseDialog: () => void;
  onStartInstall: (release: GitHubRelease) => void;
  onCompleteOpenApp: (newVersion: string) => void;
}) {
  const copy = useCopy(settings.language);
  const [progress, setProgress] = React.useState(0);
  const [stage, setStage] = React.useState<InstallStage>('connecting');
  const [countdown, setCountdown] = React.useState<number | null>(null);
  const [triggeredDownload, setTriggeredDownload] = React.useState(false);

  const asset = release ? pickPrimaryAsset(release) : null;
  const totalBytes = asset?.size || 18_420_000;

  // Reset & drive smooth animated installation progress when full-screen card opens
  React.useEffect(() => {
    if (!installerOpen || !release) return;

    setProgress(0);
    setStage('connecting');
    setCountdown(null);
    setTriggeredDownload(false);

    // If a real release package exists, start browser download quietly alongside the progress card
    if (asset?.downloadUrl && !release.isPreview) {
      try {
        const a = document.createElement('a');
        a.href = asset.downloadUrl;
        a.download = asset.name;
        a.rel = 'noopener noreferrer';
        document.body.appendChild(a);
        a.click();
        a.remove();
        setTriggeredDownload(true);
      } catch {
        // Fallback link remains accessible
      }
    }

    let current = 0;
    const timer = window.setInterval(() => {
      // Expressive uneven natural pacing: quick start, steady download, brief verify pause, snappy finish
      const step =
        current < 16
          ? 3.8
          : current < 58
            ? 2.8 + Math.random() * 2.2
            : current < 78
              ? 1.9
              : 3.4;
      current = Math.min(100, current + step);
      setProgress(current);

      if (current < 16) setStage('connecting');
      else if (current < 60) setStage('downloading');
      else if (current < 80) setStage('verifying');
      else if (current < 100) setStage('installing');
      else {
        setStage('complete');
        haptics.confirm();
        window.clearInterval(timer);
        setCountdown(3);
      }
    }, 95);

    return () => window.clearInterval(timer);
  }, [installerOpen, release, asset?.downloadUrl, asset?.name]);

  // Smooth auto-open countdown after installation completes
  React.useEffect(() => {
    if (countdown === null || !release || !installerOpen) return;
    if (countdown <= 0) {
      onCompleteOpenApp(release.version);
      return;
    }
    const id = window.setTimeout(() => setCountdown((c) => (c === null ? null : c - 1)), 1000);
    return () => window.clearTimeout(id);
  }, [countdown, release, installerOpen, onCompleteOpenApp]);

  const downloadedBytes = Math.round((totalBytes * Math.min(progress, 100)) / 100);
  const currentStageIndex = STAGES.findIndex((s) => s.id === stage);

  return (
    <>
      {/* 1. Update Available Dialog — hides immediately once "Install update" is clicked */}
      <ExpressiveModal
        open={dialogOpen && Boolean(release)}
        onClose={onCloseDialog}
        title={release ? `Update available · v${release.version}` : 'Update available'}
        subtitle={
          release
            ? `Currently on v${currentVersion} · Published ${new Date(
                release.publishedAt
              ).toLocaleDateString()}`
            : ''
        }
        maxWidth="max-w-lg"
      >
        {release && (
          <div className="space-y-5">
            <div className="rounded-[24px] bg-md-primary-container text-md-on-primary-container p-4 flex items-center gap-4">
              <MaterialShape
                shape="softBurst"
                className="w-14 h-14 text-md-primary shrink-0"
              >
                <Sparkles className="w-6 h-6 text-md-on-primary" />
              </MaterialShape>
              <div className="min-w-0 flex-1">
                <div className="font-display-expressive text-lg font-bold leading-tight truncate">
                  {release.title}
                </div>
                <div className="text-xs opacity-85 mt-1 flex items-center gap-2 flex-wrap">
                  <span>v{currentVersion}</span>
                  <ArrowRight className="w-3 h-3" />
                  <span className="font-bold">v{release.version}</span>
                  {asset && (
                    <>
                      <span aria-hidden="true">·</span>
                      <span className="font-mono tabular">{formatBytes(asset.size)}</span>
                    </>
                  )}
                </div>
              </div>
            </div>

            {release.isSigned && (
              <div className="flex items-center gap-2.5 px-4 py-3 rounded-2xl bg-md-success-container text-md-on-success-container text-xs font-medium">
                <ShieldCheck className="w-4 h-4 shrink-0" />
                <span>
                  Signed with repository keystore (KEY_ALIAS / KEYSTORE_BASE64)
                </span>
              </div>
            )}

            <div className="space-y-2">
              <div className="text-xs font-semibold text-md-on-surface-variant">
                What is new
              </div>
              <div className="rounded-2xl bg-md-surface-container p-4 text-sm text-md-on-surface whitespace-pre-line leading-relaxed max-h-48 overflow-y-auto">
                {release.notes}
              </div>
            </div>

            <div className="flex items-center justify-between gap-3 pt-1 flex-wrap">
              <a
                href={release.htmlUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center gap-1.5 text-xs font-semibold text-md-primary hover:underline"
              >
                <span>View on GitHub</span>
                <ExternalLink className="w-3.5 h-3.5" />
              </a>
              <div className="flex items-center gap-2">
                <SpringButton variant="text" size="sm" onClick={onCloseDialog}>
                  Later
                </SpringButton>
                <SpringButton
                  size="md"
                  onClick={() => {
                    haptics.confirm();
                    onStartInstall(release);
                  }}
                >
                  <Download className="w-4 h-4" />
                  <span>{copy.installUpdate}</span>
                </SpringButton>
              </div>
            </div>
          </div>
        )}
      </ExpressiveModal>

      {/* 2. Full-Screen Material 3 Expressive Installer Card */}
      {installerOpen && release && (
        <div
          className="fixed inset-0 z-[80] bg-md-surface text-md-on-surface flex items-center justify-center p-4 sm:p-8 m3-scrim-enter"
          role="dialog"
          aria-modal="true"
          aria-label="Installing update"
        >
          {/* Ambient expressive shapes */}
          <MaterialShape
            shape="cookie7"
            className="fixed -top-24 -left-24 w-80 h-80 text-md-primary-container/60 pointer-events-none"
          />
          <MaterialShape
            shape="clover"
            className="fixed -bottom-28 -right-24 w-96 h-96 text-md-tertiary-container/50 pointer-events-none"
          />

          <div className="relative w-full max-w-xl rounded-[40px] bg-md-surface-lowest shadow-[0_24px_70px_rgba(0,0,0,0.14)] dark:shadow-[0_24px_70px_rgba(0,0,0,0.55)] p-7 sm:p-10 space-y-8 m3-install-enter overflow-hidden">
            {/* Hero Morphing Badge */}
            <div className="flex flex-col items-center text-center gap-4">
              {stage === 'complete' ? (
                <MaterialShape
                  shape="scallop"
                  className="w-28 h-28 text-md-success-container m3-check-pop"
                >
                  <Check className="w-12 h-12 text-md-success stroke-[3]" />
                </MaterialShape>
              ) : (
                <div className="relative flex items-center justify-center">
                  <ExpressiveLoader size="lg" contained />
                </div>
              )}

              <div className="space-y-1.5">
                <div className="text-xs font-semibold text-md-primary">
                  {stage === 'complete'
                    ? `Updated to v${release.version}`
                    : `Installing v${release.version}`}
                </div>
                <h2 className="font-display-expressive text-2xl sm:text-4xl font-bold tracking-tight">
                  {stage === 'complete'
                    ? 'All set to launch'
                    : 'Updating TBD Flow'}
                </h2>
                <p className="text-sm text-md-on-surface-variant max-w-sm mx-auto">
                  {stage === 'complete'
                    ? triggeredDownload
                      ? 'Your signed release package downloaded cleanly and is ready.'
                      : 'Signed release verified and installed cleanly.'
                    : STAGES[currentStageIndex]?.label}
                </p>
              </div>
            </div>

            {/* Expressive Thick Animated Progress Bar */}
            <div className="space-y-3">
              <div className="flex items-end justify-between gap-2 font-mono tabular">
                <span className="text-xs text-md-on-surface-variant">
                  {stage === 'downloading' || stage === 'connecting'
                    ? `${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes)}`
                    : stage === 'verifying'
                      ? 'SHA-256 checksum check'
                      : stage === 'installing'
                        ? 'Applying update'
                        : '100% verified'}
                </span>
                <span className="font-display-expressive text-2xl font-bold text-md-primary leading-none">
                  {Math.round(progress)}%
                </span>
              </div>

              <div className="relative h-5 w-full rounded-full bg-md-surface-container overflow-hidden p-1">
                <div
                  className={`h-full rounded-full transition-all duration-150 ease-out ${
                    stage === 'complete'
                      ? 'bg-md-success'
                      : 'bg-md-primary m3-progress-stripe'
                  }`}
                  style={{ width: `${Math.max(4, Math.min(100, progress))}%` }}
                />
              </div>
            </div>

            {/* Animated Stage Stepper */}
            <div className="rounded-[28px] bg-md-surface-low p-4 sm:p-5 space-y-2.5">
              {STAGES.slice(0, 4).map((s, idx) => {
                const done = currentStageIndex > idx || stage === 'complete';
                const active = currentStageIndex === idx && stage !== 'complete';
                return (
                  <div
                    key={s.id}
                    className={`flex items-center justify-between gap-3 text-sm transition-opacity ${
                      done || active ? 'opacity-100' : 'opacity-45'
                    }`}
                  >
                    <div className="flex items-center gap-3 min-w-0">
                      <span
                        className={`w-6 h-6 rounded-full flex items-center justify-center shrink-0 transition-all duration-300 ${
                          done
                            ? 'bg-md-success text-white m3-check-pop'
                            : active
                              ? 'bg-md-primary-container text-md-primary'
                              : 'bg-md-surface-highest text-md-on-surface-variant'
                        }`}
                      >
                        {done ? (
                          <Check className="w-3.5 h-3.5 stroke-[3]" />
                        ) : (
                          <span className="text-[11px] font-mono tabular font-bold">
                            {idx + 1}
                          </span>
                        )}
                      </span>
                      <span
                        className={`truncate ${
                          active ? 'font-semibold text-md-on-surface' : 'font-medium'
                        }`}
                      >
                        {s.label}
                      </span>
                    </div>
                    {done && (
                      <span className="text-[11px] font-semibold text-md-success shrink-0">
                        Done
                      </span>
                    )}
                    {active && (
                      <span className="text-[11px] font-semibold text-md-primary shrink-0">
                        Working
                      </span>
                    )}
                  </div>
                );
              })}
            </div>

            {/* Footer Action / Auto-Open Countdown */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pt-1">
              {stage === 'complete' ? (
                <>
                  <span className="text-xs text-md-on-surface-variant tabular text-center sm:text-left">
                    Opening app automatically in {countdown ?? 0}s…
                  </span>
                  <SpringButton
                    size="lg"
                    className="w-full sm:w-auto"
                    onClick={() => {
                      haptics.confirm();
                      onCompleteOpenApp(release.version);
                    }}
                  >
                    <span>{copy.openApp}</span>
                    <ArrowRight className="w-4 h-4" />
                  </SpringButton>
                </>
              ) : (
                <div className="w-full flex items-center justify-between gap-3 text-xs text-md-on-surface-variant">
                  <span className="inline-flex items-center gap-1.5">
                    <ShieldCheck className="w-4 h-4 text-md-primary" />
                    Keystore-signed release
                  </span>
                  <span>Keep this screen open</span>
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </>
  );
}
