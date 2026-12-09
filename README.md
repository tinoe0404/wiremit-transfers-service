# Wiremit transfers

A small transfers service where customers send USD to saved recipients (3% fee with a 2.00 minimum, amount from 10.00 to 1000.00, customer pays amount plus fee).

## Where I focused and why

I focused on the backend and DevOps. On the backend, the API validates input, enforces the fee and transfer rules, returns clear errors, and is covered by unit and integration tests against PostgreSQL. On the DevOps side, both the backend and frontend use non-root multi-stage Dockerfiles wired together in a single `docker compose up --build` command with database healthchecks, alongside a GitHub Actions CI pipeline that runs the test suite and builds the image on every push.

## How to start the service

Docker must be running. One command starts the database (not exposed on the host), the API on port `8080`, and the web UI on port `3000`. Defaults work with no setup; optionally copy `.env.example` to `.env` to change settings.

```sh
docker compose up --build
```

Once running:
- Open `http://localhost:3000` for the web UI.
- Or check the API directly:

```sh
curl localhost:8080/health
```

This returns `{"status":"ok"}`. Seed data loads only on first start; to reload it, run `docker compose down -v`.

To run the web UI outside Docker instead:

```sh
cd web && cp .env.example .env.local && npm install && npm run dev
```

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
