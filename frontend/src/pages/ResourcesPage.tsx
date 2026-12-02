import { Link } from 'react-router-dom';
import { api } from '../api';
import { ResourceBar } from '../components/ResourceBar';
import { formatQty, formatTime } from '../format';
import { usePolling } from '../hooks/usePolling';

const TYPE_LABEL = { MATERIAL: 'Material', MACHINE_TIME: 'Machine time', LABOUR: 'Labour' } as const;

export function ResourcesPage() {
  const { data, error } = usePolling(() => Promise.all([api.resources(), api.recentConsumption()]), 5000);

  if (error && !data) return <div className="panel error-panel">Cannot load resources: {error}</div>;
  if (!data) return <div className="muted">Loading…</div>;
  const [resources, recent] = data;

  return (
    <>
      <div className="page-head"><h1>Resources</h1></div>
      <section className="panel">
        <table>
          <thead>
            <tr><th>Code</th><th>Name</th><th>Type</th><th className="r">Initial</th><th className="r">Used</th>
              <th className="r">Available</th><th style={{ width: 200 }}>Usage</th></tr>
          </thead>
          <tbody>
            {resources.map((r) => (
              <tr key={r.id}>
                <td className="mono">{r.code}</td>
                <td>{r.name}</td>
                <td className="small">{TYPE_LABEL[r.type]}</td>
                <td className="r">{formatQty(r.initial)}</td>
                <td className="r">{formatQty(r.used)}</td>
                <td className="r"><b>{formatQty(r.available)}</b> <span className="small muted">{r.unit}</span></td>
                <td><ResourceBar percent={r.usedPercent} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section className="panel">
        <h2>Recent consumption</h2>
        <table>
          <thead><tr><th>Time</th><th>Order</th><th>Step</th><th>Resource</th><th className="r">Qty</th></tr></thead>
          <tbody>
            {recent.map((c) => (
              <tr key={c.id}>
                <td className="small muted">{formatTime(c.consumedAt)}</td>
                <td><Link to={`/orders/${c.orderId}`}>{c.orderNo}</Link></td>
                <td>{c.step}</td>
                <td>{c.resource}</td>
                <td className="r">{formatQty(c.quantity)} {c.unit}</td>
              </tr>
            ))}
            {recent.length === 0 && <tr><td colSpan={5} className="muted">No consumption yet</td></tr>}
          </tbody>
        </table>
      </section>
    </>
  );
}
