import type {
  BoardColumn, Consumption, Order, OrderDetail, Resource, StatusSummary, Step,
} from './types';

export class ApiError extends Error {
  constructor(message: string, readonly status: number) {
    super(message);
  }
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...init,
  });
  if (!res.ok) {
    const body = await res.json().catch(() => null);
    const message = body?.detail ?? body?.message ?? `Request failed (${res.status})`;
    throw new ApiError(message, res.status);
  }
  return res.json() as Promise<T>;
}

export const api = {
  overview: () => request<StatusSummary>('/overview'),
  board: () => request<BoardColumn[]>('/board'),
  steps: () => request<Step[]>('/steps'),
  orders: () => request<Order[]>('/orders'),
  order: (id: number) => request<OrderDetail>(`/orders/${id}`),
  createOrder: (productName: string, quantity: number) =>
    request<Order>('/orders', { method: 'POST', body: JSON.stringify({ productName, quantity }) }),
  advance: (id: number) => request<Order>(`/orders/${id}/advance`, { method: 'POST' }),
  resources: () => request<Resource[]>('/resources'),
  recentConsumption: () => request<Consumption[]>('/resources/consumption'),
};
