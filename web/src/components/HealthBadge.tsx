"use client";

import { useEffect, useState } from "react";
import { getHealth } from "@/lib/api";

export function HealthBadge() {
  const [online, setOnline] = useState<boolean | null>(null);

  useEffect(() => {
    let active = true;
    getHealth().then((ok) => {
      if (active) setOnline(ok);
    });
    return () => {
      active = false;
    };
  }, []);

  if (online === null) {
    return (
      <span className="inline-flex items-center rounded-full border border-slate-300 bg-slate-100 px-3 py-1 text-xs font-medium text-slate-700">
        Checking API…
      </span>
    );
  }

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-semibold ${
        online
          ? "border-emerald-300 bg-emerald-100 text-emerald-900"
          : "border-red-300 bg-red-100 text-red-900"
      }`}
    >
      <span
        aria-hidden="true"
        className={`h-2 w-2 rounded-full ${online ? "bg-emerald-600" : "bg-red-600"}`}
      />
      {online ? "API online" : "API offline"}
    </span>
  );
}
