import React, { useState } from 'react';
import { api } from '../api';

export default function ChatPanel({ matchId, user, messages, onOpenAuth }) {
  const [text, setText] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const send = async (e) => {
    e.preventDefault();
    if (!user) { onOpenAuth(); return; }
    if (!text.trim()) return;
    setError('');
    setLoading(true);
    try {
      await api.sendChat(matchId, text.trim());
      setText('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="card">
      <h3>
        <span>Live Match Chat</span>
        <span className="badge">AI Moderated • 5/10s</span>
      </h3>

      {error && <div className="error-box">{error}</div>}

      <div className="chat-list">
        {messages.length === 0 ? (
          <div className="muted">No messages yet. Say hello!</div>
        ) : (
          messages.map((m) => (
            <div key={m.id} className={`chat-item ${m.moderationStatus}`}>
              <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 2 }}>
                <strong>{m.username} <span className="muted">({m.role})</span></strong>
                {m.moderationStatus !== 'APPROVED' && (
                  <span className={`badge ${m.moderationStatus === 'BLOCKED' ? 'danger' : 'warn'}`}>
                    {m.moderationStatus}
                  </span>
                )}
              </div>
              <div>{m.text}</div>
              {m.moderationReason && <div className="muted" style={{ fontSize: '0.72rem' }}>{m.moderationReason}</div>}
            </div>
          ))
        )}
      </div>

      <form onSubmit={send} className="row">
        <input
          placeholder={user ? 'Type a message...' : 'Login to join chat'}
          value={text}
          onChange={(e) => setText(e.target.value)}
          maxLength={300}
        />
        <button type="submit" disabled={loading}>
          {loading ? '...' : 'Send'}
        </button>
      </form>
    </div>
  );
}
