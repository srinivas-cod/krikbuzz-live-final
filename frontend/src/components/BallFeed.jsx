import React from 'react';

function pillClass(d) {
  if (d.wicket) return 'ball-pill wicket';
  if (d.extraType === 'WIDE' || d.extraType === 'NO_BALL') return 'ball-pill extra';
  if (d.runsOffBat === 6) return 'ball-pill six';
  if (d.runsOffBat === 4) return 'ball-pill four';
  return 'ball-pill';
}

function pillText(d) {
  if (d.wicket) return 'W';
  if (d.extraType === 'WIDE') return `${d.totalRuns}wd`;
  if (d.extraType === 'NO_BALL') return `${d.totalRuns}nb`;
  if (d.extraType === 'BYE') return `${d.totalRuns}b`;
  if (d.extraType === 'LEG_BYE') return `${d.totalRuns}lb`;
  return String(d.runsOffBat);
}

export default function BallFeed({ deliveries, onReplay }) {
  const ordered = [...deliveries].sort((a, b) => b.sequence - a.sequence);

  return (
    <div className="card">
      <h3>
        <span>Ball-by-Ball Commentary</span>
        <button type="button" className="secondary" onClick={onReplay} style={{ padding: '4px 10px', fontSize: '0.75rem' }}>
          Replay Missed
        </button>
      </h3>
      {ordered.length === 0 ? (
        <div className="muted">No deliveries recorded yet.</div>
      ) : (
        <div className="ball-list">
          {ordered.map((d) => (
            <div className="ball-item" key={d.id || d.sequence}>
              <div className={pillClass(d)}>{pillText(d)}</div>
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                  <strong>{d.overBallLabel} • Seq #{d.sequence}</strong>
                  <span className="muted">{d.commentarySource}</span>
                </div>
                <div>{d.commentary}</div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
