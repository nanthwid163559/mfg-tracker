# Manufacturing Process Tracker: Summary

## 1. Requirements
A factory runs orders through a fixed sequence of steps. Each step can work on several orders at once and consumes materials, machine time and labour. Today it is hard to see where each order is and how much has been used. The prototype must let a user create orders and advance them step by step, see the orders currently at each step, observe resource consumption as work progresses, and get an overview of all orders.

## 2. From requirements to functional specification
| Requirement | Functional specification |
|---|---|
| Create & advance orders | Create order (product, quantity). An order starts in *Pending* and can only move to the **next** step. Leaving the last step marks it *Completed*. |
| Orders at each step | Kanban board with one column per step plus Pending and Completed. Move a card by drag-and-drop or the Advance button. |
| Resource consumption | Each step has a per-unit recipe (e.g. Cutting: 3 kg steel, 0.2 machine-hr, 0.3 man-hr per unit). Entering a step consumes `recipe × quantity`, logged per order and step. |
| Overview | Dashboard: totals by status, orders per step, stock levels with low-stock colours, searchable order list. |
| Traceability (implied) | Every change is stored as an event, so each order has a timeline and a consumption breakdown. |

**Assumptions:** resources are consumed when an order *enters* a step. A step may have a capacity limit. Orders cannot skip or go back. A move succeeds only if every required resource is available; otherwise nothing is consumed. Stock is not replenished in this prototype.

## 3. Software design
- **Stack:** Spring Boot 3.5 (Java 17), Spring Data JPA, H2 in-memory DB; React 19 + TypeScript + Vite. Maven builds the frontend into the same jar, so one command runs everything.
- **Domain:** `ProcessStep`, `Resource`, `StepResourceRequirement` (recipe), `ProductionOrder`, plus append-only `ResourceConsumption` and `OrderEvent` for the audit trail.
- **One source of truth for rules:** `OrderService.plan()` decides the next step and checks status, sequence, capacity and stock. `advance()` applies the plan in a single transaction (all-or-nothing). `blockedReason()` reuses the same plan, so the UI can show *why* an order is blocked before the user tries. Screen and server can never disagree.
- **Command/query split:** `OrderService` changes state; `QueryService` returns DTOs for the UI. Entities are never exposed through the API.
- **Safety:** optimistic locking (`@Version`) prevents double consumption; rule violations return HTTP 422 with a readable message.
- **Testing:** service tests cover sequencing, consumption, insufficient stock, full capacity, completion, history and the blocked-reason check.

## 4. Simplified user manual
1. Run `run.bat` (Windows) or `mvn spring-boot:run`, then open http://localhost:8080. Sample data is preloaded.
2. **+ New order:** enter product and quantity; the dialog estimates total resources needed and warns if stock is short.
3. **Board:** press **Start** / **Advance**, or drag a card to the highlighted next column. A blocked card shows the reason.
4. Click an order number to see its progress, timeline and resources consumed.
5. **Dashboard** gives the overall status; **Resources** shows stock and the consumption log.

## 5. Summary of the software
A working end-to-end prototype that covers all four scope items and adds traceability, early warnings and live refresh. Limitations: no cancel or restock, in-memory data, no authentication, polling instead of push updates. Next steps would be PostgreSQL with Flyway, cancel/restock flows, roles, and WebSocket updates.

## Use of AI tools
I used Claude (Anthropic) as a coding assistant throughout. It translated and broke down the brief, proposed the data model and business rules, and generated most of the code: backend, React frontend, tests, build scripts and documentation. It also ran and verified the app on my machine. My role was to set direction and make decisions: choosing a separate React frontend over server-rendered pages, asking for fixes (Java 17 compatibility, cookie-only sessions, showing why an order is blocked), and reviewing the result.
*[Add what you reviewed or changed yourself, and which design choices you would defend or do differently.]*
