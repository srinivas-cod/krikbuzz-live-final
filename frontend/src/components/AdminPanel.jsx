import React, { useState } from 'react';
import { api } from '../api';

export default function AdminPanel({ match, onMatchCreated, onUpdated }) {
  const [runsOffBat, setRunsOffBat] = useState(0);
  const [extraType, setExtraType] = useState('NONE');
  const [extraRuns, setExtraRuns] = useState(0);
  const [wicket, setWicket] = useState(false);
  const [wicketType, setWicketType] = useState('CAUGHT');
  const [nextBatsman, setNextBatsman] = useState('');
  const [nextBowler, setNextBowler] = useState('');
  const [error, setError] = useState('');
  const [msg, setMsg] = useState('');
  const [loading, setLoading] = useState(false);

  const [newTitle, setNewTitle] = useState('');
  const [teamA, setTeamA] = useState('IND');
  const [teamB, setTeamB] = useState('PAK');
  const [venue, setVenue] = useState('Eden Gardens');
  const [overs, setOvers] = useState(5);

  const recordBall = async (override = {}) => {
    setError('');
    setMsg('');
    setLoading(true);
    try {
      const payload = {
        runsOffBat: Number(override.runsOffBat ?? runsOffBat),
        extraType: override.extraType ?? extraType,
        extraRuns: Number(override.extraRuns ?? extraRuns),
        wicket: Boolean(override.wicket ?? wicket),
        wicketType: (override.wicket ?? wicket) ? wicketType : null,
        dismissedPlayer: (override.wicket ?? wicket) ? match.striker : null,
        nextBatsman: nextBatsman || null,
        nextBowler: nextBowler || null,
        batsman: match.striker,
        bowler: match.currentBowler
      };
      const d = await api.recordDelivery(match.id, payload);
      setMsg(`Recorded ${d.overBallLabel} (Seq #${d.sequence})`);
      setWicket(false);
      setExtraType('NONE');
      setExtraRuns(0);
      setNextBatsman('');
      onUpdated();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const startSecond = async () => {
    setError('');
    setMsg('');
    try {
      await api.startSecondInnings(match.id, {
        striker: `${match.teamB} Opener 1`,
        nonStriker: `${match.teamB} Opener 2`,
        openingBowler: `${match.teamA} Bowler 1`
      });
      setMsg('Second innings started!');
      onUpdated();
    } catch (err) {
      setError(err.message);
    }
  };

  const createMatch = async (e) => {
    e.preventDefault();
    setError('');
    setMsg('');
    try {
      const created = await api.createMatch({
        title: newTitle || `${teamA} vs ${teamB} Live`,
        teamA,
        teamB,
        venue,
        totalOvers: Number(overs),
        striker: `${teamA} Opener 1`,
        nonStriker: `${teamA} Opener 2`,
        openingBowler: `${teamB} Bowler 1`
      });
      setNewTitle('');
      onMatchCreated(created);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="card" style={{ borderColor: '#065f46' }}>
      <h3>
        <span>Admin Scoring Controls</span>
        <span className="badge live">ROLE_ADMIN</span>
      </h3>

      {error && <div className="error-box">{error}</div>}
      {msg && <div className="success-box">{msg}</div>}

      <div className="muted" style={{ marginBottom: 6 }}>Quick Ball Actions</div>
      <div className="tabs">
        {[0, 1, 2, 3, 4, 6].map((r) => (
          <button key={r} type="button" disabled={loading || match.status !== 'LIVE'} onClick={() => recordBall({ runsOffBat: r, extraType: 'NONE', extraRuns: 0, wicket: false })}>
            {r}
          </button>
        ))}
        <button type="button" className="secondary" disabled={loading || match.status !== 'LIVE'} onClick={() => recordBall({ runsOffBat: 0, extraType: 'WIDE', extraRuns: 1, wicket: false })}>
          WD
        </button>
        <button type="button" className="secondary" disabled={loading || match.status !== 'LIVE'} onClick={() => recordBall({ runsOffBat: 0, extraType: 'NO_BALL', extraRuns: 1, wicket: false })}>
          NB
        </button>
        <button type="button" className="danger" disabled={loading || match.status !== 'LIVE'} onClick={() => recordBall({ runsOffBat: 0, extraType: 'NONE', extraRuns: 0, wicket: true })}>
          WICKET
        </button>
      </div>

      <div className="grid-2" style={{ marginBottom: 8 }}>
        <input placeholder="Next batsman (on wicket)" value={nextBatsman} onChange={(e) => setNextBatsman(e.target.value)} />
        <input placeholder="Next bowler (end of over)" value={nextBowler} onChange={(e) => setNextBowler(e.target.value)} />
      </div>

      {match.status === 'INNINGS_BREAK' && (
        <button type="button" onClick={startSecond} style={{ width: '100%', marginBottom: 12 }}>
          Start 2nd Innings ({match.teamB} batting)
        </button>
      )}

      <hr style={{ borderColor: 'var(--border)', margin: '12px 0' }} />
      <div className="muted" style={{ marginBottom: 6 }}><strong>Create New Match</strong></div>
      <form onSubmit={createMatch} style={{ display: 'grid', gap: 8 }}>
        <input placeholder="Match Title" value={newTitle} onChange={(e) => setNewTitle(e.target.value)} />
        <div className="grid-3">
          <input placeholder="Team A" value={teamA} onChange={(e) => setTeamA(e.target.value)} required />
          <input placeholder="Team B" value={teamB} onChange={(e) => setTeamB(e.target.value)} required />
          <input type="number" min="1" max="50" value={overs} onChange={(e) => setOvers(e.target.value)} required />
        </div>
        <div className="row">
          <input placeholder="Venue" value={venue} onChange={(e) => setVenue(e.target.value)} required />
          <button type="submit" className="secondary" style={{ whiteSpace: 'nowrap' }}>Create</button>
        </div>
      </form>
    </div>
  );
}
