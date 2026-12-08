"use client";

import { useState, type FormEvent } from "react";
import { ApiError, createTransfer, type Transfer } from "@/lib/api";
import { StatusBadge } from "./StatusBadge";

interface CreateTransferFormProps {
  onCreated: (transfer: Transfer) => void;
}

export function CreateTransferForm({ onCreated }: CreateTransferFormProps) {
  const [customerId, setCustomerId] = useState("1");
  const [recipientId, setRecipientId] = useState("1");
  const [amount, setAmount] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [created, setCreated] = useState<Transfer | null>(null);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setSubmitting(true);
    setError(null);

    try {
      const transfer = await createTransfer(
        Number(customerId),
        Number(recipientId),
        amount,
      );
      setCreated(transfer);
      onCreated(transfer);
    } catch (err) {
      setCreated(null);
      setError(
        err instanceof ApiError
          ? err.message
          : "Something went wrong while creating the transfer.",
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section
      aria-labelledby="create-transfer-heading"
      className="rounded-lg border border-slate-200 bg-white p-5 shadow-sm"
    >
      <h2
        id="create-transfer-heading"
        className="text-lg font-semibold text-slate-900"
      >
        Create Transfer
      </h2>

      {/* noValidate keeps the browser from validating amounts so the API remains the single source of truth. */}
      <form onSubmit={handleSubmit} noValidate className="mt-4 space-y-4">
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <div>
            <label
              htmlFor="create-customer-id"
              className="block text-sm font-medium text-slate-700"
            >
              Customer ID
            </label>
            <input
              id="create-customer-id"
              name="customerId"
              type="text"
              inputMode="numeric"
              value={customerId}
              onChange={(e) => setCustomerId(e.target.value)}
              className="mt-1 block w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 shadow-sm focus:border-slate-900 focus:outline-none focus:ring-1 focus:ring-slate-900"
            />
          </div>

          <div>
            <label
              htmlFor="create-recipient-id"
              className="block text-sm font-medium text-slate-700"
            >
              Recipient ID
            </label>
            <input
              id="create-recipient-id"
              name="recipientId"
              type="text"
              inputMode="numeric"
              value={recipientId}
              onChange={(e) => setRecipientId(e.target.value)}
              className="mt-1 block w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 shadow-sm focus:border-slate-900 focus:outline-none focus:ring-1 focus:ring-slate-900"
            />
          </div>

          <div>
            <label
              htmlFor="create-amount"
              className="block text-sm font-medium text-slate-700"
            >
              Amount (USD)
            </label>
            <input
              id="create-amount"
              name="amount"
              type="text"
              inputMode="decimal"
              placeholder="e.g. 100.00"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              className="mt-1 block w-full rounded-md border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 shadow-sm focus:border-slate-900 focus:outline-none focus:ring-1 focus:ring-slate-900"
            />
          </div>
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="inline-flex items-center rounded-md bg-slate-900 px-4 py-2 text-sm font-semibold text-white shadow-sm hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
        >
          {submitting ? "Sending…" : "Send Transfer"}
        </button>
      </form>

      {error && (
        <div
          role="alert"
          className="mt-4 rounded-md border border-red-300 bg-red-50 p-3 text-sm text-red-900"
        >
          {error}
        </div>
      )}

      {created && (
        <div className="mt-4 rounded-md border border-emerald-200 bg-emerald-50 p-4 text-sm text-slate-900">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <span className="font-semibold">Transfer #{created.id} created</span>
            <StatusBadge status={created.status} />
          </div>
          <dl className="mt-3 grid grid-cols-3 gap-3 text-xs sm:text-sm">
            <div>
              <dt className="text-slate-600">Amount</dt>
              <dd className="font-medium text-slate-900">{created.amount}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Fee</dt>
              <dd className="font-medium text-slate-900">{created.fee}</dd>
            </div>
            <div>
              <dt className="text-slate-600">Total</dt>
              <dd className="font-semibold text-slate-900">{created.total}</dd>
            </div>
          </dl>
        </div>
      )}
    </section>
  );
}
