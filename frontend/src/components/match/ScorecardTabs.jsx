import { useState } from 'react';

export default function ScorecardTabs({ scorecard }) {
  const [activeTab, setActiveTab] = useState(scorecard?.innings2?.batters.length ? 'innings2' : 'innings1');
  const current = scorecard?.[activeTab];

  if (!current) return null;

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 overflow-hidden">
      <div className="flex border-b border-slate-200 dark:border-slate-800">
        {['innings1', 'innings2'].map((key, idx) => (
          <button
            key={key}
            onClick={() => setActiveTab(key)}
            className={`flex-1 py-3 px-4 text-sm font-semibold transition ${
              activeTab === key
                ? 'border-b-2 border-pitch-600 text-pitch-700 dark:text-pitch-400 bg-slate-50/70 dark:bg-slate-800/40'
                : 'text-slate-500 hover:text-slate-800 dark:hover:text-slate-200'
            }`}
          >
            Innings {idx + 1}
          </button>
        ))}
      </div>

      <div className="p-4 space-y-5">
        <h3 className="text-sm font-bold text-slate-800 dark:text-slate-100">{current.title}</h3>

        <div className="overflow-x-auto">
          <table className="w-full text-xs sm:text-sm">
            <thead>
              <tr className="text-left text-slate-400 border-b border-slate-100 dark:border-slate-800">
                <th className="py-2 font-medium">Batter</th>
                <th className="py-2 font-medium text-right">R</th>
                <th className="py-2 font-medium text-right">B</th>
                <th className="py-2 font-medium text-right">4s</th>
                <th className="py-2 font-medium text-right">6s</th>
                <th className="py-2 font-medium text-right">SR</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {current.batters.map((b) => (
                <tr key={b.name}>
                  <td className="py-2.5 pr-3">
                    <p className="font-semibold">{b.name}</p>
                    <p className="text-[11px] text-slate-400">{b.status}</p>
                  </td>
                  <td className="py-2.5 text-right font-bold tabular-nums">{b.runs}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{b.balls}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{b.fours}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{b.sixes}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{b.sr}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-xs sm:text-sm">
            <thead>
              <tr className="text-left text-slate-400 border-b border-slate-100 dark:border-slate-800">
                <th className="py-2 font-medium">Bowler</th>
                <th className="py-2 font-medium text-right">O</th>
                <th className="py-2 font-medium text-right">M</th>
                <th className="py-2 font-medium text-right">R</th>
                <th className="py-2 font-medium text-right">W</th>
                <th className="py-2 font-medium text-right">Econ</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
              {current.bowlers.map((bw) => (
                <tr key={bw.name}>
                  <td className="py-2.5 pr-3 font-semibold">{bw.name}</td>
                  <td className="py-2.5 text-right tabular-nums">{bw.overs}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{bw.maidens}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{bw.runs}</td>
                  <td className="py-2.5 text-right font-bold tabular-nums">{bw.wickets}</td>
                  <td className="py-2.5 text-right tabular-nums text-slate-500">{bw.econ}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
