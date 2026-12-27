import React, { useState } from 'react';
import { api, setAuth } from '../api';

export default function AuthModal({ onClose, onSuccess }) {
  const [mode, setMode] = useState('login');
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = mode === 'login'
        ? await api.login({ email, password })
        : await api.signup({ email, password, name: username });
      setAuth(data);
      onSuccess(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h2 style={{ marginTop: 0 }}>{mode === 'login' ? 'Sign In' : 'Create Fan Account'}</h2>
        <div className="tabs">
          <button type="button" className={mode === 'login' ? '' : 'secondary'} onClick={() => setMode('login')}>
            Login
          </button>
          <button type="button" className={mode === 'signup' ? '' : 'secondary'} onClick={() => setMode('signup')}>
            Sign Up
          </button>
        </div>

        {error && <div className="error-box">{error}</div>}

        <form onSubmit={submit} style={{ display: 'grid', gap: 10 }}>
          {mode === 'signup' && (
            <input placeholder="Display Name" value={username} onChange={(e) => setUsername(e.target.value)} required />
          )}
          <input type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
          <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          <button type="submit" disabled={loading}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Login' : 'Sign Up'}
          </button>
        </form>

        <p className="muted" style={{ marginTop: 14, marginBottom: 4 }}>
          Seeded accounts:
        </p>
        <div className="row">
          <button type="button" className="secondary" style={{ flex: 1 }} onClick={() => { setMode('login'); setEmail('fan@krikbuzz.live'); setPassword('fan123'); }}>
            Fill Fan
          </button>
          <button type="button" className="secondary" style={{ flex: 1 }} onClick={() => { setMode('login'); setEmail('admin@krikbuzz.live'); setPassword('admin123'); }}>
            Fill Admin
          </button>
        </div>
      </div>
    </div>
  );
}
