import { Sparkles } from 'lucide-react';
import { EmptyState } from '../common/StateViews';

function getOutcomeBadge(outcome) {
  switch (outcome) {
    case 'FOUR':
      return { label: '4', cls: 'bg-blue-600 text-white animate-pop-badge' };
    case 'SIX':
      return { label: '6', cls: 'bg-pitch-600 text-white animate-pop-badge' };
    case 'WICKET':
      return { label: 'W', cls: 'bg-red-600 text-white animate-pop-badge' };
    case 'WIDE':
      return { label: 'Wd', cls: 'bg-amber-500 text-white' };
    case 'NO_BALL':
      return { label: 'NB', cls: 'bg-amber-600 text-white' };
    case 'DOT':
      return { label: '•', cls: 'bg-slate-200 dark:bg-slate-700 text-slate-700 dark:text-slate-200' };
    case 'ONE':
      return { label: '1', cls: 'bg-slate-100 dark:bg-slate-800 text-slate-800 dark:text-slate-200' };
    case 'TWO':
      return { label: '2', cls: 'bg-slate-100 dark:bg-slate-800 text-slate-800 dark:text-slate-200' };
    case 'THREE':
      return { label: '3', cls: 'bg-slate-100 dark:bg-slate-800 text-slate-800 dark:text-slate-200' };
    default:
      return { label: outcome, cls: 'bg-slate-200 text-slate-800' };
  }
}

export default function BallFeed({ balls = [] }) {
  if (!balls.length) {
    return <EmptyState title="Waiting for first delivery" description="Ball-by-ball commentary will stream here live." />;
  }

  return (
    <div className="space-y-2.5">
      {balls.map((ball) => {
        const badge = getOutcomeBadge(ball.outcome);
        const overBall = `${ball.overNumber - 1}.${ball.ballInOver}`;
        return (
          <div
            key={ball.sequenceNumber}
            className="rounded-xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-3.5 flex items-start gap-3"
          >
            <div className="flex flex-col items-center shrink-0 w-10">
              <span className={`w-8 h-8 rounded-full flex items-center justify-center text-xs font-bold ${badge.cls}`}>
                {badge.label}
              </span>
              <span className="text-[11px] font-medium text-slate-400 mt-1">{overBall}</span>
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm text-slate-800 dark:text-slate-100 leading-relaxed">
                {ball.commentaryText}
              </p>
              <div className="mt-1 flex items-center gap-2 text-[11px] text-slate-400">
                <span>Seq #{ball.sequenceNumber}</span>
                {ball.commentarySource === 'AI' && (
                  <span className="inline-flex items-center gap-1 text-pitch-600 dark:text-pitch-400 font-medium">
                    <Sparkles className="w-3 h-3" /> AI Commentary
                  </span>
                )}
              </div>
            </div>
          </div>
        );
      })}
    </div>
  );
}
