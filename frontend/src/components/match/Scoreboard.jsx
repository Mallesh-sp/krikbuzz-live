export default function Scoreboard({ match }) {
  if (!match) return null;

  const isBoundaryOrWicket = match.lastOutcome === 'FOUR' || match.lastOutcome === 'SIX' || match.lastOutcome === 'WICKET';

  return (
    <section
      className={`rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5 shadow-sm transition ${
        isBoundaryOrWicket ? 'animate-flash-boundary' : ''
      }`}
    >
      <div className="flex flex-wrap items-center justify-between gap-2 mb-4">
        <div className="flex items-center gap-2">
          <span className="inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-xs font-bold bg-red-100 text-red-700 dark:bg-red-950/60 dark:text-red-400">
            <span className="w-1.5 h-1.5 rounded-full bg-red-600 animate-ping" />
            {match.status}
          </span>
          <span className="text-xs font-medium text-slate-500 dark:text-slate-400">
            T20 • Innings {match.inningsNumber} • Match #{match.publicId}
          </span>
        </div>
        <span className="text-xs font-semibold text-pitch-700 dark:text-pitch-400">
          {match.teamA} vs {match.teamB}
        </span>
      </div>

      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <p className="text-sm font-semibold text-slate-500 dark:text-slate-400">{match.battingTeam}</p>
          <div className="flex items-baseline gap-3 mt-1">
            <span className="text-4xl font-extrabold tracking-tight">
              {match.runs}/{match.wickets}
            </span>
            <span className="text-lg font-semibold text-slate-500 dark:text-slate-400">
              ({match.oversDisplay} ov)
            </span>
          </div>
          {match.target && (
            <p className="text-sm font-medium text-amber-600 dark:text-amber-400 mt-1">
              Target {match.target} • Need {match.runsNeeded} runs in {match.ballsRemaining} balls
            </p>
          )}
        </div>

        <div className="flex gap-4 sm:gap-6 bg-slate-50 dark:bg-slate-800/60 px-4 py-2.5 rounded-xl">
          <div>
            <p className="text-[11px] uppercase tracking-wider text-slate-500 dark:text-slate-400">CRR</p>
            <p className="text-base font-bold">{match.crr}</p>
          </div>
          {match.rrr && (
            <div>
              <p className="text-[11px] uppercase tracking-wider text-slate-500 dark:text-slate-400">RRR</p>
              <p className="text-base font-bold text-amber-600 dark:text-amber-400">{match.rrr}</p>
            </div>
          )}
        </div>
      </div>

      <div className="mt-5 pt-4 border-t border-slate-100 dark:border-slate-800 grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
        <div className="space-y-1.5">
          <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">At the Crease</p>
          {match.batters?.map((b) => (
            <div key={b.name} className="flex items-center justify-between">
              <span className={b.onStrike ? 'font-bold text-pitch-700 dark:text-pitch-400' : 'font-medium'}>
                {b.name}{b.onStrike ? ' *' : ''}
              </span>
              <span className="tabular-nums text-slate-600 dark:text-slate-300">
                <strong>{b.runs}</strong> ({b.balls}) • {b.fours}x4 {b.sixes}x6 • SR {b.strikeRate?.toFixed(1)}
              </span>
            </div>
          ))}
        </div>
        <div className="space-y-1.5">
          <p className="text-xs font-semibold uppercase tracking-wider text-slate-400">Current Bowler</p>
          {match.bowler && (
            <div className="flex items-center justify-between">
              <span className="font-semibold">{match.bowler.name}</span>
              <span className="tabular-nums text-slate-600 dark:text-slate-300">
                {match.bowler.overs} ov • {match.bowler.runs}/{match.bowler.wickets} • Econ {match.bowler.economy?.toFixed(2)}
              </span>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
