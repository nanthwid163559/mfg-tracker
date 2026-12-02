import { useState, type DragEvent } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api';
import { useToast } from '../components/Toast';
import { formatQty, timeAgo } from '../format';
import { usePolling } from '../hooks/usePolling';
import type { BoardColumn, Order } from '../types';

export function BoardPage() {
  const { data: columns, error, reload } = usePolling(api.board, 4000);
  const toast = useToast();
  const [dragging, setDragging] = useState<{ order: Order; fromIndex: number } | null>(null);
  const [overIndex, setOverIndex] = useState<number | null>(null);
  const [busyId, setBusyId] = useState<number | null>(null);

  async function advance(order: Order) {
    setBusyId(order.id);
    try {
      const updated = await api.advance(order.id);
      toast(`${updated.orderNo} → ${updated.currentStep ?? 'Completed'}`);
    } catch (e) {
      toast(e instanceof Error ? e.message : 'Failed', 'error');
    } finally {
      setBusyId(null);
      reload();
    }
  }

  const canDropOn = (index: number) => dragging !== null && index === dragging.fromIndex + 1;

  function onDrop(e: DragEvent, index: number) {
    e.preventDefault();
    setOverIndex(null);
    if (dragging && canDropOn(index)) advance(dragging.order);
    setDragging(null);
  }

  if (error && !columns) return <div className="panel error-panel">Cannot load board: {error}</div>;
  if (!columns) return <div className="muted">Loading…</div>;

  return (
    <>
      <div className="page-head">
        <h1>Production board</h1>
        <p className="muted">
          Drag a card to the <b>next</b> column or press <b>Advance</b>. Resources for a step are
          consumed when the order enters it.
        </p>
      </div>

      <div className="board">
        {columns.map((col, index) => {
          const full = col.step?.capacity != null && col.orders.length >= col.step.capacity;
          const dropClass = dragging
            ? canDropOn(index) ? (overIndex === index ? 'drop-over' : 'drop-ok') : 'drop-no'
            : '';
          return (
            <section key={col.key}
                     className={`column ${col.kind.toLowerCase()} ${dropClass}`}
                     onDragOver={(e) => { if (canDropOn(index)) { e.preventDefault(); setOverIndex(index); } }}
                     onDragLeave={() => setOverIndex((i) => (i === index ? null : i))}
                     onDrop={(e) => onDrop(e, index)}>
              <ColumnHeader col={col} index={index} full={full} />

              {col.orders.map((o) => (
                <OrderCard key={o.id} order={o}
                           next={columns[index + 1]}
                           busy={busyId === o.id}
                           onAdvance={() => advance(o)}
                           onDragStart={() => setDragging({ order: o, fromIndex: index })}
                           onDragEnd={() => { setDragging(null); setOverIndex(null); }} />
              ))}
              {col.orders.length === 0 && <div className="empty">No orders</div>}
            </section>
          );
        })}
      </div>
    </>
  );
}

function ColumnHeader({ col, index, full }: { col: BoardColumn; index: number; full: boolean }) {
  const cap = col.step?.capacity;
  return (
    <header className="col-head">
      <div className="col-title">
        <span>{col.kind === 'STEP' ? `${index}. ${col.title}` : col.title}</span>
        <span className={`count ${full ? 'full' : ''}`}
              title={cap != null ? `Capacity: ${cap} orders at a time` : 'No capacity limit'}>
          {col.orders.length}{cap != null ? ` / ${cap}` : ''}
        </span>
      </div>
      {col.step && col.step.requirements.length > 0 && (
        <div className="req-chips" title="Resources consumed per unit when an order enters this step">
          {col.step.requirements.map((r) => (
            <span key={r.resourceCode} className="chip">{r.resourceName} {formatQty(r.perUnit)} {r.unit}</span>
          ))}
        </div>
      )}
    </header>
  );
}

interface CardProps {
  order: Order;
  next: BoardColumn | undefined;
  busy: boolean;
  onAdvance: () => void;
  onDragStart: () => void;
  onDragEnd: () => void;
}

function OrderCard({ order, next, busy, onAdvance, onDragStart, onDragEnd }: CardProps) {
  const closed = order.status === 'COMPLETED' || order.status === 'CANCELLED';

  const cost = next?.step?.requirements
    .map((r) => `${r.resourceName} ${formatQty(r.perUnit * order.quantity)} ${r.unit}`)
    .join(', ');
  const label = order.status === 'PENDING' ? 'Start ▶' : next?.kind === 'COMPLETED' ? 'Finish ✓' : 'Advance ▶';

  const blocked = order.blockedReason;

  return (
    <article className={`ticket ${busy ? 'busy' : ''} ${blocked ? 'blocked' : ''}`}
             draggable={!closed && !busy && !blocked}
             onDragStart={(e) => { e.dataTransfer.effectAllowed = 'move'; onDragStart(); }}
             onDragEnd={onDragEnd}>
      <div className="ticket-top">
        <Link className="ticket-no" to={`/orders/${order.id}`}>{order.orderNo}</Link>
        <span className="muted small">{timeAgo(order.updatedAt)}</span>
      </div>
      <div className="ticket-name">{order.productName}</div>
      <div className="muted small">Qty {order.quantity}</div>
      {!closed && next && (
        <>
          <button className="btn small-btn" disabled={busy || !!blocked} onClick={onAdvance}
                  title={blocked ?? (cost ? `Will consume: ${cost}` : `Move to ${next.title}`)}>
            {busy ? '…' : label}
          </button>
          {blocked
            ? <div className="blocked-reason small">⚠ {blocked}</div>
            : cost && <div className="cost small muted">Next: {cost}</div>}
        </>
      )}
    </article>
  );
}
