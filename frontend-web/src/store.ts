import { useEffect, useState } from "react";

// Telefonda saqlanadigan sozlamalar va o'rganilgan harflar (localStorage).
function read<T>(key: string, fallback: T): T {
  try {
    const v = localStorage.getItem(key);
    return v ? (JSON.parse(v) as T) : fallback;
  } catch {
    return fallback;
  }
}
function write(key: string, value: unknown) {
  try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* xotira to'la yoki yopiq */ }
  window.dispatchEvent(new Event("store"));
}
function useStore<T>(key: string, fallback: T): [T, (v: T) => void] {
  const [v, setV] = useState<T>(() => read(key, fallback));
  useEffect(() => {
    const h = () => setV(read(key, fallback));
    window.addEventListener("store", h);
    return () => window.removeEventListener("store", h);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key]);
  return [v, (n) => write(key, n)];
}

export type ThemeMode = "system" | "light" | "dark";
export type Settings = { theme: ThemeMode; sound: boolean };
const DEFAULTS: Settings = { theme: "system", sound: true };

export const getSettings = (): Settings => ({ ...DEFAULTS, ...read<Partial<Settings>>("arabify_settings", {}) });
export const useSettings = (): [Settings, (s: Partial<Settings>) => void] => {
  const [s, set] = useStore<Settings>("arabify_settings", DEFAULTS);
  return [{ ...DEFAULTS, ...s }, (p) => set({ ...DEFAULTS, ...s, ...p })];
};

export function applyTheme(mode: ThemeMode) {
  const root = document.documentElement;
  if (mode === "system") root.removeAttribute("data-theme");
  else root.setAttribute("data-theme", mode);
  const dark = mode === "dark" || (mode === "system" && window.matchMedia("(prefers-color-scheme: dark)").matches);
  document.querySelector('meta[name="theme-color"]')?.setAttribute("content", dark ? "#131211" : "#0e6e62");
}

/** O'rganilgan harflar (alifbodagi tartib raqami). */
export function useLearned(): [number[], (position: number, done: boolean) => void] {
  const [list, set] = useStore<number[]>("arabify_learned", []);
  return [list, (p, done) => set(done ? Array.from(new Set([...list, p])) : list.filter((x) => x !== p))];
}

export const useWelcomed = () => useStore<boolean>("arabify_welcomed", false);
export const useInstallDismissed = () => useStore<number>("arabify_install_dismissed", 0);
