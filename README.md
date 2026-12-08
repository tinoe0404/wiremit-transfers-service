# Wiremit transfers

A small transfers service where customers send USD to saved recipients (3% fee with a 2.00 minimum, amount from 10.00 to 1000.00, customer pays amount plus fee).

## Where I focused and why

I focused on the backend and data. The database enforces the core rules itself, the API validates input and returns clear errors, and the tests run against a real PostgreSQL instance. Docker and CI are kept simple and working.

## How to start the service

Docker must be running. The API listens on port 8080 and the database is not exposed on the host. Defaults work with no setup; optionally copy `.env.example` to `.env` to change settings.

```sh
docker compose up --build
```

In another terminal:

```sh
curl localhost:8080/health
```

This returns `{"status":"ok"}`. Seed data loads only on first start; to reload it, run `docker compose down -v`.

Optional web page (with the API running):

```sh
cd web && cp .env.example .env.local && npm install && npm run dev
```

Then open `http://localhost:3000`.

## How to run the tests

Docker must be running because the tests start PostgreSQL with Testcontainers:

```sh
cd backend && ./mvnw verify
```

## Assumptions

- "This month" is the current calendar month, and the monthly totals count `PENDING` and `PAID` only.
- Amount is 10.00 to 1000.00 inclusive with at most 2 decimal places.
- Fee is rounded half-up to 2 decimal places.
- `POST /transfers` with an unknown customer, or a recipient that does not belong to the customer, returns `400`.
- Listing an unknown customer's transfers returns `404`; an invalid `?status=` returns `400`.
- Cancel returns `200` with the updated transfer, `404` if the transfer does not exist, and `409` if it is not `PENDING`.
- Currency is always USD and is not stored.
- There is no authentication; `customerId` comes from the request.
- All seed data is fake.

## What I did not finish

- There is no authentication.

## What I would do next

Authentication and authorisation, idempotency keys on `POST /transfers`, Flyway migrations, a state machine for `PAID` and `FAILED` transfers, pagination, audit logging, and rate limiting.
