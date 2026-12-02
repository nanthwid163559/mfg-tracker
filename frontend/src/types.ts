export type OrderStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export interface Order {
  id: number;
  orderNo: string;
  productName: string;
  quantity: number;
  status: OrderStatus;
  currentStepId: number | null;
  currentStep: string | null;
  createdAt: string;
  updatedAt: string;
  completedAt: string | null;

  blockedReason: string | null;
}

export interface Requirement {
  resourceCode: string;
  resourceName: string;
  unit: string;
  perUnit: number;
}

export interface Step {
  id: number;
  code: string;
  name: string;
  sequence: number;
  capacity: number | null;
  requirements: Requirement[];
}

export interface BoardColumn {
  key: string;
  kind: 'PENDING' | 'STEP' | 'COMPLETED';
  title: string;
  step: Step | null;
  orders: Order[];
}

export interface Resource {
  id: number;
  code: string;
  name: string;
  type: 'MATERIAL' | 'MACHINE_TIME' | 'LABOUR';
  unit: string;
  initial: number;
  used: number;
  available: number;
  usedPercent: number;
}

export interface Consumption {
  id: number;
  orderId: number;
  orderNo: string;
  step: string;
  resource: string;
  unit: string;
  quantity: number;
  consumedAt: string;
}

export interface OrderEvent {
  id: number;
  type: 'CREATED' | 'STEP_ENTERED' | 'COMPLETED' | 'BLOCKED';
  fromStep: string | null;
  toStep: string | null;
  message: string;
  occurredAt: string;
}

export interface OrderDetail {
  order: Order;
  events: OrderEvent[];
  consumption: Consumption[];
}

export interface StatusSummary {
  pending: number;
  inProgress: number;
  completed: number;
  total: number;
}
