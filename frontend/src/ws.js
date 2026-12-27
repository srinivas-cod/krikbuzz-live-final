export function connectMatchSocket({ matchId, afterSeq = 0, onMessage, onStatus }) {
  const envWs = (import.meta.env.VITE_WS_URL || '').replace(/\/$/, '');
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
  const host = window.location.host;
  const base = envWs || `${protocol}//${host}`;
  const url = `${base}/ws?matchId=${encodeURIComponent(matchId)}&since=${afterSeq}`;

  let ws;
  let closedByUser = false;

  const open = () => {
    onStatus?.('connecting');
    ws = new WebSocket(url);

    ws.onopen = () => onStatus?.('connected');

    ws.onmessage = (evt) => {
      try {
        const msg = JSON.parse(evt.data);
        onMessage?.(msg);
      } catch {
        // ignore malformed frames
      }
    };

    ws.onerror = () => onStatus?.('error');

    ws.onclose = () => {
      onStatus?.('disconnected');
      if (!closedByUser) {
        setTimeout(() => {
          if (!closedByUser) open();
        }, 3000);
      }
    };
  };

  open();

  return {
    close: () => {
      closedByUser = true;
      if (ws && ws.readyState === WebSocket.OPEN) {
        ws.close();
      }
    }
  };
}
