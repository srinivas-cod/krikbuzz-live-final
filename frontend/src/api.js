const API_BASE = (import.meta.env.VITE_API_URL || '').replace(/\/$/, '') + '/api';

export function getToken() {
  return localStorage.getItem('kb_token');
}

export function setAuth(authData) {
  localStorage.setItem('kb_token', authData.token);
  const u = authData.user || authData;
  localStorage.setItem('kb_user', JSON.stringify({
    userId: u.id || u.userId,
    username: u.name || u.username,
    email: u.email,
    role: u.role
  }));
}

export function getSavedUser() {
  try {
    const raw = localStorage.getItem('kb_user');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function clearAuth() {
  localStorage.removeItem('kb_token');
  localStorage.removeItem('kb_user');
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const text = await res.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }
  if (!res.ok) {
    throw new Error(data?.message || data?.error || text || `Request failed (${res.status})`);
  }
  return data;
}

export const api = {
  signup: (body) => request('/auth/signup', { method: 'POST', body: JSON.stringify(body) }),
  login: (body) => request('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  me: () => request('/auth/me'),

  listMatches: () => request('/matches'),
  getMatch: (id) => request(`/matches/${id}`),
  getDeliveries: (id, afterSeq = 0) => request(`/matches/${id}/deliveries?afterSeq=${afterSeq}`),
  createMatch: (body) => request('/matches', { method: 'POST', body: JSON.stringify(body) }),
  recordDelivery: (id, body) => request(`/matches/${id}/deliveries`, { method: 'POST', body: JSON.stringify(body) }),
  updateStatus: (id, body) => request(`/matches/${id}/status`, { method: 'PATCH', body: JSON.stringify(body) }),
  startSecondInnings: (id, body) => request(`/matches/${id}/innings/second`, { method: 'POST', body: JSON.stringify(body) }),

  submitPrediction: (id, body) => request(`/matches/${id}/predictions`, { method: 'POST', body: JSON.stringify(body) }),
  myPredictions: (id) => request(`/matches/${id}/predictions/me`),
  leaderboard: (id) => request(`/matches/${id}/leaderboard`),

  getChat: (id) => request(`/matches/${id}/chat`),
  sendChat: (id, text) => request(`/matches/${id}/chat`, { method: 'POST', body: JSON.stringify({ text }) }),

  askMatch: (id, question) => request(`/matches/${id}/ask`, { method: 'POST', body: JSON.stringify({ question }) })
};
