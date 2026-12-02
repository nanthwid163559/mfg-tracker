import { useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { api } from '../api';
import { StatusBadge } from '../components/StatusBadge';
import { useToast } from '../components/Toast';
import { formatQty, formatTime } from '../format';
import { usePolling } from '../hooks/usePolling';

export function OrderDetailPage() {
  const id = Number(useParams().id);
  const { data, error, reload } = usePolling(() => Promise.all([api.order(id), api.steps()]), 5000);
  const [busy, setBusy] = useState(false);
  const toast = useToast();

  async function advance() {
    setBusy(true);
    try {
      const o = await api.advance(id);
      toast(`${o.orderNo} → ${o.currentStep ?? 'Completed'}`);
    } catch (e) {
      toast(e instanceof Error ? e.message : 'Failed', 'error');
    } finally {
      setBusy(false);
      reload();
    }
  }

  if (error && !data) return <div className="panel error-panel">{error} — <Link to="/">back to dashboard</Link></div>;
  if (!data) return <div className="muted">Loading…</div>;
  const [{ order, events, consumption }, steps] = data;

  const currentIndex = order.status === 'COMPLETED'
    ? steps.length
    : steps.findIndex((s) => s.id === order.currentStepId);
  const closed = order.status === 'COMPLETED' || order.status === 'CANCELLED';

  const totals = new Map<string, { qty: number; unit: string }>();
  consumption.forEach((c) => {
    const t = totals.get(c.resource) ?? { qty: 0, unit: c.unit };
    t.qty += c.quantity;
    totals.set(c.resource, t);
  });

  return (
    <>
      <div className="page-head">
        <Link to="/board" className="small">← Board</Link>
        <h1>{order.orderNo} <StatusBadge status={order.status} /></h1>
        <p><b>{order.productName}</b> · Qty {order.quantity} · Created {formatTime(order.createdAt)}</p>
      </div>

      <section className="panel">
        <ol className="stepper">
          {steps.map((s, i) => (
            <li key={s.id} className={i < currentIndex ? 'done' : i === currentIndex ? 'current' : ''}>
              <span className="dot">{i < currentIndex ? '✓' : i + 1}</span>
              <span>{s.name}</span>
            </li>
          ))}
          <li className={order.status === 'COMPLETED' ? 'done' : ''}>
            <span className="dot">★</span><span>Completed</span>
          </li>
        </ol>
        {!closed && (
          <div className="advance-row">
            <button className="btn primary" disabled={busy || !!order.blockedReason} onClick={advance}>
              {busy ? 'Working…' : order.status === 'PENDING' ? 'Start production ▶' : 'Advance to next step ▶'}
            </button>
            {order.blockedReason && <span className="blocked-reason">⚠ {order.blockedReason}</span>}
          </div>
        )}
      </section>

      <div className="grid2">
        <section className="panel">
          <h2>Timeline</h2>
          <ul className="timeline">
            {events.map((e) => (
              <li key={e.id} className={`ev-${e.type}`}>
                <span className="small muted">{formatTime(e.occurredAt)}</span>
                <span>{e.message}</span>
              </li>
            ))}
          </ul>
        </section>

        <section className="panel">
          <h2>Resources consumed</h2>
          <table>
            <thead><tr><th>Step</th><th>Resource</th><th className="r">Qty</th></tr></thead>
            <tbody>
              {consumption.map((c) => (
                <tr key={c.id}><td>{c.step}</td><td>{c.resource}</td><td className="r">{formatQty(c.quantity)} {c.unit}</td></tr>
              ))}
              {consumption.length === 0 && <tr><td colSpan={3} className="muted">Nothing consumed yet</td></tr>}
            </tbody>
            {totals.size > 0 && (
              <tfoot>
                {[...totals.entries()].map(([name, t]) => (
                  <tr key={name}><td>Total</td><td>{name}</td><td className="r"><b>{formatQty(t.qty)} {t.unit}</b></td></tr>
                ))}
              </tfoot>
            )}
          </table>
        </section>
      </div>
    </>
  );
}
