import type { ReactNode } from "react";

export function State({ loading, error, children }: { loading: boolean; error: string | null; children: ReactNode }) {
  if (loading) return <p className="muted">Yuklanmoqda…</p>;
  if (error) return <p className="error">{error}</p>;
  return <>{children}</>;
}
