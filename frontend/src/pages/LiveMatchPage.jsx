import { useCallback, useEffect, useRef, useState } from 'react';
import Scoreboard from '../components/match/Scoreboard';
import BallFeed from '../components/match/BallFeed';
import ScorecardTabs from '../components/match/ScorecardTabs';
import PredictionPanel from '../components/predictions/PredictionPanel';
import LeaderboardTable from '../components/predictions/LeaderboardTable';
import FanChatPanel from '../components/chat/FanChatPanel';
import AskMatchPanel from '../components/ai/AskMatchPanel';
import InningsSummaryPanel from '../components/ai/InningsSummaryPanel';
import { ErrorBanner, LoadingSkeleton } from '../components/common/StateViews';
import { useAuth } from '../context/AuthContext';
import { useConnectionStatus } from '../context/ConnectionContext';
import { apiFetch } from '../services/api';
import { createStompClient, mergeBallsDescending } from '../services/wsClient';

export default function LiveMatchPage() {
  const { token, isAuthenticated } = useAuth();
  const { setStatus: setConnectionStatus } = useConnectionStatus();

  const [leftTab, setLeftTab] = useState('feed');
  const [match, setMatch] = useState(null);
  const [scorecard, setScorecard] = useState(null);
  const [balls, setBalls] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [chatMessages, setChatMessages] = useState([]);
  const [summaries, setSummaries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const lastSeqRef = useRef(0);
  const recoveringRef = useRef(false);

  const loadScorecard = useCallback(async () => {
    try {
      const sc = await apiFetch('/api/matches/demo/scorecard');
      const formatted = {};
      sc.innings?.forEach((inn) => {
        formatted[`innings${inn.inningsNumber}`] = {
          title: `${inn.battingTeam} — ${inn.totalRuns}/${inn.wickets} (${inn.oversDisplay} ov)`,
          batters: inn.batters.map((b) => ({
            name: b.name,
            status: b.dismissed ? 'out' : b.onStrike ? 'batting *' : 'not out',
            runs: b.runs,
            balls: b.balls,
            fours: b.fours,
            sixes: b.sixes,
            sr: b.strikeRate.toFixed(1),
          })),
          bowlers: inn.bowlers.map((bw) => ({
            name: bw.name,
            overs: bw.overs,
            maidens: 0,
            runs: bw.runs,
            wickets: bw.wickets,
            econ: bw.economy.toFixed(2),
          })),
        };
      });
      setScorecard(formatted);
      localStorage.setItem('krikbuzz_last_scorecard', JSON.stringify(formatted));
    } catch {
      // Offline fallback: restore last-saved scorecard from localStorage
      try {
        const cached = localStorage.getItem('krikbuzz_last_scorecard');
        if (cached) setScorecard(JSON.parse(cached));
      } catch {}
    }
  }, []);

  const recoverBallsAfter = useCallback(async (afterSeq) => {
    if (recoveringRef.current) return;
    recoveringRef.current = true;
    try {
      const missed = await apiFetch(`/api/matches/demo/balls?after=${afterSeq}&limit=200`);
      if (Array.isArray(missed) && missed.length > 0) {
        setBalls((prev) => mergeBallsDescending(prev, missed));
        const maxSeq = Math.max(...missed.map((b) => b.sequenceNumber));
        if (maxSeq > lastSeqRef.current) {
          lastSeqRef.current = maxSeq;
        }
      }
    } catch {
      // Will retry on next reconnect or gap
    } finally {
      recoveringRef.current = false;
    }
  }, []);

  const loadInitialMatch = useCallback(async () => {
    if (!isAuthenticated) {
      setLoading(false);
      setError('Sign in to connect to the live match WebSocket stream.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const live = await apiFetch('/api/matches/demo');
      setMatch(live);
      const initialBalls = await apiFetch('/api/matches/demo/balls?after=0&limit=100');
      if (Array.isArray(initialBalls) && initialBalls.length > 0) {
        setBalls(mergeBallsDescending([], initialBalls));
        lastSeqRef.current = Math.max(...initialBalls.map((b) => b.sequenceNumber));
      } else {
        lastSeqRef.current = live.latestSequenceNumber || 0;
      }
      await loadScorecard();
      const [lb, chat, sums] = await Promise.all([
        apiFetch('/api/leaderboard'),
        apiFetch('/api/matches/demo/chat?limit=50'),
        apiFetch('/api/matches/demo/summaries').catch(() => []),
      ]);
      setLeaderboard(lb.topEntries || []);
      setChatMessages(Array.isArray(chat) ? chat : []);
      setSummaries(Array.isArray(sums) ? sums : []);
    } catch (err) {
      setError(err.message || 'Unable to load live match data.');
    } finally {
      setLoading(false);
    }
  }, [isAuthenticated, loadScorecard]);

  useEffect(() => {
    loadInitialMatch();
  }, [loadInitialMatch]);

  useEffect(() => {
    if (!isAuthenticated || !token) {
      setConnectionStatus('OFFLINE');
      return;
    }

    const client = createStompClient({
      token,
      onStatusChange: setConnectionStatus,
      onConnect: (stomp) => {
        // On (re)connect, recover any balls missed while offline
        recoverBallsAfter(lastSeqRef.current);

        stomp.subscribe('/topic/match/demo', (frame) => {
          const event = JSON.parse(frame.body);

          if (event.type === 'BALL_DELIVERED') {
            const incomingBall = event.ball;
            const incomingSeq = incomingBall.sequenceNumber;

            // Detect sequence gap and backfill immediately
            if (lastSeqRef.current > 0 && incomingSeq > lastSeqRef.current + 1) {
              recoverBallsAfter(lastSeqRef.current);
            }

            setBalls((prev) => mergeBallsDescending(prev, [incomingBall]));
            if (incomingSeq > lastSeqRef.current) {
              lastSeqRef.current = incomingSeq;
            }
            if (event.scoreboard) {
              setMatch({ ...event.scoreboard, lastOutcome: incomingBall.outcome });
            }
            if (
              incomingBall.outcome === 'WICKET' &&
              typeof Notification !== 'undefined' &&
              Notification.permission === 'granted'
            ) {
              new Notification('WICKET! — Krikbuzz Live', {
                body: `${incomingBall.batterName} dismissed by ${incomingBall.bowlerName}`,
              });
            }
          } else if (event.type === 'COMMENTARY_UPDATED') {
            setBalls((prev) =>
              prev.map((b) =>
                b.sequenceNumber === event.sequenceNumber
                  ? { ...b, commentaryText: event.commentaryText, commentarySource: 'AI' }
                  : b
              )
            );
          } else if (event.type === 'MATCH_RESET') {
            setBalls([]);
            lastSeqRef.current = 0;
            loadInitialMatch();
          } else if (event.type === 'MATCH_ENDED' || event.type === 'INNINGS_ENDED') {
            loadInitialMatch();
          } else if (event.type === 'SIMULATOR_STATUS' && event.status) {
            setMatch((prev) =>
              prev
                ? {
                    ...prev,
                    simulatorStatus: event.status.status,
                    simulatorPhase: event.status.phase,
                    tickIntervalMs: event.status.tickIntervalMs,
                  }
                : prev
            );
          }
        });

        stomp.subscribe('/topic/match/demo/leaderboard', (frame) => {
          const event = JSON.parse(frame.body);
          if (event.type === 'LEADERBOARD_UPDATED' && Array.isArray(event.topEntries)) {
            setLeaderboard(event.topEntries);
          }
        });

        stomp.subscribe('/topic/match/demo/chat', (frame) => {
          const event = JSON.parse(frame.body);
          if (event.type === 'CHAT_MESSAGE' && event.message) {
            setChatMessages((prev) => {
              if (prev.some((m) => m.id === event.message.id)) return prev;
              return [...prev, event.message];
            });
          }
        });
      },
    });

    client.activate();
    return () => {
      client.deactivate();
      setConnectionStatus('OFFLINE');
    };
  }, [isAuthenticated, token, setConnectionStatus, recoverBallsAfter, loadInitialMatch]);

  useEffect(() => {
    if (leftTab === 'scorecard' && isAuthenticated) {
      loadScorecard();
    }
  }, [leftTab, isAuthenticated, loadScorecard]);

  if (loading) {
    return <LoadingSkeleton label="Connecting to live match centre..." />;
  }

  return (
    <div className="space-y-6">
      <ErrorBanner message={error} onRetry={loadInitialMatch} />

      {match && <Scoreboard match={match} />}

      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
        <div className="lg:col-span-7 space-y-4">
          <div className="flex gap-2 border-b border-slate-200 dark:border-slate-800 pb-2">
            <button
              onClick={() => setLeftTab('feed')}
              className={`px-4 py-2 rounded-xl text-sm font-semibold transition ${
                leftTab === 'feed'
                  ? 'bg-pitch-600 text-white'
                  : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              Ball-by-Ball
            </button>
            <button
              onClick={() => setLeftTab('scorecard')}
              className={`px-4 py-2 rounded-xl text-sm font-semibold transition ${
                leftTab === 'scorecard'
                  ? 'bg-pitch-600 text-white'
                  : 'text-slate-600 dark:text-slate-300 hover:bg-slate-100 dark:hover:bg-slate-800'
              }`}
            >
              Full Scorecard
            </button>
          </div>

          {leftTab === 'feed' ? (
            <BallFeed balls={balls} />
          ) : (
            <ScorecardTabs scorecard={scorecard} />
          )}
        </div>

        <div className="lg:col-span-5 space-y-4">
          <PredictionPanel
            inningsNumber={match?.inningsNumber || 1}
            overNumber={match?.predictionOpenOver || 1}
            isLocked={!match?.predictionOpenOver}
          />
          <AskMatchPanel />
          <InningsSummaryPanel summaries={summaries} />
          <FanChatPanel messages={chatMessages} />
          <LeaderboardTable entries={leaderboard} />
        </div>
      </div>
    </div>
  );
}
