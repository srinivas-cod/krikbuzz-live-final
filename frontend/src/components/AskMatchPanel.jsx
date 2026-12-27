import React, { useState } from 'react';
import { api } from '../api';

export default function AskMatchPanel({ matchId }) {
  const [question, setQuestion] = useState('');
  const [response, setResponse] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const ask = async (qText) => {
    const q = (qText ?? question).trim();
    if (!q) return;
    setError('');
    setLoading(true);
    try {
      const res = await api.askMatch(matchId, q);
      setResponse(res);
      setQuestion(q);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>
        <span>Ask the Match</span>
        <span className="badge info">Grounded Stats</span>
      </h3>

      <div className="tabs">
        {['What is the score?', 'How many boundaries?', 'Any wickets?', 'What is the run rate?'].map((preset) => (
          <button key={preset} type="button" className="secondary" style={{ fontSize: '0.75rem', padding: '4px 8px' }} onClick={() => ask(preset)}>
            {preset}
          </button>
        ))}
      </div>

      {error && <div className="error-box">{error}</div>}

      <form onSubmit={(e) => { e.preventDefault(); ask(); }} className="row" style={{ marginBottom: 10 }}>
        <input
          placeholder="Ask about score, wickets, extras, boundaries..."
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
        />
        <button type="submit" disabled={loading}>
          {loading ? '...' : 'Ask'}
        </button>
      </form>

      {response && (
        <div style={{ background: 'var(--surface-2)', padding: 10, borderRadius: 8, border: '1px solid var(--border)' }}>
          <div style={{ marginBottom: 6 }}>{response.answer}</div>
          <div className="muted" style={{ fontSize: '0.72rem' }}>Source: {response.source}</div>
          <ul style={{ margin: '6px 0 0 16px', padding: 0 }} className="muted">
            {response.groundedFacts.map((f, i) => <li key={i}>{f}</li>)}
          </ul>
        </div>
      )}
    </div>
  );
}
