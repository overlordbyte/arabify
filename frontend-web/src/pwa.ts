import { useEffect, useState } from "react";

// ---- O'rnatish ("Ilovani o'rnatish") ----
interface BeforeInstallPromptEvent extends Event {
  prompt(): Promise<void>;
  userChoice: Promise<{ outcome: "accepted" | "dismissed" }>;
}

let deferred: BeforeInstallPromptEvent | null = null;

// Brauzer o'rnatishga tayyor bo'lganda shu hodisani beradi; uni ushlab, o'zimizning tugmadan chaqiramiz.
window.addEventListener("beforeinstallprompt", (e) => {
  e.preventDefault();
  deferred = e as BeforeInstallPromptEvent;
  window.dispatchEvent(new Event("pwa-state"));
});
window.addEventListener("appinstalled", () => {
  deferred = null;
  window.dispatchEvent(new Event("pwa-state"));
});

export const isStandalone = () =>
  window.matchMedia("(display-mode: standalone)").matches || (navigator as { standalone?: boolean }).standalone === true;

const ua = navigator.userAgent;
// iPadOS Safari o'zini Mac deb tanishtiradi
export const isIOS = /iPad|iPhone|iPod/.test(ua) || (navigator.platform === "MacIntel" && navigator.maxTouchPoints > 1);

export function useInstall() {
  const [, force] = useState(0);
  useEffect(() => {
    const h = () => force((n) => n + 1);
    window.addEventListener("pwa-state", h);
    return () => window.removeEventListener("pwa-state", h);
  }, []);
  const standalone = isStandalone();
  return {
    standalone,
    /** Android/desktop Chrome: tizim o'rnatish oynasini ochish mumkin */
    canPrompt: !standalone && deferred !== null,
    /** iPhone/iPad: faqat qo'lda ("Bosh ekranga qo'shish") */
    needsManual: !standalone && isIOS,
    async install(): Promise<boolean> {
      if (!deferred) return false;
      await deferred.prompt();
      const { outcome } = await deferred.userChoice;
      deferred = null;
      window.dispatchEvent(new Event("pwa-state"));
      return outcome === "accepted";
    },
  };
}

// ---- Service worker va yangilanish ----
export function registerServiceWorker() {
  if (!("serviceWorker" in navigator)) return;
  window.addEventListener("load", () => {
    navigator.serviceWorker
      .register("/sw.js")
      .then((reg) => {
        const notify = (w: ServiceWorker | null) => {
          // yangi versiya tayyor va eskisi hali boshqarmoqda: foydalanuvchiga taklif qilamiz
          if (w && navigator.serviceWorker.controller) {
            window.dispatchEvent(new CustomEvent("sw-update", { detail: w }));
          }
        };
        notify(reg.waiting);
        reg.addEventListener("updatefound", () => {
          const w = reg.installing;
          w?.addEventListener("statechange", () => w.state === "installed" && notify(w));
        });
        setInterval(() => reg.update().catch(() => undefined), 60 * 60 * 1000);
      })
      .catch(() => undefined);
    let reloaded = false;
    navigator.serviceWorker.addEventListener("controllerchange", () => {
      if (!reloaded) {
        reloaded = true;
        window.location.reload();
      }
    });
  });
}

export function useOnline(): boolean {
  const [on, setOn] = useState(navigator.onLine);
  useEffect(() => {
    const u = () => setOn(true), d = () => setOn(false);
    window.addEventListener("online", u);
    window.addEventListener("offline", d);
    return () => { window.removeEventListener("online", u); window.removeEventListener("offline", d); };
  }, []);
  return on;
}
