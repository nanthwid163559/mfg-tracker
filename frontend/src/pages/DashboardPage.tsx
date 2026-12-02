import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import { ResourceBar } from '../components/ResourceBar';
import { StatusBadge } from '../components/StatusBadge';
import { formatQty, formatTime } from '../format';
import { usePolling } from '../hooks/usePolling';
import type { OrderStatus } from '../types';

export function DashboardPage() {
  const { data, error } = usePolling(
    () => Promise.all([api.overview(), api.board(), api.resources(), api.orders()]),
    5000,
  );
  const [search, setSearch] = useState('');
  const [status, setStatus] = useState<OrderStatus | 'ALL'>('ALL');

  const filtered = useMemo(() => {
    if (!data) return [];
    const q = search.trim().toLowerCase();
    return data[3].filter((o) =>
      (status === 'ALL' || o.status === status) &&
      (!q || o.orderNo.toLowerCase().includes(q) || o.productName.toLowerCase().includes(q)));
  }, [data, search, status]);

  if (error && !data) return <div className="panel error-panel">Cannot load dashboard: {error}</div>;
  if (!data) return <div className="muted">Loading…</div>;
  const [summary, columns, resources] = data;
  const maxInColumn = Math.max(1, ...columns.map((c) => c.orders.length));
  const lowStock = resources.filter((r) => r.usedPercent >= 80);

  return (
    <>
      <div className="page-head"><h1>Overview</h1></div>

      <section className="cards">
        <SummaryCard label="Total orders" value={summary.total} />
        <SummaryCard label="Pending" value={summary.pending} />
        <SummaryCard label="In progress" value={summary.inProgress} accent="blue" />
        <SummaryCard label="Completed" value={summary.completed} accent="green" />
      </section>

      {lowStock.length > 0 && (
        <div className="hint warn">⚠️ Low stock: {lowStock.map((r) => `${r.name} (${r.usedPercent}% used)`).join(', ')}</div>
      )}

      <div className="grid2">
        <section className="panel">
          <h2>Pipeline <Link className="small" to="/board">open board →</Link></h2>
          <div className="pipeline">
            {columns.map((c) => (
              <div key={c.key} className="pipe">
                <div className="pipe-bar">
                  <div style={{ height: `${(c.orders.length / maxInColumn) * 100}%` }} />
                </div>
                <div className="pipe-num">{c.orders.length}</div>
                <div className="pipe-title">{c.title}</div>
                {c.step?.capacity != null && <div className="muted small">cap {c.step.capacity}</div>}
              </div>
            ))}
          </div>
        </section>

        <section className="panel">
          <h2>Resources <Link className="small" to="/resources">details →</Link></h2>
          {resources.map((r) => (
            <div key={r.id} className="res-row">
              <span>{r.name}</span>
              <ResourceBar percent={r.usedPercent} />
              <span className="small muted r">{formatQty(r.available)} {r.unit} left</span>
            </div>
          ))}
        </section>
      </div>

      <section className="panel">
        <div className="table-head">
          <h2>All orders</h2>
          <div className="filters">
            <input placeholder="Search order or product…" value={search} onChange={(e) => setSearch(e.target.value)} />
            <select value={status} onChange={(e) => setStatus(e.target.value as OrderStatus | 'ALL')}>
              <option value="ALL">All statuses</option>
              <option value="PENDING">Pending</option>
              <option value="IN_PROGRESS">In progress</option>
              <option value="COMPLETED">Completed</option>
            </select>
          </div>
        </div>
        <table>
          <thead>
            <tr><th>Order</th><th>Product</th><th className="r">Qty</th><th>Status</th><th>Current step</th><th>Updated</th></tr>
          </thead>
          <tbody>
            {filtered.map((o) => (
              <tr key={o.id}>
                <td><Link to={`/orders/${o.id}`}>{o.orderNo}</Link></td>
                <td>{o.productName}</td>
                <td className="r">{o.quantity}</td>
                <td><StatusBadge status={o.status} /></td>
                <td>{o.currentStep ?? '—'}</td>
                <td className="small muted">{formatTime(o.updatedAt)}</td>
              </tr>
            ))}
            {filtered.length === 0 && <tr><td colSpan={6} className="muted">No matching orders</td></tr>}
          </tbody>
        </table>
      </section>
    </>
  );
}

function SummaryCard({ label, value, accent }: { label: string; value: number; accent?: 'blue' | 'green' }) {
  return (
    <div className={`card ${accent ?? ''}`}>
      <div className="label">{label}</div>
      <div className="num">{value}</div>
    </div>
  );
}
