"use client";

import { useState } from "react";
import { CreateTransferForm } from "@/components/CreateTransferForm";
import { HealthBadge } from "@/components/HealthBadge";
import { TransferList } from "@/components/TransferList";
import type { Transfer } from "@/lib/api";

export default function Home() {
  const [customerId, setCustomerId] = useState(1);
  const [refreshKey, setRefreshKey] = useState(0);

  function handleCreated(transfer: Transfer) {
    setCustomerId(transfer.customerId);
    setRefreshKey((k) => k + 1);
  }

  return (
    <main className="min-h-screen bg-slate-50 px-4 py-8 text-slate-900 sm:px-6 lg:px-8">
      <div className="mx-auto max-w-5xl space-y-6">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <h1 className="text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">
            Wiremit Transfers
          </h1>
          <HealthBadge />
        </header>

        <aside
          aria-label="Seeded test data"
          className="rounded-lg border border-slate-200 bg-slate-100 px-4 py-3 text-xs text-slate-700 sm:text-sm"
        >
          <span className="font-semibold text-slate-900">Seeded test data:</span>{" "}
          customer 1 owns recipients 1 and 2; customer 2 owns recipient 3;
          customer 3 owns recipients 4 and 5; customer 4 has none.
        </aside>

        <CreateTransferForm onCreated={handleCreated} />

        <TransferList customerId={customerId} refreshKey={refreshKey} />
      </div>
    </main>
  );
}
