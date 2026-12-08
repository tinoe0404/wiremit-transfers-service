export type TransferStatus = "PENDING" | "PAID" | "FAILED" | "CANCELLED";

export interface Transfer {
  id: number;
  customerId: number;
  recipientId: number;
  amount: number;
  fee: number;
  total: number;
  status: TransferStatus;
  createdAt: string;
}

export class ApiError extends Error {
  readonly status: number;

  constructor(status: number, message: string) {
    super(message);
    this.name = "ApiError";
    this.status = status;
  }
}

export function errorMessage(err: unknown, fallback: string): string {
  return err instanceof ApiError ? err.message : fallback;
}

async function parseErrorMessage(res: Response): Promise<string> {
  const fallback = `Something went wrong (HTTP ${res.status})`;
  try {
    const body: unknown = await res.json();
    if (
      typeof body === "object" &&
      body !== null &&
      "detail" in body &&
      typeof (body as { detail: unknown }).detail === "string" &&
      (body as { detail: string }).detail.length > 0
    ) {
      return (body as { detail: string }).detail;
    }
  } catch {
    // Response was not JSON; fall back to HTTP status message.
  }
  return fallback;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const res = await fetch(`/api${path}`, {
    ...init,
    cache: "no-store",
  });
  if (!res.ok) {
    throw new ApiError(res.status, await parseErrorMessage(res));
  }
  return (await res.json()) as T;
}

export async function getHealth(): Promise<boolean> {
  try {
    const res = await fetch("/api/health", { cache: "no-store" });
    if (res.ok === false) return false;
    const data: unknown = await res.json();
    return (
      typeof data === "object" &&
      data !== null &&
      "status" in data &&
      (data as { status: unknown }).status === "ok"
    );
  } catch {
    return false;
  }
}

export async function createTransfer(
  customerId: number,
  recipientId: number,
  amount: number | string,
): Promise<Transfer> {
  return request<Transfer>("/transfers", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      customerId,
      recipientId,
      // Parse only when building the JSON body so no client-side rounding or money math occurs.
      amount: Number(amount),
    }),
  });
}

export async function cancelTransfer(id: number): Promise<Transfer> {
  return request<Transfer>(`/transfers/${encodeURIComponent(String(id))}/cancel`, {
    method: "PATCH",
  });
}

export async function listTransfers(
  customerId: number,
  status?: TransferStatus,
): Promise<Transfer[]> {
  const query = status ? `?status=${encodeURIComponent(status)}` : "";
  return request<Transfer[]>(
    `/customers/${encodeURIComponent(String(customerId))}/transfers${query}`,
  );
}
