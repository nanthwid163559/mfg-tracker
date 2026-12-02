# Manufacturing Process Tracker (Prototype)

Track production orders through a multi-step process and monitor resource consumption.

- **Backend:** Java 17+ · Spring Boot 3.5 · Spring Data JPA · H2 (in-memory) · JUnit 5
- **Frontend:** React 19 · TypeScript · Vite · React Router (no UI framework, plain CSS)

## Quick start

**Windows:** double-click `run.bat`. It checks Java, downloads Maven if needed, then builds and starts the app.

**Any OS — Java 17+ and Maven**
```bash
mvn spring-boot:run
```

**Docker (no Java needed)**
```bash
docker build -t mfg-tracker .
docker run -p 8080:8080 mfg-tracker
```

Open http://localhost:8080. Sample data (a steel-furniture factory) is loaded automatically.

> The first build downloads Node into `frontend/node` and npm packages. This takes a few minutes and only happens once.
> You don't need to install Node yourself.

Run backend tests: `mvn test`

## Frontend development (hot reload)

```bash
mvn spring-boot:run -Dskip.npm -Dskip.installnodenpm   # terminal 1: API on :8080
cd frontend && npm install && npm run dev               # terminal 2: UI on :5173
```
Vite proxies `/api` to `:8080`, so no CORS setup is needed.

## Features

| Page | What you can do |
|---|---|
| **Dashboard** `/` | Status totals, pipeline chart per step, resource levels with low-stock warning, searchable/filterable order table |
| **Board** `/board` | Kanban board: **drag a card to the next column** or press **Advance**. Valid drop targets are highlighted. Each card shows what the next step will consume, or **why it is blocked** (short stock / full step) — checked by the same rule the server uses |
| **Order detail** `/orders/:id` | Progress stepper, timeline (audit trail), resources consumed with totals |
| **Resources** `/resources` | Stock per resource (initial / used / available) and recent consumption log |
| **New order** dialog | Live estimate of total resources needed for the whole process, with a warning if stock is short |

All pages refresh automatically every 4–5 seconds. Errors from business rules (for example insufficient resources or a full step) appear as toast messages.

## REST API

| Method | Path | Description |
|---|---|---|
| GET | `/api/overview` | Order counts by status |
| GET | `/api/board` | Kanban columns with orders |
| GET | `/api/steps` | Steps with per-unit resource requirements |
| GET | `/api/orders` | All orders |
| GET | `/api/orders/{id}` | Order + timeline + consumption |
| POST | `/api/orders` | Create `{ "productName": "Chair", "quantity": 3 }` |
| POST | `/api/orders/{id}/advance` | Move to next step (rule violation → `422`) |
| GET | `/api/resources` | Resource stock |
| GET | `/api/resources/consumption` | Recent consumption log |

Errors use RFC 7807 Problem Details (`{ "detail": "..." }`).
H2 console: `/h2-console` (JDBC URL `jdbc:h2:mem:mfg`, user `sa`).

## Domain model

```
ProcessStep ──< StepResourceRequirement >── Resource
     ▲                                          ▲
     │ currentStep                              │
ProductionOrder ──< ResourceConsumption >───────┘
     │
     └──< OrderEvent   (audit trail)
```

## Business rules
1. Orders move one step at a time, in sequence (no skipping, no going back).
2. A step may have a **capacity** (max concurrent orders).
3. Resources are consumed **when an order enters a step**: `quantityPerUnit × order.quantity`.
4. If any resource is short, nothing is consumed and the order stays where it is (all-or-nothing transaction).
5. Advancing from the last step completes the order.
6. Every change is logged as an `OrderEvent`; every consumption is logged as a `ResourceConsumption`.
7. Optimistic locking (`@Version`) prevents double consumption when two users advance at the same time.

The rules live in one place in the backend (`OrderService.plan`). `advance` uses it to apply a move, and `blockedReason` uses the same logic to tell the UI in advance why an order can't move. The frontend never decides; it only guides the user, for example by highlighting the valid drop target.

## Project structure
```
├── frontend/                React app (built into the jar by Maven)
│   └── src/
│       ├── api.ts           all REST calls in one place
│       ├── types.ts         TypeScript types matching backend DTOs
│       ├── hooks/           usePolling (auto refresh)
│       ├── components/      Layout, Toast, NewOrderDialog, StatusBadge, ResourceBar
│       └── pages/           Dashboard, Board, OrderDetail, Resources
└── src/main/java/com/example/mfgtracker
    ├── domain/              entities + enums (the model)
    ├── repository/          Spring Data JPA interfaces
    ├── service/             OrderService (commands + rules), QueryService (read models → DTOs)
    ├── web/api/             REST controller, DTOs, exception handler
    ├── web/spa/             forwards UI routes to index.html
    ├── config/              DataSeeder (sample data)
    └── exception/           BusinessRuleException, NotFoundException
```

## Known limitations / next steps
- Cancel order, restock resources, and configure steps/resources from the UI
- Persistent DB (PostgreSQL + Flyway) instead of in-memory H2
- Authentication and roles (operator vs. manager)
- Push updates (WebSocket/SSE) instead of polling
- Frontend tests (Vitest + Testing Library)
- Order number generation is not concurrency-safe (use a DB sequence)
- Rejected advance attempts are not recorded in the timeline (would need a separate transaction)
