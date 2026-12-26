import { AlertCircle, Inbox, Loader2 } from 'lucide-react';

export function LoadingSkeleton({ label = 'Loading match data...' }) {
  return (
    <div className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-6 flex items-center justify-center gap-3 text-slate-500 dark:text-slate-400">
      <Loader2 className="w-5 h-5 animate-spin text-pitch-600" />
      <span className="text-sm font-medium">{label}</span>
    </div>
  );
}

export function EmptyState({ title = 'Nothing here yet', description = 'Updates will appear once the match progresses.' }) {
  return (
    <div className="rounded-xl border border-dashed border-slate-300 dark:border-slate-700 p-8 text-center">
      <Inbox className="w-8 h-8 mx-auto text-slate-400 mb-2" />
      <p className="text-sm font-semibold text-slate-700 dark:text-slate-200">{title}</p>
      <p className="text-xs text-slate-500 dark:text-slate-400 mt-1">{description}</p>
    </div>
  );
}

export function ErrorBanner({ message, onRetry }) {
  if (!message) return null;
  return (
    <div className="rounded-xl border border-red-200 dark:border-red-900/60 bg-red-50 dark:bg-red-950/40 p-4 flex items-center justify-between gap-4">
      <div className="flex items-center gap-2.5 text-red-700 dark:text-red-300 text-sm">
        <AlertCircle className="w-5 h-5 shrink-0" />
        <span>{message}</span>
      </div>
      {onRetry && (
        <button
          onClick={onRetry}
          className="px-3 py-1.5 text-xs font-semibold rounded-lg bg-red-600 text-white hover:bg-red-700 transition"
        >
          Retry
        </button>
      )}
    </div>
  );
}
