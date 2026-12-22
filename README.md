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
| `SPRING_PROFILES_ACTIVE` | Active profile (`dev` / `prod`) | `dev` |

## Architecture

Modular Monolith — single deployable JAR, one package per business domain.

```
src/main/java/com/cavedesvins/
├── config/           Spring Security, CORS, Jackson, OpenAPI, JPA auditing
├── common/           Base entities, exceptions, ApiResponse, PageResponse, utils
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
├── finance/          Expenses · recurring expense auto-generation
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
| Payments | `GET /payments` · `POST /payments` · `GET /payments/{id}` — `cashRegisterId` (optional) records a cash transaction on the register when `paymentMethod` is `CASH` |
| Stock | `GET /stock/{productId}` · `GET /stock/movements` · `POST /stock/adjustments` · `GET /stock/alerts` |
| Inventory | `GET /inventories` · `POST /inventories` · `POST /inventories/{id}/start` · `POST /inventories/{id}/items` · `POST /inventories/{id}/validate` · `POST /inventories/{id}/cancel` |
| Expenses | `GET /expenses` · `POST /expenses` · `POST /expenses/{id}/pay` · `POST /expenses/{id}/cancel` — `cashRegisterId` (optional) in the pay request records a cash transaction when `paymentMethod` is `CASH` |
| Recurring expenses | `GET /recurring-expenses` · `POST /recurring-expenses` · `PATCH /recurring-expenses/{id}/status` |
| Expense categories | `GET /expense-categories` · `POST /expense-categories` |
| Payroll | `GET /payroll` · `POST /payroll` · `POST /payroll/{id}/pay` · `POST /payroll/salary-records` · `GET /payroll/salary-records/{employeeId}` |
| Cash | `GET /cash-registers` · `POST /cash-registers` · `POST /cash-sessions/open` · `POST /cash-sessions/{id}/close` · `GET /cash/transactions` |
| Partnership | `GET /partners` · `POST /partners` · `POST /partners/{id}/contributions` · `GET /profit-distributions` · `POST /profit-distributions` · `POST /profit-distributions/{id}/approve` · `POST /profit-distributions/{id}/pay` |
| Dashboard | `GET /dashboard/overview` · `GET /dashboard/sales` · `GET /dashboard/finance` |
| Audit | `GET /audit-logs` · `GET /audit-logs/{id}` |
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

## Permissions (RBAC)

| Permission | Scope |
|---|---|
| `PRODUCT_READ` / `PRODUCT_CREATE` / `PRODUCT_UPDATE` | Product and category management |
| `SALE_CREATE` / `SALE_CANCEL` | Sales operations |
| `STOCK_READ` / `STOCK_ADJUST` | Stock visibility and manual adjustments |
| `INVENTORY_MANAGE` | Inventory sessions |
| `EXPENSE_READ` / `EXPENSE_CREATE` | Expense management |
| `PAYROLL_MANAGE` | Salary records and payments |
| `FINANCIAL_REPORT_READ` | Financial KPIs and dashboards |
| `USER_MANAGE` | Users, roles, settings |
| `AUDIT_READ` | Audit log access |
| `PARTNERSHIP_MANAGE` | Partners and profit distributions |

Default roles: `ADMIN` · `MANAGER` · `CASHIER` · `INVENTORY_MANAGER`

## Key business rules

- **Idempotent sales** — `operation_uuid` prevents duplicate processing of offline operations.
- **Atomic transactions** — sale creation, stock deduction, and audit logging occur in a single database transaction.
- **Pessimistic locking** — `StockBalance` rows are locked on write to prevent concurrent negative-stock races.
- **Price snapshots** — `sale_items` stores name, unit price, and purchase cost at time of sale; historical reports are immutable.
- **No negative stock** — blocked by default; configurable via the `stock.allow_negative` business setting.
- **Salary duplicate guard** — unique constraint on `(employee_id, period_month, period_year)`.
- **Recurring expenses** — auto-generated daily at 06:00 via `@Scheduled`; idempotent.
- **Profit distribution** — partner shares calculated from `ownershipPercentage`; reinvestment percentage is configurable.
- **Refresh token rotation** — each refresh issues a new token and revokes the previous one; deactivated accounts are blocked at the refresh step (not just at login).
- **Audit log isolation** — written in a separate `REQUIRES_NEW` transaction so it persists even if the calling transaction rolls back. Triggered automatically on sale creation/cancellation, expense creation, and inventory validation.
- **Offline sync dispatch** — `POST /sync/push` processes each operation through the real domain service (`SALE_CREATE` → `SaleService.create`, `SALE_CANCEL` → `SaleService.cancel`); idempotency is enforced at both the sync-operation and sale levels. `SALE_CANCEL` references the original sale by its client-assigned `operationUuid` (the `entityId` field).
- **Inventory adjustment** — validation applies the counted-vs-theoretical *difference* to the live balance, not an absolute overwrite, so sales made between the count and validation are preserved.
- **Cash register balance** — `POST /payments` (method `CASH`) records a `SALE_INCOME` transaction; `POST /expenses/{id}/pay` (method `CASH`) records an `EXPENSE_PAYMENT` transaction (negative). Both require `cashRegisterId` in the request body. The expected balance on session close is `openingBalance + SUM(financial_transactions)`.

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

## Development phases (from spec)

- [x] Phase 1 — Foundation (auth, users, roles, audit)
- [x] Phase 2 — Product and inventory
- [x] Phase 3 — Sales
- [x] Phase 4 — Financial management
- [x] Phase 5 — Partnership and reporting
- [x] Phase 6 — Offline synchronization (infrastructure)
- [ ] Phase 7 — Production readiness (integration tests, security audit, monitoring)
