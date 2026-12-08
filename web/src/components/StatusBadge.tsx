"use client";

import type { TransferStatus } from "@/lib/api";

const STATUS_STYLES: Record<TransferStatus, string> = {
  PENDING: "bg-amber-100 text-amber-900 border-amber-300",
  PAID: "bg-emerald-100 text-emerald-900 border-emerald-300",
  FAILED: "bg-red-100 text-red-900 border-red-300",
  CANCELLED: "bg-slate-200 text-slate-800 border-slate-300",
};

interface StatusBadgeProps {
  status: TransferStatus;
}

export function StatusBadge({ status }: StatusBadgeProps) {
  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${STATUS_STYLES[status]}`}
    >
      {status}
    </span>
  );
}
