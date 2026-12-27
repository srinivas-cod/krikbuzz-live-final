import React, { useState } from 'react';
import { api } from '../api';

export default function PredictionPanel({ match, user, leaderboard, myPredictions, onRefresh, onOpenAuth }) {
  const defaultOver = Math.min(match.totalOvers, match.currentOverNumber + 1);
  const [overNumber, setOverNumber] = useState(defaultOver);
  const [bucket, setBucket] = useState('6-10');
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    if (!user) { onOpenAuth(); return; }
    setError('');
    setMsg('');
    setLoading(true);
    try {
      await api.submitPrediction(match.id, {
        innings: match.currentInnings,
        over: Number(overNumber),
        bucket
      });
      setMsg(`Prediction locked for Over ${overNumber} (${bucket})!`);
      onRefresh();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>
        <span>Over Prediction & Leaderboard</span>
        <span className="badge info">Next: Over {defaultOver}</span>
      </h3>

      {error && <div className="error-box">{error}</div>}
      {msg && <div className="success-box">{msg}</div>}

      <form onSubmit={submit} style={{ marginBottom: 12 }}>
        <div className="grid-2" style={{ marginBottom: 8 }}>
          <div>
            <label className="muted">Over # (Inn {match.currentInnings})</label>
            <input type="number" min="1" max={match.totalOvers} value={overNumber} onChange={(e) => setOverNumber(e.target.value)} />
          </div>
          <div>
            <label className="muted">Run Bucket</label>
            <select value={bucket} onChange={(e) => setBucket(e.target.value)}>
              <option value="0-5">0-5 runs</option>
              <option value="6-10">6-10 runs</option>
              <option value="11+">11+ runs</option>
            </select>
          </div>
        </div>
        <button type="submit" disabled={loading} style={{ width: '100%' }}>
          {user ? (loading ? 'Submitting...' : 'Lock In Prediction') : 'Login to Predict'}
        </button>
      </form>

      {myPredictions.length > 0 && (
        <div style={{ marginBottom: 12 }}>
          <div className="muted" style={{ marginBottom: 4 }}><strong>Your Predictions</strong></div>
          {myPredictions.map((p) => (
            <div key={p.id} className="muted" style={{ display: 'flex', justifyContent: 'space-between', padding: '2px 0' }}>
              <span>Inn {p.innings} Ov {p.overNumber}: {p.bucket}</span>
              <span>{p.settled ? `Actual ${p.actualBucket} (+${p.pointsAwarded} pts)` : 'Pending'}</span>
            </div>
          ))}
        </div>
      )}

      <div className="muted" style={{ marginBottom: 4 }}><strong>Live Leaderboard (10 exact / 3 adj)</strong></div>
      {leaderboard.length === 0 ? (
        <div className="muted">No settled predictions yet.</div>
      ) : (
        <table>
          <thead>
            <tr><th>#</th><th>Player</th><th>Pts</th><th>Exact</th></tr>
          </thead>
          <tbody>
            {leaderboard.map((row) => (
              <tr key={row.userId}>
                <td>{row.rank}</td>
                <td>{row.username}</td>
                <td><strong>{row.totalPoints}</strong></td>
                <td>{row.exactHits}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
