import dayjs from "dayjs";

export function money(amount: number): string {
  return amount.toLocaleString("ru-RU").replace(/,/g, " ") + " so'm";
}

export function dateTime(value: string | null | undefined): string {
  return value ? dayjs(value).format("DD.MM.YYYY HH:mm") : "—";
}

export function phone(value: string): string {
  // 998901234567 -> +998 90 123 45 67
  const m = value.match(/^(998)(\d{2})(\d{3})(\d{2})(\d{2})$/);
  return m ? `+${m[1]} ${m[2]} ${m[3]} ${m[4]} ${m[5]}` : "+" + value;
}

export function fileSize(bytes: number): string {
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(0) + " KB";
  return (bytes / 1024 / 1024).toFixed(1) + " MB";
}

export function duration(seconds: number): string {
  const m = Math.floor(seconds / 60);
  const s = seconds % 60;
  return `${m}:${s.toString().padStart(2, "0")}`;
}

export const purchaseStatus: Record<string, { label: string; color: string }> = {
  PENDING: { label: "To'lov kutilmoqda", color: "gold" },
  PAID: { label: "To'langan", color: "green" },
  CANCELLED: { label: "Bekor qilingan", color: "default" },
  REFUNDED: { label: "Qaytarilgan", color: "red" },
};
