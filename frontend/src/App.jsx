import React, { useEffect, useRef, useState } from 'react';
import { api, clearAuth, getSavedUser } from './api';
import { connectMatchSocket } from './ws';
import AuthModal from './components/AuthModal';
import Scoreboard from './components/Scoreboard';
import BallFeed from './components/BallFeed';
import PredictionPanel from './components/PredictionPanel';
import ChatPanel from './components/ChatPanel';
import AskMatchPanel from './components/AskMatchPanel';
import AdminPanel from './components/AdminPanel';

export default function App() {
  const [user, setUser] = useState(getSavedUser());
  const [showAuth, setShowAuth] = useState(false);

  const [matches, setMatches] = useState([]);
  const [selectedId, setSelectedId] = useState('');
  const [match, setMatch] = useState(null);
  const [deliveries, setDeliveries] = useState([]);
  const [chat, setChat] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [myPredictions, setMyPredictions] = useState([]);

  const [wsStatus, setWsStatus] = useState('disconnected');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const lastSeqRef = useRef(0);
  const wsRef = useRef(null);

  const loadMatches = async (preferId) => {
    try {
      const list = await api.listMatches();
      setMatches(list);
      const id = preferId || selectedId || list[0]?.id || '';
      setSelectedId(id);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const loadMatchData = async (id) => {
    if (!id) return;
    setError('');
    try {
      const [m, dels, msgs, lb] = await Promise.all([
        api.getMatch(id),
        api.getDeliveries(id),
        api.getChat(id),
        api.leaderboard(id)
      ]);
      setMatch(m);
      setDeliveries(dels);
      setChat(msgs);
      setLeaderboard(lb);
      lastSeqRef.current = dels.length > 0 ? dels[dels.length - 1].sequence : 0;

      if (user) {
        try {
          const mine = await api.myPredictions(id);
          setMyPredictions(mine);
        } catch {
          setMyPredictions([]);
        }
      } else {
        setMyPredictions([]);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadMatches();
  }, []);

  useEffect(() => {
    if (!selectedId) return;
    loadMatchData(selectedId);

    if (wsRef.current) wsRef.current.close();
    wsRef.current = connectMatchSocket({
      matchId: selectedId,
      afterSeq: 0,
      onStatus: setWsStatus,
      onMessage: (msg) => {
        if ((msg.type === 'ball' || msg.type === 'DELIVERY') && msg.data) {
          setDeliveries((prev) => {
            if (prev.some((d) => d.sequence === msg.data.sequence)) return prev;
            const next = [...prev, msg.data].sort((a, b) => a.sequence - b.sequence);
            lastSeqRef.current = next[next.length - 1].sequence;
            return next;
          });
          if (msg.match) setMatch(msg.match);
        } else if (msg.type === 'MATCH_UPDATE' && msg.match) {
          setMatch(msg.match);
        } else if (msg.type === 'CHAT' && msg.data) {
          setChat((prev) => (prev.some((c) => c.id === msg.data.id) ? prev : [...prev, msg.data]));
        } else if (msg.type === 'LEADERBOARD' && msg.data) {
          setLeaderboard(msg.data);
          if (user) {
            api.myPredictions(selectedId).then(setMyPredictions).catch(() => {});
          }
        }
      }
    });

    return () => {
      if (wsRef.current) wsRef.current.close();
    };
  }, [selectedId, user?.userId]);

  const handleReplay = async () => {
    if (!selectedId) return;
    const missed = await api.getDeliveries(selectedId, lastSeqRef.current);
    if (missed.length > 0) {
      setDeliveries((prev) => {
        const merged = [...prev];
        for (const d of missed) {
          if (!merged.some((x) => x.sequence === d.sequence)) merged.push(d);
        }
        merged.sort((a, b) => a.sequence - b.sequence);
        lastSeqRef.current = merged[merged.length - 1].sequence;
        return merged;
      });
    }
  };

  const logout = () => {
    clearAuth();
    setUser(null);
    setMyPredictions([]);
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="brand">
          <span className="brand-dot" />
          <span>Krikbuzz Live</span>
          <span className="badge info">AI Match Centre</span>
        </div>

        <div className="topbar-right">
          {matches.length > 0 && (
            <select
              value={selectedId}
              onChange={(e) => setSelectedId(e.target.value)}
              style={{ width: 'auto', minWidth: 220 }}
            >
              {matches.map((m) => (
                <option key={m.id} value={m.id}>{m.title}</option>
              ))}
            </select>
          )}
          {user ? (
            <>
              <span className="badge live">{user.username} ({user.role})</span>
              <button type="button" className="secondary" onClick={logout}>Logout</button>
            </>
          ) : (
            <button type="button" onClick={() => setShowAuth(true)}>Login / Sign Up</button>
          )}
        </div>
      </header>

      {error && <div className="error-box">{error}</div>}

      {loading ? (
        <div className="card">Loading match centre...</div>
      ) : !match ? (
        <div className="card">No matches available yet. Login as Admin to create one.</div>
      ) : (
        <div className="grid-main">
          <div>
            <Scoreboard match={match} wsStatus={wsStatus} />
            {user?.role === 'ADMIN' && (
              <AdminPanel
                match={match}
                onMatchCreated={(created) => loadMatches(created.id)}
                onUpdated={() => loadMatchData(selectedId)}
              />
            )}
            <BallFeed deliveries={deliveries} onReplay={handleReplay} />
            <AskMatchPanel matchId={match.id} />
          </div>

          <div>
            <PredictionPanel
              match={match}
              user={user}
              leaderboard={leaderboard}
              myPredictions={myPredictions}
              onRefresh={() => loadMatchData(selectedId)}
              onOpenAuth={() => setShowAuth(true)}
            />
            <ChatPanel
              matchId={match.id}
              user={user}
              messages={chat}
              onOpenAuth={() => setShowAuth(true)}
            />
          </div>
        </div>
      )}

      {showAuth && (
        <AuthModal
          onClose={() => setShowAuth(false)}
          onSuccess={(authData) => {
            const u = authData.user || authData;
            setUser({
              userId: u.id || u.userId,
              username: u.name || u.username,
              email: u.email,
              role: u.role
            });
            setShowAuth(false);
          }}
        />
      )}
    </div>
  );
}
