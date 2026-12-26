import { useState } from 'react';
import { Sparkles, Send, Loader2, Mic } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { Link } from 'react-router-dom';
import { apiFetch } from '../../services/api';

export default function AskMatchPanel() {
  const { isAuthenticated } = useAuth();
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [listening, setListening] = useState(false);

  const SpeechRecognition = typeof window !== 'undefined'
    ? window.SpeechRecognition || window.webkitSpeechRecognition
    : null;

  const handleVoiceInput = () => {
    if (!SpeechRecognition || listening) return;
    const recognition = new SpeechRecognition();
    recognition.lang = 'en-US';
    recognition.interimResults = false;
    recognition.onstart = () => setListening(true);
    recognition.onend = () => setListening(false);
    recognition.onerror = () => setListening(false);
    recognition.onresult = (event) => {
      const transcript = event.results?.[0]?.[0]?.transcript;
      if (transcript) setQuestion(transcript);
    };
    recognition.start();
  };

  const handleAsk = async (e) => {
    e.preventDefault();
    const trimmed = question.trim();
    if (!trimmed || loading) return;
    setError('');
    setLoading(true);
    try {
      const res = await apiFetch('/api/matches/demo/ask', {
        method: 'POST',
        body: JSON.stringify({ question: trimmed }),
      });
      setAnswer(res.answer);
    } catch (err) {
      if (err.status === 429) {
        setError('Rate limit reached: max 5 questions per 30 seconds (HTTP 429).');
      } else {
        setError(err.message || 'Could not answer your question right now.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-4 space-y-3">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <Sparkles className="w-4 h-4 text-pitch-600" />
          <h3 className="text-sm font-bold">Ask the Match</h3>
        </div>
        <span className="text-[11px] text-slate-400">Fact-grounded AI</span>
      </div>

      {isAuthenticated ? (
        <>
          <form onSubmit={handleAsk} className="flex gap-2">
            <input
              type="text"
              value={question}
              onChange={(e) => setQuestion(e.target.value)}
              maxLength={250}
              placeholder="e.g. Who is top scorer? How many sixes?"
              className="flex-1 rounded-xl border border-slate-200 dark:border-slate-700 bg-transparent px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-pitch-500"
            />
            {SpeechRecognition && (
              <button
                type="button"
                onClick={handleVoiceInput}
                title="Ask with voice"
                className={`px-3 py-2 rounded-xl border text-sm transition ${
                  listening
                    ? 'border-red-500 text-red-500 animate-pulse'
                    : 'border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
                }`}
              >
                <Mic className="w-4 h-4" />
              </button>
            )}
            <button
              type="submit"
              disabled={loading}
              className="px-3.5 py-2 rounded-xl bg-slate-900 dark:bg-pitch-600 text-white hover:opacity-90 disabled:opacity-60 transition flex items-center gap-1 text-sm font-semibold"
            >
              {loading ? <Loader2 className="w-4 h-4 animate-spin" /> : <Send className="w-4 h-4" />}
            </button>
          </form>
          {error && <p className="text-xs text-red-500">{error}</p>}
          {answer && (
            <div className="rounded-xl bg-pitch-50 dark:bg-pitch-950/30 border border-pitch-200 dark:border-pitch-900 p-3 text-sm text-slate-800 dark:text-slate-200">
              {answer}
            </div>
          )}
        </>
      ) : (
        <p className="text-xs text-slate-500">
          <Link to="/login" className="text-pitch-600 font-semibold hover:underline">Sign in</Link> to ask AI questions about live match stats.
        </p>
      )}
    </div>
  );
}
