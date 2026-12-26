import { useEffect, useState } from 'react';
import { Trophy, Lock } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { Link } from 'react-router-dom';
import { apiFetch } from '../../services/api';

const BUCKETS = [
  { id: 'A', label: '0–5 runs', desc: 'Tight over' },
  { id: 'B', label: '6–10 runs', desc: 'Balanced over' },
  { id: 'C', label: '11+ runs', desc: 'Big over' },
];

export default function PredictionPanel({ inningsNumber = 1, overNumber = 1, isLocked = false }) {
  const { isAuthenticated } = useAuth();
  const [selected, setSelected] = useState(null);
  const [submitted, setSubmitted] = useState(null);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  // Reset local selection when the open over advances
  useEffect(() => {
    setSelected(null);
    setSubmitted(null);
    setError('');
  }, [inningsNumber, overNumber]);

  const handleSubmit = async (bucketId) => {
    if (!isAuthenticated || isLocked || submitted || submitting) return;
    setError('');
    setSubmitting(true);
    try {
      await apiFetch('/api/matches/demo/predictions', {
        method: 'POST',
        body: JSON.stringify({ inningsNumber, overNumber, bucket: bucketId }),
      });
      setSelected(bucketId);
      setSubmitted(bucketId);
    } catch (err) {
      setError(err.message || 'Could not submit prediction.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-4 space-y-3">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <Trophy className="w-4 h-4 text-amber-500" />
          <h3 className="text-sm font-bold">
            Predict Innings {inningsNumber} • Over {overNumber}
          </h3>
        </div>
        <span className="text-[11px] font-medium text-slate-400">
          Exact: +10 • Adjacent: +3
        </span>
      </div>

      {!isAuthenticated ? (
        <div className="rounded-xl bg-slate-50 dark:bg-slate-800/60 p-3 text-xs text-slate-600 dark:text-slate-300 flex items-center justify-between">
          <span>Sign in to predict next over runs.</span>
          <Link to="/login" className="font-semibold text-pitch-600 hover:underline">Login</Link>
        </div>
      ) : (
        <div className="grid grid-cols-3 gap-2">
          {BUCKETS.map((b) => {
            const isChosen = submitted === b.id || selected === b.id;
            return (
              <button
                key={b.id}
                disabled={isLocked || Boolean(submitted) || submitting}
                onClick={() => handleSubmit(b.id)}
                className={`p-3 rounded-xl border text-left transition ${
                  isChosen
                    ? 'border-pitch-600 bg-pitch-50 dark:bg-pitch-950/40'
                    : 'border-slate-200 dark:border-slate-700 hover:border-pitch-500 disabled:opacity-60'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="text-sm font-extrabold text-pitch-700 dark:text-pitch-400">Bucket {b.id}</span>
                  {isLocked && <Lock className="w-3.5 h-3.5 text-slate-400" />}
                </div>
                <p className="text-xs font-semibold mt-1">{b.label}</p>
                <p className="text-[11px] text-slate-400">{b.desc}</p>
              </button>
            );
          })}
        </div>
      )}

      {error && <p className="text-xs text-red-500">{error}</p>}

      {submitted && (
        <p className="text-xs font-medium text-pitch-700 dark:text-pitch-400">
          Prediction locked for Over {overNumber}: Bucket {submitted}. Results settle at over end.
        </p>
      )}
    </div>
  );
}
