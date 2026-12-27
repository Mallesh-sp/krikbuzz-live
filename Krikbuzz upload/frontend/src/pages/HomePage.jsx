import { Link } from 'react-router-dom';
import { ArrowRight, Radio, Sparkles, Trophy, MessageSquare } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { apiFetch } from '../services/api';

export default function HomePage() {
  const { isAuthenticated } = useAuth();
  const [match, setMatch] = useState(null);

  useEffect(() => {
    setMatch(null);
    if (!isAuthenticated) return;
    apiFetch('/api/matches/demo').then(setMatch).catch(() => setMatch(null));
  }, [isAuthenticated]);

  return (
    <div className="space-y-8">
      <section className="rounded-3xl bg-gradient-to-br from-slate-900 via-slate-900 to-pitch-900 text-white p-6 sm:p-10 shadow-lg">
        <div className="flex flex-wrap items-center gap-2 mb-4">
          {match?.status === 'LIVE' && (
            <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold bg-red-500/20 text-red-300 border border-red-500/30">
              <span className="w-2 h-2 rounded-full bg-red-500 animate-ping" />
              LIVE NOW
            </span>
          )}
          <span className="text-xs text-slate-300">T20 Match • Public ID: demo</span>
        </div>

        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div>
            <h1 className="text-3xl sm:text-4xl font-extrabold tracking-tight">
              {match ? `${match.teamA} vs ${match.teamB}` : 'India vs Australia'}
            </h1>
            <p className="text-slate-300 mt-2 text-sm sm:text-base max-w-xl">
              Real-time ball-by-ball simulation, AI commentary, over-by-over predictions, and fact-grounded match Q&A.
            </p>
          </div>

          <div className="rounded-2xl bg-white/10 backdrop-blur border border-white/15 p-5 min-w-[240px]">
            {match ? (
              <>
                <p className="text-xs uppercase tracking-wider text-slate-300">{match.battingTeam} Batting</p>
                <p className="text-3xl font-extrabold mt-1">
                  {match.runs}/{match.wickets} <span className="text-base font-medium text-slate-300">({match.oversDisplay})</span>
                </p>
                {match.target && (
                  <p className="text-xs text-amber-300 mt-1">
                    Target {match.target} • Need {match.runsNeeded} off {match.ballsRemaining}
                  </p>
                )}
              </>
            ) : (
              <p className="text-sm text-slate-300">
                {isAuthenticated ? 'No match running yet.' : 'Sign in to see the live score.'}
              </p>
            )}
            <Link
              to="/match/demo"
              className="mt-4 w-full inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded-xl bg-pitch-500 hover:bg-pitch-600 text-white font-semibold text-sm transition"
            >
              Open Live Match Centre <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </section>

      <section className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <Radio className="w-6 h-6 text-pitch-600 mb-3" />
          <h2 className="font-bold text-base">STOMP Live Streaming</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Sub-second delivery updates with sequence-number gap detection and automatic reconnection recovery.
          </p>
        </div>
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <Trophy className="w-6 h-6 text-amber-500 mb-3" />
          <h2 className="font-bold text-base">Over Predictions</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Predict runs in the upcoming over (A: 0–5, B: 6–10, C: 11+) with server-enforced locks and live leaderboard.
          </p>
        </div>
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <div className="flex items-center gap-2 mb-3">
            <Sparkles className="w-6 h-6 text-pitch-600" />
            <MessageSquare className="w-5 h-5 text-slate-400" />
          </div>
          <h2 className="font-bold text-base">Gemini AI & Fan Chat</h2>
          <p className="text-sm text-slate-500 dark:text-slate-400 mt-1">
            Async AI commentary, DB-verified Ask the Match answers, and rate-limited moderated fan chat.
          </p>
        </div>
      </section>
    </div>
  );
}
