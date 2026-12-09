"use client";

import { useCallback, useEffect, useRef, useState, type FormEvent } from "react";
import {
  cancelTransfer,
  errorMessage,
  listTransfers,
  type Transfer,
  type TransferStatus,
} from "@/lib/api";
import { StatusBadge } from "./StatusBadge";

interface TransferListProps {
  customerId: number;
  refreshKey: number;
}

const STATUS_OPTIONS: Array<"" | TransferStatus> = [
  "",
  "PENDING",
  "PAID",
  "FAILED",
  "CANCELLED",
];

export function TransferList({ customerId, refreshKey }: TransferListProps) {
  const [prevProps, setPrevProps] = useState({ customerId, refreshKey });
  const [loadedCustomerId, setLoadedCustomerId] = useState(customerId);
  const [customerIdInput, setCustomerIdInput] = useState(String(customerId));
  const [statusFilter, setStatusFilter] = useState<"" | TransferStatus>("");
  const [transfers, setTransfers] = useState<Transfer[]>([]);
  const [loading, setLoading] = useState(false);
  const [cancellingId, setCancellingId] = useState<number | null>(null);
  const [error, setError] = useState<string | null>(null);
  const requestIdRef = useRef(0);

  if (
    prevProps.customerId !== customerId ||
    prevProps.refreshKey !== refreshKey
  ) {
    setPrevProps({ customerId, refreshKey });
    setLoadedCustomerId(customerId);
    setCustomerIdInput(String(customerId));
  }

  const load = useCallback(
    async (targetCustomerId: number, status: "" | TransferStatus) => {
      const requestId = ++requestIdRef.current;
      setLoading(true);
      setError(null);
      try {
        const data = await listTransfers(
          targetCustomerId,
          status === "" ? undefined : status,
        );
        if (requestId !== requestIdRef.current) return;
        setTransfers(data);
      } catch (err) {
        if (requestId !== requestIdRef.current) return;
        setTransfers([]);
        setError(
          errorMessage(err, "Something went wrong while loading transfers."),
        );
      } finally {
        if (requestId === requestIdRef.current) {
          setLoading(false);
        }
      }
    },
    [],
  );

  useEffect(() => {
    let cancelled = false;
    const ref = requestIdRef;
    void Promise.resolve().then(() => {
      if (!cancelled) {
        void load(loadedCustomerId, statusFilter);
      }
    });
    return () => {
      cancelled = true;
      ref.current += 1;
    };
  }, [loadedCustomerId, statusFilter, refreshKey, load]);

  function handleFilterSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const nextCustomerId = Number(customerIdInput);
    if (nextCustomerId === loadedCustomerId) {
      void load(nextCustomerId, statusFilter);
    } else {
      setLoadedCustomerId(nextCustomerId);
    }
  }

  async function handleCancel(id: number) {
    setCancellingId(id);
    setError(null);
    try {
      await cancelTransfer(id);
      await load(loadedCustomerId, statusFilter);
    } catch (err) {
      setError(
        errorMessage(err, "Something went wrong while cancelling the transfer."),
      );
    } finally {
      setCancellingId(null);
    }
  }

  return (
    <section
      aria-labelledby="transfer-list-heading"
      className="rounded-lg border border-slate-200 bg-white p-5 shadow-sm"
    >
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <h2
          id="transfer-list-heading"
          className="text-lg font-semibold text-slate-900"
        >
          Transfers
        </h2>

        <form
          onSubmit={handleFilterSubmit}
          className="flex flex-wrap items-end gap-3"
        >
          <div>
            <label
              htmlFor="filter-customer-id"
              className="block text-xs font-medium text-slate-700"
            >
              Customer ID
            </label>
            <input
              id="filter-customer-id"
              name="filterCustomerId"
              type="text"
              inputMode="numeric"
              value={customerIdInput}
              onChange={(e) => setCustomerIdInput(e.target.value)}
              className="mt-1 w-28 rounded-md border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 shadow-sm focus:border-slate-900 focus:outline-none focus:ring-1 focus:ring-slate-900"
            />
          </div>

          <div>
            <label
              htmlFor="filter-status"
              className="block text-xs font-medium text-slate-700"
            >
              Status
            </label>
            <select
              id="filter-status"
              name="status"
              value={statusFilter}
              onChange={(e) =>
                setStatusFilter(e.target.value as "" | TransferStatus)
              }
              className="mt-1 rounded-md border border-slate-300 bg-white px-3 py-1.5 text-sm text-slate-900 shadow-sm focus:border-slate-900 focus:outline-none focus:ring-1 focus:ring-slate-900"
            >
              {STATUS_OPTIONS.map((option) => (
                <option key={option || "ALL"} value={option}>
                  {option === "" ? "All" : option}
                </option>
              ))}
            </select>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="rounded-md bg-slate-900 px-4 py-1.5 text-sm font-semibold text-white shadow-sm hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50"
          >
            {loading ? "Loading…" : "Load"}
          </button>
        </form>
      </div>

      {error && (
        <div
          role="alert"
          className="mt-4 rounded-md border border-red-300 bg-red-50 p-3 text-sm text-red-900"
        >
          {error}
        </div>
      )}

      {transfers.length === 0 && !loading && !error ? (
        <p className="mt-6 text-sm text-slate-600">No transfers</p>
      ) : (
        <div className="mt-4 overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-left text-sm">
            <thead className="bg-slate-50 text-xs font-semibold uppercase tracking-wide text-slate-600">
              <tr>
                <th scope="col" className="px-3 py-2.5">
                  ID
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Recipient
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Amount
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Fee
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Total
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Status
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Created
                </th>
                <th scope="col" className="px-3 py-2.5">
                  Action
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200 bg-white text-slate-900">
              {transfers.map((transfer) => (
                <tr key={transfer.id}>
                  <td className="whitespace-nowrap px-3 py-2.5 font-medium">
                    {transfer.id}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5">
                    {transfer.recipientId}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5">
                    {transfer.amount}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5">
                    {transfer.fee}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5 font-semibold">
                    {transfer.total}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5">
                    <StatusBadge status={transfer.status} />
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5 text-slate-600">
                    {new Date(transfer.createdAt).toLocaleString()}
                  </td>
                  <td className="whitespace-nowrap px-3 py-2.5">
                    {transfer.status === "PENDING" && (
                      <button
                        type="button"
                        disabled={cancellingId === transfer.id}
                        onClick={() => handleCancel(transfer.id)}
                        className="rounded border border-red-300 bg-red-50 px-2.5 py-1 text-xs font-semibold text-red-800 hover:bg-red-100 disabled:cursor-not-allowed disabled:opacity-50"
                      >
                        {cancellingId === transfer.id ? "Cancelling…" : "Cancel"}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
