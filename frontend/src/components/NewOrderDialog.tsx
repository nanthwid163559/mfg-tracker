import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import { formatQty } from '../format';
import type { Resource, Step } from '../types';
import { useToast } from './Toast';

export function NewOrderDialog({ onClose, onCreated }: { onClose: () => void; onCreated?: () => void }) {
  const [productName, setProductName] = useState('');
  const [quantity, setQuantity] = useState(1);
  const [submitting, setSubmitting] = useState(false);
  const [steps, setSteps] = useState<Step[]>([]);
  const [resources, setResources] = useState<Resource[]>([]);
  const toast = useToast();
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([api.steps(), api.resources()]).then(([s, r]) => { setSteps(s); setResources(r); });
  }, []);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && onClose();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onClose]);

  const estimate = useMemo(() => {
    const total = new Map<string, { name: string; unit: string; need: number }>();
    for (const s of steps) {
      for (const r of s.requirements) {
        const cur = total.get(r.resourceCode) ?? { name: r.resourceName, unit: r.unit, need: 0 };
        cur.need += r.perUnit * (quantity || 0);
        total.set(r.resourceCode, cur);
      }
    }
    return [...total.entries()].map(([code, v]) => {
      const available = resources.find((x) => x.code === code)?.available ?? 0;
      return { code, ...v, available, enough: available >= v.need };
    });
  }, [steps, resources, quantity]);

  const valid = productName.trim().length > 0 && quantity >= 1;
  const shortages = estimate.filter((e) => !e.enough);

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!valid) return;
    setSubmitting(true);
    try {
      const order = await api.createOrder(productName.trim(), quantity);
      toast(`Created ${order.orderNo}`);
      onCreated?.();
      onClose();
      navigate('/board');
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Failed to create order', 'error');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="overlay" onMouseDown={onClose}>
      <form className="dialog" onMouseDown={(e) => e.stopPropagation()} onSubmit={submit}>
        <h2>New order</h2>

        <label>
          Product name
          <input autoFocus value={productName} maxLength={120}
                 placeholder="e.g. Steel chair - Model A"
                 onChange={(e) => setProductName(e.target.value)} />
        </label>

        <label>
          Quantity
          <input type="number" min={1} value={quantity}
                 onChange={(e) => setQuantity(Math.max(0, Number(e.target.value)))} />
        </label>

        <div className="estimate">
          <div className="estimate-title">Estimated resources for the whole process</div>
          {estimate.length === 0 && <div className="muted small">Loading…</div>}
          {estimate.map((e) => (
            <div key={e.code} className={`estimate-row ${e.enough ? '' : 'short'}`}>
              <span>{e.name}</span>
              <span>{formatQty(e.need)} / {formatQty(e.available)} {e.unit}</span>
            </div>
          ))}
          {shortages.length > 0 && (
            <div className="hint warn">
              Not enough stock to finish every step — the order can be created, but will be
              blocked at the step that needs {shortages.map((s) => s.name).join(', ')}.
            </div>
          )}
        </div>

        <p className="muted small">The order starts in <b>Pending</b>. Start it from the board when ready.</p>

        <div className="dialog-actions">
          <button type="button" className="btn" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn primary" disabled={!valid || submitting}>
            {submitting ? 'Creating…' : 'Create order'}
          </button>
        </div>
      </form>
    </div>
  );
}
