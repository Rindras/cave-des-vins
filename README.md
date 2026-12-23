# La Cave des Vins — Backend

Retail management backend for a beverage and snack shop. Serves Web (Angular), Android, and iOS clients via a single REST API.

## Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.3.4 |
| Database | MySQL 8+ |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Security | Spring Security + JWT |
| Validation | Jakarta Bean Validation |
| API docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
| Containerization | Docker Compose |

## Quick start

**Prerequisites:** Java 21, Maven, Docker

```bash
# 1. Start MySQL
docker-compose up -d mysql

# 2. Configure environment (copy and edit)
cp .env.example .env

# 3. Run the application
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

Swagger UI: http://localhost:9090/swagger-ui.html

**Default admin account** (created by migration V12 — change before production):

| Field | Value |
|---|---|
| username | `admin` |
| password | `Admin@123456` |

## Environment variables

| Variable | Description | Default (dev) |
|---|---|---|
| `DB_URL` | JDBC URL | `jdbc:mysql://localhost:3306/cave_des_vins` |
| `DB_USERNAME` | Database user | `cavedesvins` |
| `DB_PASSWORD` | Database password | `cavedesvins` |
| `JWT_SECRET` | HS256 signing key (min 256 bits) | `change-this-…` |
| `JWT_ACCESS_TOKEN_EXPIRATION_MS` | Access token TTL (ms) | `900000` (15 min) |
| `JWT_REFRESH_TOKEN_EXPIRATION_MS` | Refresh token TTL (ms) | `604800000` (7 days) |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed CORS origins (comma-separated) | `http://localhost:4200` |
| `APP_UPLOAD_DIR` | Directory for file attachments | `./uploads` |
| `SPRING_PROFILES_ACTIVE` | Active profile (`dev` / `prod`) | `dev` |

## Architecture

Modular Monolith — single deployable JAR, one package per business domain.

```
src/main/java/com/cavedesvins/
├── config/           Spring Security, CORS, Jackson, OpenAPI, JPA auditing
├── common/           Base entities, exceptions, ApiResponse, PageResponse, utils, file storage
├── security/         JWT provider, filter, UserPrincipal
├── auth/             Login · refresh · logout (rotating refresh tokens)
├── user/             User CRUD · role assignment · status toggle
├── role/             Roles and granular permissions (RBAC)
├── employee/         Employee records (independent from app accounts)
├── category/         Hierarchical product categories
├── product/          Products · price change audit trail
├── supplier/         Supplier directory
├── purchase/         Purchase orders · goods reception (triggers stock movements)
├── sale/             Sales (idempotent) · cancellation · stock reversal
├── payment/          Multi-method payments per sale
├── stock/            Stock balances (pessimistic lock) · movement ledger
├── inventory/        Physical count sessions · atomic validation
├── finance/          Expenses · recurring expense auto-generation · file attachments
├── payroll/          Salary records · monthly payments (duplicate guard)
├── cash/             Cash registers · sessions · financial transactions
├── partnership/      Partners · contributions · profit distributions
├── dashboard/        Aggregated KPIs
├── audit/            Immutable business audit log
├── synchronization/  Offline push/pull · device management · idempotency
└── settings/         Configurable business parameters
```

Each module follows the same internal layout:

```
<module>/
├── controller/   REST endpoints, no business logic
├── service/      Interface (contract) + impl/ (business logic)
├── repository/   JPA repositories, persistence only
├── entity/       JPA entities
├── dto/          Request/response records
└── enums/        Domain enumerations
```

## API

Base path: `/api/v1`

| Group | Endpoints |
|---|---|
| Auth | `POST /auth/login` · `POST /auth/refresh` · `POST /auth/logout` |
| Users | `GET /users` · `POST /users` · `PUT /users/{id}` · `PATCH /users/{id}/status` · `PUT /users/{id}/roles` |
| Employees | `GET /employees` · `POST /employees` · `PUT /employees/{id}` |
| Products | `GET /products` · `POST /products` · `PUT /products/{id}` · `PATCH /products/{id}/status` · `GET /products/{id}/price-history` |
| Categories | `GET /categories` · `POST /categories` · `PUT /categories/{id}` · `DELETE /categories/{id}` |
| Suppliers | `GET /suppliers` · `POST /suppliers` · `PUT /suppliers/{id}` |
| Purchases | `GET /purchases` · `POST /purchases` · `POST /purchases/{id}/confirm` · `POST /purchases/{id}/receive` · `POST /purchases/{id}/cancel` |
| Sales | `GET /sales` · `POST /sales` · `GET /sales/{id}` · `POST /sales/{id}/cancel` · `GET /sales/{id}/payments` |
| Payments | `GET /payments` · `POST /payments` · `GET /payments/{id}` |
| Stock | `GET /stock/{productId}` · `GET /stock/movements` · `POST /stock/adjustments` · `GET /stock/alerts` |
| Inventory | `GET /inventories` · `POST /inventories` · `POST /inventories/{id}/start` · `POST /inventories/{id}/items` · `POST /inventories/{id}/validate` · `POST /inventories/{id}/cancel` |
| Expenses | `GET /expenses` · `POST /expenses` · `PUT /expenses/{id}` · `POST /expenses/{id}/pay` · `POST /expenses/{id}/cancel` · `POST /expenses/{id}/attachment` |
| Recurring expenses | `GET /recurring-expenses` · `POST /recurring-expenses` · `PUT /recurring-expenses/{id}` · `PATCH /recurring-expenses/{id}/status` · `POST /recurring-expenses/{id}/attachment` |
| Expense categories | `GET /expense-categories` · `POST /expense-categories` |
| Payroll | `GET /payroll` · `POST /payroll` · `POST /payroll/{id}/pay` · `POST /payroll/salary-records` · `GET /payroll/salary-records/{employeeId}` |
| Cash | `GET /cash-registers` · `POST /cash-registers` · `POST /cash-sessions/open` · `POST /cash-sessions/{id}/close` · `GET /cash/transactions` |
| Partnership | `GET /partners` · `POST /partners` · `POST /partners/{id}/contributions` · `GET /profit-distributions` · `POST /profit-distributions` · `POST /profit-distributions/{id}/approve` · `POST /profit-distributions/{id}/pay` |
| Dashboard | `GET /dashboard/overview` · `GET /dashboard/sales` · `GET /dashboard/finance` |
| Audit | `GET /audit-logs` · `GET /audit-logs/{id}` |
| Files | `GET /files/{subdirectory}/{filename}` |
| Sync | `POST /sync/push` · `POST /devices/register` · `POST /devices/{id}/revoke` |
| Settings | `GET /settings` · `PUT /settings/{key}` |

Full interactive documentation at `/swagger-ui.html`.

## Standard API response

```json
{ "success": true, "data": { … }, "timestamp": "2026-12-22T08:30:00Z" }
```

```json
{ "success": false, "error": { "code": "INSUFFICIENT_STOCK", "message": "…", "details": { … } }, "timestamp": "…" }
```

---

## Business logic

### Authentication

Access tokens (JWT, 15 min) are issued on login alongside a refresh token (7 days). Each call to `POST /auth/refresh` rotates the refresh token — the old one is immediately revoked. If a user account is deactivated, both login and refresh are blocked; the account can only be re-enabled by an admin via `PATCH /users/{id}/status`.

### Products and purchase price visibility

`purchasePrice` on `ProductResponse` and `purchaseCostSnapshot` on sale items are only populated when the caller has `FINANCIAL_REPORT_READ`. For cashiers (who have `PRODUCT_READ` but not `FINANCIAL_REPORT_READ`), those fields are omitted from the JSON response entirely. Selling prices are always visible.

### Sales

A sale is created with a list of items. For each item the current selling price and purchase cost are snapshotted onto `sale_items` so historical reports remain immutable regardless of future price changes. Stock is deducted atomically in the same transaction as the sale record.

Sales are idempotent via `operation_uuid`: submitting the same UUID twice returns the existing sale rather than creating a duplicate. This is the foundation for offline sync.

`SaleResponse` includes `paidAmount` (sum of confirmed payments) and `remainingBalance` (max 0, totalAmount − paidAmount) so clients can track collection status without a separate query.

Cancelling a sale reverses all stock movements in the same transaction.

### Payments

A sale can have multiple payments (partial or full). `POST /payments` accepts `paymentMethod` (CASH, MOBILE_MONEY, BANK_CARD, BANK_TRANSFER, OTHER). For CASH payments, a `SALE_INCOME` financial transaction is automatically recorded against the currently open cash session; non-cash methods do not affect the register. If no cash session is open, the register entry is silently skipped. Every payment is audit-logged (`PAYMENT_RECORDED`).

### Inventory

A physical inventory count goes through three steps:

1. `POST /inventories` — create a session (status `DRAFT`)
2. `POST /inventories/{id}/start` — open the session (`IN_PROGRESS`)
3. `POST /inventories/{id}/items` — record counted quantities per product; theoretical quantities are snapshotted from the live balance at that moment
4. `POST /inventories/{id}/validate` — apply adjustments atomically

Validation applies the **difference** (counted − theoretical) to the **live** balance rather than overwriting it with the counted value. This preserves any sales or receipts that occurred between the count and the validation. Each adjusted product produces a `INVENTORY_ADJUSTMENT` stock movement. The session is audit-logged on validation.

### Expenses

#### Statuses

```
PENDING → PARTIALLY_PAID → PAID
       ↘ OVERDUE (past dueDate, still unpaid)
       ↘ CANCELLED
```

- **PENDING** — just created, not yet paid.
- **PARTIALLY_PAID** — at least one payment has been made but the full amount is not yet covered.
- **PAID** — fully paid.
- **OVERDUE** — past the payment deadline without being fully paid. Set automatically by the daily scheduler. An overdue expense can still be paid.
- **CANCELLED** — voided. A paid expense cannot be cancelled.

#### Partial payments

`POST /expenses/{id}/pay` accepts an optional `amount` field. If provided, that amount is credited (capped at the remaining balance). If omitted, the full remaining balance is paid. `ExpenseResponse` always includes `paidAmount` and `remainingAmount`. Cash payments record an `EXPENSE_PAYMENT` financial transaction (negative) against the open cash session.

#### Editing

`PUT /expenses/{id}` allows updating category, description, amount, dates, notes, and attachment URL. Only expenses in `PENDING` status can be edited.

#### Attachments

`POST /expenses/{id}/attachment` accepts a `multipart/form-data` upload (max 10 MB). The file is stored under `{APP_UPLOAD_DIR}/expenses/{id}/` and the download URL is saved on the expense. Files are served from `GET /api/v1/files/expenses/{id}/{filename}` (requires `EXPENSE_READ`).

#### Audit trail

Every state change is audit-logged:

| Action | Trigger |
|---|---|
| `EXPENSE_CREATED` | `POST /expenses` |
| `EXPENSE_UPDATED` | `PUT /expenses/{id}` |
| `EXPENSE_PAID` | `POST /expenses/{id}/pay` (partial or full) |
| `EXPENSE_CANCELLED` | `POST /expenses/{id}/cancel` |

### Recurring expenses

A recurring expense is a fixed-amount obligation that fires automatically according to its frequency.

| Field | Meaning |
|---|---|
| `startDate` | Due date of the **first** occurrence (e.g. the 1st of January) |
| `endDate` | Payment deadline of the **first** occurrence (e.g. the 15th of January) |
| `frequency` | `MONTHLY`, `QUARTERLY`, or `YEARLY` |
| `nextDueDate` | Date of the next occurrence to generate (advances after each generation) |
| `active` | Whether the series is still running |

The gap between `startDate` and `endDate` is the **grace period** (14 days in the January example). That same number of days is added to every generated expense's `dueDate`: the January expense is due 1st, deadline 15th; the February expense is due 1st, deadline 15th; and so on.

The series never terminates automatically. It runs until explicitly deactivated via `PATCH /recurring-expenses/{id}/status`. Use `PUT /recurring-expenses/{id}` to update the amount (e.g. rent increase) or extend/shorten the deadline.

#### Scheduled jobs

| Time | Job |
|---|---|
| 06:00 daily | Generate all recurring expenses with `nextDueDate ≤ today` and `active = true` |
| 06:05 daily | Mark all `PENDING` or `PARTIALLY_PAID` expenses with `dueDate < today` as `OVERDUE` |

If the application was down, both jobs catch up on restart because they use `≤` and `<` comparisons, not equality.

### Cash register and sessions

A register must have an open session before it can receive transactions.

```
POST /cash-sessions/open  → status OPEN
  ... payments and expense payments recorded automatically ...
POST /cash-sessions/{id}/close → status CLOSED
```

On close, the expected balance is computed as:

```
expected = openingBalance + SUM(financial_transactions since session.openedAt)
difference = closingBalance − expected
```

Each cash session sums only its own transactions (filtered by `transactionDate ≥ openedAt`), so sessions from earlier shifts are never double-counted.

Transactions are written automatically — callers never need to pass a `cashRegisterId`. The backend finds the first open session on the register and links the transaction to it. If no session is open, the transaction is silently skipped.

| Event | Transaction type | Sign |
|---|---|---|
| CASH sale payment | `SALE_INCOME` | + |
| CASH expense payment | `EXPENSE_PAYMENT` | − |

### Payroll

Payroll operates in two steps:

1. **Salary record** — the employee's base salary contract (`POST /payroll/salary-records`). Each employee has at most one active record; creating a new one automatically closes the previous.
2. **Salary payment** — a monthly payment calculated from the active record plus bonuses and deductions (`POST /payroll`). A unique constraint on `(employee_id, period_month, period_year)` prevents duplicates.

`POST /payroll/{id}/pay` confirms the payment (sets status to PAID and records the payment date). Managers can list employees and read their salary history; only admins can create/update employee records.

### Offline synchronization

Mobile and offline clients push batched operations via `POST /sync/push`. Each operation is processed through the real domain service, not stored as a raw log entry.

| `operationType` | Dispatched to |
|---|---|
| `SALE_CREATE` | `SaleService.create()` with the deserialized payload |
| `SALE_CANCEL` | `SaleService.cancel()` using `entityId` = sale's client `operationUuid` |

Idempotency is enforced at two levels: the `sync_operations` table (by `operationUuid`) and the `sales` table (by `operationUuid`). Retrying a push always returns `SUCCESS` with the original `serverEntityId`. Unsupported operation types return `UNSUPPORTED_OPERATION` immediately.

---

## Permissions (RBAC)

Permissions are granted to roles in the database. Spring Security checks them via `hasAuthority('PERMISSION_NAME')` on each endpoint.

| Permission | Scope |
|---|---|
| `PRODUCT_READ` | View products and categories |
| `PRODUCT_CREATE` | Create products and categories |
| `PRODUCT_UPDATE` | Update products and categories |
| `SALE_CREATE` / `SALE_CANCEL` | Sales operations |
| `STOCK_READ` / `STOCK_ADJUST` | Stock visibility and manual adjustments |
| `INVENTORY_MANAGE` | Inventory sessions |
| `EXPENSE_READ` / `EXPENSE_CREATE` | Expense and recurring expense management |
| `PAYROLL_MANAGE` | Salary records, payments, and reading employee list |
| `FINANCIAL_REPORT_READ` | Financial KPIs, dashboards, and purchase price visibility |
| `USER_MANAGE` | Users, roles, settings, and employee create/update |
| `AUDIT_READ` | Audit log access |
| `PARTNERSHIP_MANAGE` | Partners and profit distributions |

Default role permissions:

| Role | Permissions |
|---|---|
| `ADMIN` | All |
| `MANAGER` | All except `USER_MANAGE` |
| `CASHIER` | `PRODUCT_READ` · `SALE_CREATE` · `STOCK_READ` |
| `INVENTORY_MANAGER` | `PRODUCT_READ` · `STOCK_READ` · `STOCK_ADJUST` · `INVENTORY_MANAGE` |

---

## Database migrations

Flyway runs automatically on startup. Scripts live in `src/main/resources/db/migration/`:

| Version | Content |
|---|---|
| V1 | Auth tables (users, roles, permissions, refresh tokens) |
| V2 | Employees |
| V3 | Categories, products, price history, suppliers, purchase orders |
| V4 | Sales, sale items, payments |
| V5 | Stock balances, stock movements, inventory sessions |
| V6 | Expense categories, expenses, recurring expenses |
| V7 | Salary records, salary payments |
| V8 | Cash registers, cash sessions, financial transactions |
| V9 | Partners, contributions, profit distributions |
| V10 | Audit logs, devices, sync operations |
| V11 | Business settings |
| V12 | Default permissions, roles, admin user, settings |
| V13 | Fix admin password hash |
| V14 | Grant `PAYROLL_MANAGE` to MANAGER role (backfill) |
| V15 | Add `attachment_url` to expenses and recurring expenses; seed default expense categories |
| V16 | Add `paid_amount` to expenses (partial payment tracking) |

---

## Development phases

- [x] Phase 1 — Foundation (auth, users, roles, audit)
- [x] Phase 2 — Product and inventory
- [x] Phase 3 — Sales
- [x] Phase 4 — Financial management
- [x] Phase 5 — Partnership and reporting
- [x] Phase 6 — Offline synchronization
- [ ] Phase 7 — Production readiness (integration tests, security audit, monitoring)
