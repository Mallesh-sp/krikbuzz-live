import { Sparkles } from 'lucide-react';

export default function InningsSummaryPanel({ summaries = [] }) {
  if (!summaries.length) return null;

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-4 space-y-3">
      <div className="flex items-center gap-2">
        <Sparkles className="w-4 h-4 text-pitch-600" />
        <h3 className="text-sm font-bold">Innings Summaries</h3>
      </div>
      <div className="space-y-3">
        {summaries.map((s) => (
          <div key={s.id} className="rounded-xl bg-slate-50 dark:bg-slate-800/60 p-3 text-sm space-y-2">
            <p className="font-medium text-slate-800 dark:text-slate-100">{s.summaryText}</p>
            {Array.isArray(s.highlights) && s.highlights.length > 0 && (
              <ul className="list-disc list-inside text-xs text-slate-600 dark:text-slate-300 space-y-0.5">
                {s.highlights.map((h, i) => (
                  <li key={i}>{h}</li>
                ))}
              </ul>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
