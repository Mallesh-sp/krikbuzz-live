import { useState } from 'react';
import { MessageSquare, Send } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { Link } from 'react-router-dom';
import { apiFetch } from '../../services/api';

function formatTime(ts) {
  if (!ts) return '';
  try {
    return new Date(ts).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  } catch {
    return String(ts);
  }
}

export default function FanChatPanel({ messages = [] }) {
  const { isAuthenticated } = useAuth();
  const [text, setText] = useState('');
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  const handleSend = async (e) => {
    e.preventDefault();
    setError('');
    const trimmed = text.trim();
    if (!trimmed || sending) return;

    setSending(true);
    try {
      await apiFetch('/api/matches/demo/chat', {
        method: 'POST',
        body: JSON.stringify({ content: trimmed }),
      });
      setText('');
    } catch (err) {
      if (err.status === 429) {
        setError('Slow down! Max 5 messages per 10 seconds (HTTP 429).');
      } else if (err.status === 422) {
        setError('Message blocked by moderation filter (HTTP 422).');
      } else {
        setError(err.message || 'Could not send message.');
      }
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-4 flex flex-col h-80">
      <div className="flex items-center justify-between mb-3">
        <div className="flex items-center gap-2">
          <MessageSquare className="w-4 h-4 text-pitch-600" />
          <h3 className="text-sm font-bold">Fan Chat</h3>
        </div>
        <span className="text-[11px] text-slate-400">Moderated • Max 5 / 10s</span>
      </div>

      <div className="flex-1 overflow-y-auto space-y-2 pr-1 text-sm">
        {messages.length === 0 ? (
          <p className="text-xs text-slate-400 text-center py-6">No messages yet. Say hello!</p>
        ) : (
          messages.map((m) => (
            <div key={m.id} className="rounded-lg bg-slate-50 dark:bg-slate-800/60 px-3 py-2">
              <div className="flex items-center justify-between text-[11px] text-slate-400 mb-0.5">
                <span className="font-semibold text-slate-700 dark:text-slate-200">{m.username}</span>
                <span>{formatTime(m.createdAt)}</span>
              </div>
              <p className="text-slate-700 dark:text-slate-200 break-words">{m.content}</p>
            </div>
          ))
        )}
      </div>

      {error && <p className="text-xs text-red-500 mt-1">{error}</p>}

      {isAuthenticated ? (
        <form onSubmit={handleSend} className="mt-3 flex gap-2">
          <input
            type="text"
            value={text}
            onChange={(e) => setText(e.target.value)}
            maxLength={300}
            placeholder="Share your thoughts..."
            className="flex-1 rounded-xl border border-slate-200 dark:border-slate-700 bg-transparent px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-pitch-500"
          />
          <button
            type="submit"
            disabled={sending}
            className="px-3.5 py-2 rounded-xl bg-pitch-600 text-white hover:bg-pitch-700 disabled:opacity-60 transition flex items-center gap-1 text-sm font-semibold"
          >
            <Send className="w-4 h-4" />
          </button>
        </form>
      ) : (
        <div className="mt-3 text-xs text-center text-slate-500">
          <Link to="/login" className="text-pitch-600 font-semibold hover:underline">Sign in</Link> to join fan chat.
        </div>
      )}
    </div>
  );
}
