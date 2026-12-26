import { useEffect, useState } from 'react';
import { Play, Pause, RotateCcw, Gauge, ShieldAlert } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { apiFetch } from '../services/api';
import { ErrorBanner } from '../components/common/StateViews';

export default function AdminDashboardPage() {
  const { user } = useAuth();
  const [simStatus, setSimStatus] = useState('STOPPED');
  const [simPhase, setSimPhase] = useState('IDLE');
  const [speedMs, setSpeedMs] = useState(2500);
  const [activeMatchLabel, setActiveMatchLabel] = useState('India vs Australia');
  const [lastAction, setLastAction] = useState('Ready.');
  const [error, setError] = useState('');

  useEffect(() => {
    if (user?.role !== 'ADMIN') return;
    apiFetch('/api/matches/demo')
      .then((m) => {
        setSimStatus(m.simulatorStatus);
        setSimPhase(m.simulatorPhase);
        setSpeedMs(m.tickIntervalMs);
        setActiveMatchLabel(`${m.teamA} vs ${m.teamB} (#${m.internalMatchId})`);
      })
      .catch(() => {
        // Match not created yet until simulator starts
      });
  }, [user]);

  const callControl = async (endpoint, label) => {
    setError('');
    try {
      const res = await apiFetch(endpoint, { method: 'POST' });
      setSimStatus(res.status);
      setSimPhase(res.phase);
      setSpeedMs(res.tickIntervalMs);
      setLastAction(label);
    } catch (err) {
      setError(err.message || 'Control action failed.');
    }
  };

  const handleSpeedChange = async (intervalMs) => {
    setSpeedMs(intervalMs);
    setError('');
    try {
      const res = await apiFetch('/api/admin/simulator/speed', {
        method: 'PUT',
        body: JSON.stringify({ intervalMs }),
      });
      setSpeedMs(res.tickIntervalMs);
      setLastAction(`Delivery speed updated to ${res.tickIntervalMs}ms.`);
    } catch (err) {
      setError(err.message || 'Failed to update speed.');
    }
  };

  if (user?.role !== 'ADMIN') {
    return (
      <div className="max-w-lg mx-auto mt-10 rounded-2xl border border-amber-300 dark:border-amber-800 bg-amber-50 dark:bg-amber-950/40 p-6 text-center space-y-2">
        <ShieldAlert className="w-8 h-8 mx-auto text-amber-600" />
        <h1 className="text-lg font-bold">Admin Access Required</h1>
        <p className="text-sm text-slate-600 dark:text-slate-300">
          Sign in with an ADMIN account to control the match simulator.
        </p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Admin Simulator Dashboard</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Control the singleton match simulator and monitor live match state.
        </p>
      </div>

      <ErrorBanner message={error} />

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <p className="text-xs uppercase tracking-wider text-slate-400">Simulator Status</p>
          <p className="text-xl font-extrabold mt-1 text-pitch-600">{simStatus}</p>
          <p className="text-xs text-slate-400 mt-0.5">Phase: {simPhase}</p>
        </div>
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <p className="text-xs uppercase tracking-wider text-slate-400">Delivery Interval</p>
          <p className="text-xl font-extrabold mt-1">{speedMs} ms</p>
        </div>
        <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
          <p className="text-xs uppercase tracking-wider text-slate-400">Active Match</p>
          <p className="text-xl font-extrabold mt-1">{activeMatchLabel}</p>
        </div>
      </div>

      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5 space-y-5">
        <h2 className="text-base font-bold">Controls</h2>
        <div className="flex flex-wrap gap-3">
          <button
            onClick={() => callControl('/api/admin/simulator/start', 'Simulator started.')}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-pitch-600 text-white text-sm font-semibold hover:bg-pitch-700"
          >
            <Play className="w-4 h-4" /> Start / Resume
          </button>
          <button
            onClick={() => callControl('/api/admin/simulator/pause', 'Simulator paused.')}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-amber-500 text-white text-sm font-semibold hover:bg-amber-600"
          >
            <Pause className="w-4 h-4" /> Pause
          </button>
          <button
            onClick={() => callControl('/api/admin/simulator/reset', 'Match reset to a fresh demo match.')}
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-red-600 text-white text-sm font-semibold hover:bg-red-700"
          >
            <RotateCcw className="w-4 h-4" /> Reset Match
          </button>
        </div>

        <div className="pt-4 border-t border-slate-100 dark:border-slate-800 space-y-2">
          <label className="flex items-center gap-2 text-sm font-semibold">
            <Gauge className="w-4 h-4 text-pitch-600" />
            Delivery Speed: {speedMs} ms (500ms – 3000ms)
          </label>
          <input
            type="range"
            min={500}
            max={3000}
            step={250}
            value={speedMs}
            onChange={(e) => handleSpeedChange(Number(e.target.value))}
            className="w-full max-w-md accent-pitch-600"
          />
        </div>

        <p className="text-xs text-slate-500 dark:text-slate-400">Last action: {lastAction}</p>
      </div>
    </div>
  );
}
