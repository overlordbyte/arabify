// Arabify service worker: ilova qobig'i oflayn ochiladi, katalog oxirgi ko'rilgan holda qoladi.
// Versiyani oshirsangiz eski keshlar o'chadi. Shaxsiy API (/api/app, /api/auth) HECH QACHON keshlanmaydi.
const VERSION = "v1";
const SHELL = "arabify-shell-" + VERSION;
const RUNTIME = "arabify-rt-" + VERSION;

self.addEventListener("install", (event) => {
  event.waitUntil(
    caches.open(SHELL).then((c) => c.addAll(["/", "/manifest.webmanifest", "/logo.svg", "/icons/icon-192.png"])),
  );
});

self.addEventListener("activate", (event) => {
  event.waitUntil(
    (async () => {
      for (const k of await caches.keys()) {
        if (k !== SHELL && k !== RUNTIME) await caches.delete(k);
      }
      await self.clients.claim();
    })(),
  );
});

// Sahifa "Yangilash" bosganda yangi versiya darhol faollashadi.
self.addEventListener("message", (event) => {
  if (event.data === "SKIP_WAITING") self.skipWaiting();
});

async function networkFirst(request, cacheName, timeoutMs) {
  const cache = await caches.open(cacheName);
  try {
    const res = await Promise.race([
      fetch(request),
      new Promise((_, rej) => setTimeout(() => rej(new Error("timeout")), timeoutMs)),
    ]);
    if (res && res.ok) cache.put(request, res.clone());
    return res;
  } catch (e) {
    const hit = await cache.match(request);
    if (hit) return hit;
    throw e;
  }
}

async function staleWhileRevalidate(request, cacheName) {
  const cache = await caches.open(cacheName);
  const hit = await cache.match(request);
  const fetched = fetch(request)
    .then((res) => {
      if (res && (res.ok || res.type === "opaque")) cache.put(request, res.clone());
      return res;
    })
    .catch(() => hit);
  return hit || fetched;
}

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;
  const url = new URL(req.url);

  // Shrift fayllari (Google Fonts)
  if (url.hostname === "fonts.googleapis.com" || url.hostname === "fonts.gstatic.com") {
    event.respondWith(staleWhileRevalidate(req, RUNTIME));
    return;
  }
  if (url.origin !== self.location.origin) return;

  // Katalog: internet bo'lsa yangisi, bo'lmasa oxirgi ko'rilgani
  if (url.pathname.startsWith("/api/catalog/")) {
    event.respondWith(networkFirst(req, RUNTIME, 4000));
    return;
  }
  if (url.pathname.startsWith("/api/")) return; // shaxsiy ma'lumot: tarmoqdan

  // Sahifalar (SPA): tarmoq, bo'lmasa keshlangan "/"
  if (req.mode === "navigate") {
    event.respondWith(
      fetch(req)
        .then((res) => {
          const copy = res.clone();
          caches.open(SHELL).then((c) => c.put("/", copy));
          return res;
        })
        .catch(() => caches.match("/")),
    );
    return;
  }

  // Hash'li fayllar, ikonkalar, 3D model: keshdan, fonda yangilanadi
  if (url.pathname.startsWith("/assets/") || url.pathname.startsWith("/icons/") || url.pathname.startsWith("/head/")) {
    event.respondWith(staleWhileRevalidate(req, RUNTIME));
  }
});
