import { Component, type ErrorInfo, type ReactNode } from "react";

/** Ilova yiqilsa qora/oq ekran o'rniga xato matnini va tuzatish tugmasini ko'rsatadi. */
export default class ErrorBoundary extends Component<{ children: ReactNode }, { error: Error | null }> {
  state = { error: null as Error | null };

  static getDerivedStateFromError(error: Error) {
    return { error };
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    console.error("Arabify xatosi:", error, info.componentStack);
  }

  /** Eski kesh sababli bo'lsa ham tuzaladi: service worker va keshlarni o'chirib, qayta yuklaydi. */
  async reset() {
    try {
      for (const r of await navigator.serviceWorker.getRegistrations()) await r.unregister();
      for (const k of await caches.keys()) await caches.delete(k);
    } catch { /* qo'llanmasa o'tkazib yuboramiz */ }
    window.location.href = "/";
  }

  render() {
    if (!this.state.error) return this.props.children;
    return (
      <div style={{ padding: 24, maxWidth: 480, margin: "0 auto", fontFamily: "system-ui, sans-serif", color: "inherit" }}>
        <h2>Nimadir noto'g'ri ketdi</h2>
        <p>Ilova kutilmagan xatoga duch keldi. Quyidagi tugma keshni tozalab, qayta yuklaydi.</p>
        <button onClick={() => this.reset()} style={{ minHeight: 48, padding: "0 20px", borderRadius: 14, border: 0, background: "#0e6e62", color: "#fff", fontWeight: 800, fontSize: 16 }}>
          Tozalab qayta yuklash
        </button>
        <pre style={{ marginTop: 16, whiteSpace: "pre-wrap", fontSize: 12, opacity: 0.7 }}>{String(this.state.error.message)}</pre>
      </div>
    );
  }
}
