import { useEffect, useState } from "react";
import { hasSession } from "./api";
import { getSettings } from "./store";

/** Brauzerning arabcha nutq sintezi: ovozli fayl bo'lmaganda ishlatiladi. */
export function speak(text: string) {
  if (!getSettings().sound || !("speechSynthesis" in window)) return;
  window.speechSynthesis.cancel();
  const u = new SpeechSynthesisUtterance(text);
  u.lang = "ar-SA";
  u.rate = 0.8;
  window.speechSynthesis.speak(u);
}

let current: HTMLAudioElement | null = null;

/** Ovozli fayl bo'lsa uni, bo'lmasa arabcha nutq sintezini o'ynatadi. */
export function play(audioUrl: string | null, fallbackText: string) {
  current?.pause();
  if (!getSettings().sound) return;
  if (audioUrl) {
    current = new Audio(audioUrl);
    current.play().catch(() => speak(fallbackText));
  } else {
    speak(fallbackText);
  }
}

export function formatPrice(price: number, free: boolean): string {
  return free || price === 0 ? "Bepul" : price.toLocaleString("uz-UZ").replace(/,/g, " ") + " so'm";
}

export function formatDuration(sec: number): string {
  const m = Math.floor(sec / 60);
  const s = sec % 60;
  return m + ":" + String(s).padStart(2, "0");
}

/** Sessiya bor-yo'qligi; kirish/chiqishda yangilanadi. */
export function useSession(): boolean {
  const [on, setOn] = useState(hasSession());
  useEffect(() => {
    const h = () => setOn(hasSession());
    window.addEventListener("auth-changed", h);
    return () => window.removeEventListener("auth-changed", h);
  }, []);
  return on;
}

/** Ma'lumot yuklash: yuklanmoqda / xato / tayyor. */
export function useLoad<T>(fn: () => Promise<T>, deps: unknown[]) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [tick, setTick] = useState(0);
  useEffect(() => {
    let alive = true;
    setLoading(true);
    setError(null);
    fn()
      .then((d) => alive && setData(d))
      .catch((e: Error) => alive && setError(e.message))
      .finally(() => alive && setLoading(false));
    return () => {
      alive = false;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, tick]);
  return { data, error, loading, reload: () => setTick((t) => t + 1) };
}

/** Harfning 4 shakli (alohida, boshida, o'rtada, oxirida). */
export function letterForms(glyph: string, joinsLeft: boolean): { label: string; glyph: string }[] {
  const t = "ـ";
  return joinsLeft
    ? [
        { label: "Alohida", glyph },
        { label: "Boshida", glyph: glyph + t },
        { label: "O'rtada", glyph: t + glyph + t },
        { label: "Oxirida", glyph: t + glyph },
      ]
    : [
        { label: "Alohida", glyph },
        { label: "Boshida", glyph },
        { label: "O'rtada", glyph: t + glyph },
        { label: "Oxirida", glyph: t + glyph },
      ];
}
