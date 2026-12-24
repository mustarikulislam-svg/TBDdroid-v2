import React from 'react';
import {
  Bold,
  ChevronDown,
  Eye,
  EyeOff,
  Italic,
  Link2,
  Quote,
  Underline,
  X,
  AlignCenter,
  AlertCircle,
  CheckCircle2,
  Info,
} from 'lucide-react';
import { haptics } from '../../lib/haptics';

/* 1. Morphing Expressive Button (corners morph cleanly on press/hover!) */
export function SpringButton({
  variant = 'filled',
  size = 'md',
  shape = 'pill',
  children,
  className = '',
  onClick,
  disabled,
  type = 'button',
  title,
  'aria-label': ariaLabel,
}: {
  variant?: 'filled' | 'tonal' | 'outlined' | 'text' | 'danger' | 'tertiary';
  size?: 'sm' | 'md' | 'lg';
  shape?: 'pill' | 'square';
  children: React.ReactNode;
  className?: string;
  onClick?: (e: React.MouseEvent<HTMLButtonElement>) => void;
  disabled?: boolean;
  type?: 'button' | 'submit' | 'reset';
  title?: string;
  'aria-label'?: string;
}) {
  const variantStyles = {
    filled:
      'bg-md-primary text-md-on-primary hover:brightness-105',
    tonal:
      'bg-md-secondary-container text-md-on-secondary-container hover:brightness-95 dark:hover:brightness-110',
    tertiary:
      'bg-md-tertiary-container text-md-on-tertiary-container hover:brightness-95 dark:hover:brightness-110',
    outlined:
      'border border-md-outline-variant text-md-on-surface hover:bg-md-surface-high/60',
    text:
      'text-md-primary hover:bg-md-primary-container/40',
    danger:
      'bg-md-error-container text-md-on-error-container hover:brightness-95',
  }[variant];

  const sizeStyles = {
    sm: 'h-9 px-3.5 text-xs gap-1.5',
    md: 'h-11 px-5 text-sm gap-2',
    lg: 'h-13 px-6 text-sm gap-2.5',
  }[size];

  // Classic M3 Expressive button morph: pill compresses to rounded-2xl on active, square rounds to full!
  const shapeStyles =
    shape === 'pill'
      ? 'rounded-full active:rounded-xl'
      : 'rounded-2xl active:rounded-full';

  return (
    <button
      type={type}
      disabled={disabled}
      title={title}
      aria-label={ariaLabel}
      onClick={(e) => {
        if (!disabled) haptics.tick();
        onClick?.(e);
      }}
      className={`m3-spring inline-flex items-center justify-center font-semibold whitespace-nowrap shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-md-primary disabled:opacity-45 disabled:pointer-events-none ${variantStyles} ${sizeStyles} ${shapeStyles} ${className}`}
    >
      {children}
    </button>
  );
}

/* 2. M3 Expressive Connected Button Group (morphing inner corner radii) */
export function ConnectedButtonGroup<T extends string>({
  options,
  value,
  onChange,
  size = 'sm',
  className = '',
}: {
  options: { value: T; label: string; icon?: React.ReactNode; badge?: number }[];
  value: T;
  onChange: (val: T) => void;
  size?: 'sm' | 'md';
  className?: string;
}) {
  return (
    <div
      className={`inline-flex items-center gap-[3px] p-1 rounded-full bg-md-surface-container max-w-full overflow-x-auto no-scrollbar ${className}`}
      role="tablist"
    >
      {options.map((opt, idx) => {
        const active = opt.value === value;
        const isFirst = idx === 0;
        const isLast = idx === options.length - 1;
        const cornerClass = active
          ? 'rounded-full'
          : isFirst
            ? 'rounded-l-full rounded-r-lg'
            : isLast
              ? 'rounded-r-full rounded-l-lg'
              : 'rounded-lg';

        return (
          <button
            key={opt.value}
            type="button"
            role="tab"
            aria-selected={active}
            onClick={() => {
              if (opt.value !== value) haptics.toggle();
              onChange(opt.value);
            }}
            className={`m3-spring inline-flex items-center justify-center gap-1.5 font-semibold whitespace-nowrap shrink-0 cursor-pointer focus-visible:outline-2 focus-visible:outline-md-primary ${
              size === 'md' ? 'h-10 px-4 text-sm' : 'h-8.5 px-3.5 text-xs'
            } ${cornerClass} ${
              active
                ? 'bg-md-primary text-md-on-primary shadow-sm'
                : 'text-md-on-surface-variant hover:bg-md-surface-high hover:text-md-on-surface'
            }`}
          >
            {opt.icon}
            <span>{opt.label}</span>
            {typeof opt.badge === 'number' && opt.badge > 0 && (
              <span
                className={`ml-0.5 text-[10px] font-mono tabular px-1.5 py-0.5 leading-none rounded-full ${
                  active
                    ? 'bg-md-on-primary/20 text-md-on-primary'
                    : 'bg-md-primary/15 text-md-primary'
                }`}
              >
                {opt.badge}
              </span>
            )}
          </button>
        );
      })}
    </div>
  );
}

/* 3. Expressive Split Action Button */
export function SplitActionButton({
  primaryLabel,
  primaryIcon,
  onPrimary,
  menuItems,
  disabled,
}: {
  primaryLabel: string;
  primaryIcon: React.ReactNode;
  onPrimary: () => void;
  menuItems: { label: string; icon?: React.ReactNode; onClick: () => void; active?: boolean }[];
  disabled?: boolean;
}) {
  const [open, setOpen] = React.useState(false);
  const ref = React.useRef<HTMLDivElement>(null);

  React.useEffect(() => {
    if (!open) return;
    const onDoc = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener('mousedown', onDoc);
    return () => document.removeEventListener('mousedown', onDoc);
  }, [open]);

  return (
    <div ref={ref} className="relative inline-flex items-center gap-[3px]">
      <button
        type="button"
        disabled={disabled}
        onClick={() => {
          haptics.confirm();
          onPrimary();
        }}
        className="m3-spring h-12 pl-5 pr-4 rounded-l-full rounded-r-lg active:rounded-l-2xl bg-md-primary text-md-on-primary font-semibold text-sm inline-flex items-center gap-2 whitespace-nowrap cursor-pointer hover:brightness-105 disabled:opacity-50"
      >
        {primaryIcon}
        <span>{primaryLabel}</span>
      </button>
      <button
        type="button"
        aria-label="More actions"
        aria-expanded={open}
        onClick={() => {
          haptics.detent();
          setOpen((o) => !o);
        }}
        className={`m3-spring h-12 w-11 bg-md-primary text-md-on-primary inline-flex items-center justify-center cursor-pointer hover:brightness-105 ${
          open ? 'rounded-full' : 'rounded-r-full rounded-l-lg'
        }`}
      >
        <ChevronDown
          className={`w-4 h-4 transition-transform duration-300 ease-[cubic-bezier(0.34,1.56,0.64,1)] ${
            open ? 'rotate-180' : ''
          }`}
        />
      </button>
      {open && (
        <div className="absolute right-0 top-14 z-50 min-w-[196px] p-1.5 rounded-3xl bg-md-surface-lowest border border-md-outline-variant/60 shadow-xl m3-sheet-enter">
          {menuItems.map((item) => (
            <button
              key={item.label}
              type="button"
              onClick={() => {
                haptics.tick();
                setOpen(false);
                item.onClick();
              }}
              className={`w-full flex items-center gap-2.5 px-3.5 py-2.5 rounded-2xl text-sm font-medium text-left transition-colors cursor-pointer ${
                item.active
                  ? 'bg-md-primary-container text-md-on-primary-container'
                  : 'text-md-on-surface hover:bg-md-surface-container'
              }`}
            >
              {item.icon}
              <span className="truncate">{item.label}</span>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

/* 4. Expressive Modal / Responsive Bottom Sheet */
export function ExpressiveModal({
  open,
  onClose,
  title,
  subtitle,
  maxWidth = 'max-w-2xl',
  children,
}: {
  open: boolean;
  onClose: () => void;
  title: string;
  subtitle?: string;
  maxWidth?: string;
  children: React.ReactNode;
}) {
  React.useEffect(() => {
    if (!open) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') onClose();
    };
    window.addEventListener('keydown', onKey);
    document.body.style.overflow = 'hidden';
    return () => {
      window.removeEventListener('keydown', onKey);
      document.body.style.overflow = '';
    };
  }, [open, onClose]);

  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-end sm:items-center justify-center sm:p-5 bg-black/50 backdrop-blur-[3px] m3-scrim-enter"
      onClick={onClose}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <div
        className={`relative w-full ${maxWidth} max-h-[92vh] sm:max-h-[88vh] bg-md-surface-lowest text-md-on-surface rounded-t-[32px] sm:rounded-[32px] shadow-2xl flex flex-col overflow-hidden m3-sheet-enter`}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="sm:hidden flex justify-center pt-3 pb-1 shrink-0">
          <div className="w-10 h-1 rounded-full bg-md-outline-variant" />
        </div>
        <div className="flex items-start justify-between gap-4 px-5 sm:px-7 pt-4 sm:pt-6 pb-3 border-b border-md-outline-variant/40 shrink-0">
          <div className="min-w-0">
            <h2 className="font-display-expressive text-xl sm:text-2xl font-bold tracking-tight leading-snug">
              {title}
            </h2>
            {subtitle && (
              <p className="text-xs sm:text-sm text-md-on-surface-variant mt-0.5 truncate">
                {subtitle}
              </p>
            )}
          </div>
          <button
            type="button"
            onClick={() => {
              haptics.tick();
              onClose();
            }}
            aria-label="Close"
            className="m3-spring w-10 h-10 rounded-full bg-md-surface-container hover:bg-md-surface-high text-md-on-surface flex items-center justify-center shrink-0 cursor-pointer"
          >
            <X className="w-5 h-5" />
          </button>
        </div>
        <div className="flex-1 overflow-y-auto px-5 sm:px-7 py-5">{children}</div>
      </div>
    </div>
  );
}

/* 5. Floating Expressive Toast / Notice (never shifts layout!) */
export interface ToastMessage {
  id: number;
  text: string;
  tone?: 'info' | 'success' | 'error';
}

export function ExpressiveToast({ toast }: { toast: ToastMessage | null }) {
  if (!toast) return null;
  const styles =
    toast.tone === 'error'
      ? 'bg-md-error-container text-md-on-error-container'
      : toast.tone === 'success'
        ? 'bg-md-success-container text-md-on-success-container'
        : 'bg-md-on-surface text-md-surface';
  const Icon =
    toast.tone === 'error' ? AlertCircle : toast.tone === 'success' ? CheckCircle2 : Info;

  return (
    <div
      key={toast.id}
      role="status"
      aria-live="polite"
      className={`fixed bottom-24 lg:bottom-7 left-1/2 -translate-x-1/2 z-[60] max-w-[90vw] px-4 py-3 rounded-full shadow-lg flex items-center gap-2.5 text-sm font-medium m3-toast-enter ${styles}`}
    >
      <Icon className="w-4 h-4 shrink-0" />
      <span className="truncate">{toast.text}</span>
    </div>
  );
}

/* 6. BBCode Composer with toolbar + live preview + optional throttle */
export function BBCodeComposer({
  value,
  onChange,
  onSubmit,
  placeholder = 'Write a reply...',
  submitLabel = 'Post',
  disabled = false,
  rows = 3,
  cooldownSeconds = 0,
}: {
  value: string;
  onChange: (next: string) => void;
  onSubmit: () => void;
  placeholder?: string;
  submitLabel?: string;
  disabled?: boolean;
  rows?: number;
  cooldownSeconds?: number;
}) {
  const [preview, setPreview] = React.useState(false);
  const textareaRef = React.useRef<HTMLTextAreaElement>(null);

  const wrapSelection = (open: string, close: string) => {
    haptics.tick();
    const el = textareaRef.current;
    if (!el) {
      onChange(`${value}${open}${close}`);
      return;
    }
    const start = el.selectionStart;
    const end = el.selectionEnd;
    const selected = value.slice(start, end) || 'text';
    const next = value.slice(0, start) + open + selected + close + value.slice(end);
    onChange(next);
    requestAnimationFrame(() => {
      el.focus();
      el.setSelectionRange(start + open.length, start + open.length + selected.length);
    });
  };

  const renderPreview = (raw: string) => {
    const cleaned = raw
      .replace(/\[b\](.*?)\[\/b\]/gi, '$1')
      .replace(/\[i\](.*?)\[\/i\]/gi, '$1')
      .replace(/\[u\](.*?)\[\/u\]/gi, '$1')
      .replace(/\[center\](.*?)\[\/center\]/gi, '$1')
      .replace(/\[url=(.*?)\](.*?)\[\/url\]/gi, '$2 ($1)')
      .replace(/\[spoiler\](.*?)\[\/spoiler\]/gi, '[Spoiler hidden: $1]')
      .replace(/\[quote\](.*?)\[\/quote\]/gi, '“$1”');
    return cleaned || 'Nothing to preview yet.';
  };

  return (
    <div className="rounded-3xl bg-md-surface-container p-3 space-y-2.5">
      <div className="flex items-center justify-between gap-2 flex-wrap">
        <div className="flex items-center gap-1 flex-wrap">
          {[
            { icon: <Bold className="w-4 h-4" />, label: 'Bold', open: '[b]', close: '[/b]' },
            { icon: <Italic className="w-4 h-4" />, label: 'Italic', open: '[i]', close: '[/i]' },
            { icon: <Underline className="w-4 h-4" />, label: 'Underline', open: '[u]', close: '[/u]' },
            { icon: <Link2 className="w-4 h-4" />, label: 'URL', open: '[url=https://]', close: '[/url]' },
            { icon: <Quote className="w-4 h-4" />, label: 'Quote', open: '[quote]', close: '[/quote]' },
            { icon: <EyeOff className="w-4 h-4" />, label: 'Spoiler', open: '[spoiler]', close: '[/spoiler]' },
            { icon: <AlignCenter className="w-4 h-4" />, label: 'Center', open: '[center]', close: '[/center]' },
          ].map((tool) => (
            <button
              key={tool.label}
              type="button"
              title={tool.label}
              onClick={() => wrapSelection(tool.open, tool.close)}
              className="m3-spring w-8 h-8 rounded-xl hover:bg-md-surface-highest text-md-on-surface-variant hover:text-md-on-surface flex items-center justify-center cursor-pointer"
            >
              {tool.icon}
            </button>
          ))}
        </div>
        <button
          type="button"
          onClick={() => {
            haptics.tick();
            setPreview((p) => !p);
          }}
          className="m3-spring inline-flex items-center gap-1.5 px-3 py-1.5 rounded-full text-xs font-semibold bg-md-surface-lowest text-md-on-surface-variant hover:text-md-primary cursor-pointer"
        >
          <Eye className="w-3.5 h-3.5" />
          <span>{preview ? 'Edit' : 'Preview'}</span>
        </button>
      </div>

      {preview ? (
        <div className="min-h-[82px] rounded-2xl bg-md-surface-lowest px-4 py-3 text-sm text-md-on-surface whitespace-pre-wrap leading-relaxed">
          {renderPreview(value)}
        </div>
      ) : (
        <textarea
          ref={textareaRef}
          rows={rows}
          value={value}
          onChange={(e) => onChange(e.target.value)}
          placeholder={placeholder}
          className="w-full rounded-2xl bg-md-surface-lowest px-4 py-3 text-sm text-md-on-surface placeholder:text-md-on-surface-variant/65 focus:outline-2 focus:outline-md-primary resize-y"
        />
      )}

      <div className="flex items-center justify-between gap-3">
        <span className="text-xs text-md-on-surface-variant tabular">
          {cooldownSeconds > 0
            ? `Ready in ${cooldownSeconds}s`
            : `${value.length} chars · BBCode supported`}
        </span>
        <SpringButton
          size="sm"
          disabled={disabled || !value.trim() || cooldownSeconds > 0}
          onClick={() => {
            haptics.confirm();
            onSubmit();
            setPreview(false);
          }}
        >
          {cooldownSeconds > 0 ? `Wait ${cooldownSeconds}s` : submitLabel}
        </SpringButton>
      </div>
    </div>
  );
}
