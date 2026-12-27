import React from 'react';

export default function Scoreboard({ match, wsStatus }) {
  if (!match) return null;

  return (
    <div className="card">
      <div className="score-hero">
        <div>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center', marginBottom: 6 }}>
            <span className={`badge ${match.status === 'LIVE' ? 'live' : match.status === 'COMPLETED' ? 'info' : 'warn'}`}>
              {match.status}
            </span>
            <span className="badge">Innings {match.currentInnings} / 2</span>
            <span className={`badge ${wsStatus === 'connected' ? 'live' : wsStatus === 'error' ? 'danger' : 'warn'}`}>
              WS: {wsStatus}
            </span>
          </div>
          <h2 style={{ fontSize: '1.25rem', marginBottom: 2 }}>{match.title}</h2>
          <div className="muted">{match.venue} • {match.totalOvers} Overs</div>
        </div>
        <div style={{ textAlign: 'right' }}>
          <div className="score-big">
            {match.battingTeam} {match.currentRuns}/{match.currentWickets}
          </div>
          <div className="muted">
            Overs: {match.currentOvers} • CRR: {match.currentRunRate.toFixed(2)}
            {match.target != null && ` • Target: ${match.target}`}
          </div>
        </div>
      </div>

      {match.resultSummary && (
        <div className="success-box" style={{ marginTop: 12, marginBottom: 0 }}>
          <strong>Result:</strong> {match.resultSummary}
        </div>
      )}

      <div className="score-meta">
        <span><strong>Striker:</strong> {match.striker}*</span>
        <span><strong>Non-Striker:</strong> {match.nonStriker}</span>
        <span><strong>Bowler:</strong> {match.currentBowler}</span>
        <span><strong>Last Seq:</strong> #{match.lastSequence}</span>
      </div>
    </div>
  );
}
