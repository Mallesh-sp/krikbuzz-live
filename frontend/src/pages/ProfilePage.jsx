import { useEffect, useState } from 'react';
import { useAuth } from '../context/AuthContext';
import { apiFetch } from '../services/api';
import { Link } from 'react-router-dom';
import { EmptyState, LoadingSkeleton } from '../components/common/StateViews';

export default function ProfilePage() {
  const { user, isAuthenticated } = useAuth();
  const [predictions, setPredictions] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!isAuthenticated) return;
    setLoading(true);
    apiFetch('/api/predictions/me')
      .then((data) => setPredictions(Array.isArray(data) ? data : []))
      .catch(() => setPredictions([]))
      .finally(() => setLoading(false));
  }, [isAuthenticated]);

  if (!isAuthenticated) {
    return (
      <div className="max-w-md mx-auto mt-10 rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-6 text-center space-y-3">
        <p className="text-sm text-slate-500">Sign in to view your profile and prediction history.</p>
        <Link to="/login" className="inline-block px-4 py-2 rounded-xl bg-pitch-600 text-white text-sm font-semibold">
          Sign In
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold">{user.username}</h1>
          <p className="text-sm text-slate-500">{user.email} • Role: {user.role}</p>
        </div>
        <div className="px-4 py-2.5 rounded-xl bg-pitch-50 dark:bg-pitch-950/40 border border-pitch-200 dark:border-pitch-800">
          <p className="text-xs text-slate-500">Total Points</p>
          <p className="text-2xl font-extrabold text-pitch-700 dark:text-pitch-400">{user.totalPoints ?? 0}</p>
        </div>
      </div>

      <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-5">
        <h2 className="text-base font-bold mb-3">Prediction History</h2>
        {loading ? (
          <LoadingSkeleton label="Loading prediction history..." />
        ) : predictions.length === 0 ? (
          <EmptyState title="No predictions yet" description="Predict upcoming overs in the Live Match Centre." />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-slate-400 border-b border-slate-100 dark:border-slate-800">
                  <th className="py-2">Match</th>
                  <th className="py-2">Over</th>
                  <th className="py-2">Predicted</th>
                  <th className="py-2">Actual</th>
                  <th className="py-2 text-right">Points</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 dark:divide-slate-800">
                {predictions.map((p) => (
                  <tr key={p.id}>
                    <td className="py-2.5 font-medium">Match #{p.matchId}</td>
                    <td className="py-2.5">Over {p.overNumber}</td>
                    <td className="py-2.5 font-semibold">Bucket {p.predictedBucket}</td>
                    <td className="py-2.5 text-slate-500">
                      {p.actualBucket ? `Bucket ${p.actualBucket} (${p.actualRuns} runs)` : p.status}
                    </td>
                    <td className="py-2.5 text-right font-bold text-pitch-600">+{p.pointsAwarded}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
