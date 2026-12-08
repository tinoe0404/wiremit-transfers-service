# Wiremit transfers

A small transfers service where customers send USD to saved recipients. The fee is 3% of the amount with a minimum of 2.00, the amount must be between 10.00 and 1000.00, and the customer pays the amount plus the fee.

## Where I focused and why

I focused on the backend and the data. The schema enforces the rules itself (allowed statuses, amount range, `total = amount + fee`, and a recipient that must belong to the same customer), the API validates input and returns clear error messages, and the tests run against a real PostgreSQL. Docker and CI are kept simple but working.

## Quick start

Docker must be running. The API uses port 8080, and the defaults work with no setup. To change them, copy `.env.example` to `.env` first.

```sh
cp .env.example .env
docker compose up --build
```

In another terminal:

```sh
curl localhost:8080/health
```

This prints `{"status":"ok"}`. Seed data loads only on the first start; to reset the database, run `docker compose down -v`.

## Example requests

Create a transfer (this returns 201 with `fee` 3.00 and `total` 103.00):

```sh
curl -s -X POST localhost:8080/transfers -H 'Content-Type: application/json' -d '{"customerId": 1, "recipientId": 1, "amount": 100.00}'
```

An invalid create, amount below the minimum (this returns 400 with `"detail":"Amount must be between 10.00 and 1000.00"`):

```sh
curl -s -X POST localhost:8080/transfers -H 'Content-Type: application/json' -d '{"customerId": 1, "recipientId": 1, "amount": 5.00}'
```

Get one transfer:

```sh
curl -s localhost:8080/transfers/1
```

Cancel a transfer (seed transfer 2 is PENDING, so this works once):

```sh
curl -s -X PATCH localhost:8080/transfers/2/cancel
```

List a customer's transfers filtered by status:

```sh
curl -s 'localhost:8080/customers/1/transfers?status=PENDING'
```

## Running the tests

Docker must be running; Testcontainers starts PostgreSQL for the tests.

```sh
cd backend && ./mvnw verify
```

## Running the three queries

```sh
docker compose exec -T db psql -U transfers_user -d transfers < db/queries.sql
```

## Web UI (optional)

A small Next.js page in `web/` that shows the API health status, a form to create a transfer (displaying the API-returned amount, fee, total, and status), and a customer transfer table with status filtering and cancellation for `PENDING` rows. It uses only the five brief endpoints through a Next.js rewrite proxy (`/api/*`), so there is no CORS or backend change.

Start the API first:

```sh
docker compose up --build
```

In another terminal:

```sh
cd web && cp .env.example .env.local && npm install && npm run dev
```

Then open `http://localhost:3000`.

## Assumptions

- **A1.** "This month" is the current calendar month, and the total counts PENDING and PAID only.
- **A2.** Amount is 10.00 to 1000.00 inclusive, with at most 2 decimal places.
- **A3.** Fee is rounded half-up to 2 decimals.
- **A4.** `POST /transfers` with an unknown customer or a recipient that is not the customer's returns 400.
- **A5.** Listing an unknown customer's transfers returns 404, and an invalid `?status=` returns 400.
- **A6.** Cancel returns 200 with the updated transfer, 404 if unknown, and 409 if not PENDING.
- **A7.** Currency is always USD and is not stored.
- **A8.** There is no authentication; `customerId` comes from the request body.
- **A9.** All seed data is fake.

## Decisions

- **Composite foreign key** `(recipient_id, customer_id)` → `recipients (id, customer_id)`: the database itself proves the recipient belongs to the sending customer.
- **`NUMERIC(12,2)` and `BigDecimal`** (never floats): exact cents, so money cannot drift through rounding.
- **One `FeePolicy`** as the single source of the fee rule: the 3% / 2.00 minimum is defined once, so the API and tests cannot disagree.
- **Plain SQL with `JdbcClient`**: the queries stay visible and index-friendly, with no ORM magic.
- **Cancel as one atomic conditional `UPDATE`**: two cancels cannot both succeed, even under concurrency.
- **Tests load the same `schema.sql` and `seed.sql` as production**: tests exercise the real schema and seed, not a copy that can drift.

## What I did not finish

- There is no authentication.

## What I would do next

Authentication and authorisation, idempotency keys on `POST /transfers`, Flyway migrations, a state machine for PAID and FAILED, pagination, an audit log, and rate limiting.

## Time spent

<HOURS> hours in total.
