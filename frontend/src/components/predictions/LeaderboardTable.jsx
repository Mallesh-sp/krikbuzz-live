import { Medal } from 'lucide-react';
import { EmptyState } from '../common/StateViews';

export default function LeaderboardTable({ entries = [] }) {
  if (!entries.length) {
    return <EmptyState title="No predictions settled yet" description="Predict an over to climb the leaderboard." />;
  }

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-4">
      <div className="flex items-center gap-2 mb-3">
        <Medal className="w-4 h-4 text-pitch-600" />
        <h3 className="text-sm font-bold">Leaderboard</h3>
      </div>
      <div className="divide-y divide-slate-100 dark:divide-slate-800 text-sm">
        {entries.map((entry) => (
          <div key={entry.username} className="py-2.5 flex items-center justify-between">
            <div className="flex items-center gap-3">
              <span className="w-6 h-6 rounded-full bg-slate-100 dark:bg-slate-800 text-xs font-bold flex items-center justify-center">
                {entry.rank}
              </span>
              <span className="font-medium">{entry.username}</span>
            </div>
            <span className="font-bold tabular-nums text-pitch-700 dark:text-pitch-400">
              {entry.totalPoints} pts
            </span>
          </div>
        ))}
      </div>
    </div>
  );
}
