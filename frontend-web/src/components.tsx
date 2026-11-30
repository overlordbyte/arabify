import { useEffect, useState, type ReactNode } from "react";
import { NavLink, useNavigate } from "react-router-dom";
import { BookOpen, ChevronLeft, Download, GraduationCap, Home, Languages, Share, SquarePlus, User, WifiOff, X } from "lucide-react";
import { useInstall, useOnline } from "./pwa";
import { useInstallDismissed } from "./store";

export function TopBar({ title, back = true, right }: { title: string; back?: boolean; right?: ReactNode }) {
  const nav = useNavigate();
  return (
    <div className="topbar">
      {back ? (
        <button className="icon-btn" aria-label="Orqaga" onClick={() => (window.history.length > 1 ? nav(-1) : nav("/"))}>
          <ChevronLeft size={24} />
        </button>
      ) : <span className="icon-btn" />}
      <h1 className="topbar-title">{title}</h1>
      <div className="topbar-right">{right}</div>
    </div>
  );
}

const TABS = [
  { to: "/", label: "Yo'l", icon: Home, end: true },
  { to: "/alphabet", label: "Alifbo", icon: Languages, end: false },
  { to: "/dictionary", label: "Lug'at", icon: BookOpen, end: false },
  { to: "/courses", label: "Kurslar", icon: GraduationCap, end: false },
  { to: "/profile", label: "Profil", icon: User, end: false },
];

export function TabBar() {
  return (
    <nav className="tabbar" aria-label="Asosiy menyu">
      {TABS.map(({ to, label, icon: Icon, end }) => (
        <NavLink key={to} to={to} end={end} className="tab">
          <Icon size={24} strokeWidth={2.2} />
          <span>{label}</span>
        </NavLink>
      ))}
    </nav>
  );
}

/** "Ilovani o'rnating" kartasi. O'rnatilgan bo'lsa yoki brauzer qo'llamasa ko'rinmaydi. */
export function InstallCard({ always = false }: { always?: boolean }) {
  const { canPrompt, needsManual, install } = useInstall();
  const [dismissed, setDismissed] = useInstallDismissed();
  const [sheet, setSheet] = useState(false);
  const hidden = !always && Date.now() - dismissed < 7 * 24 * 3600 * 1000;
  if ((!canPrompt && !needsManual) || hidden) return null;

  return (
    <>
      <div className="install-card">
        <img src="/icons/icon-192.png" alt="" width={44} height={44} />
        <div className="grow">
          <strong>Ilovani o'rnating</strong>
          <div className="muted small">Bosh ekranda, oflayn ham ishlaydi</div>
        </div>
        <button className="btn btn-primary btn-sm" onClick={() => (canPrompt ? install() : setSheet(true))}>
          <Download size={16} /> O'rnatish
        </button>
        {!always && <button className="icon-btn" aria-label="Yopish" onClick={() => setDismissed(Date.now())}><X size={18} /></button>}
      </div>
      {sheet && (
        <div className="sheet-bg" onClick={() => setSheet(false)}>
          <div className="sheet" onClick={(e) => e.stopPropagation()}>
            <h3>iPhone'ga o'rnatish</h3>
            <ol className="steps">
              <li>Safari pastidagi <Share size={16} className="inline" /> «Ulashish» tugmasini bosing.</li>
              <li>«Bosh ekranga qo'shish» <SquarePlus size={16} className="inline" /> ni tanlang.</li>
              <li>«Qo'shish» ni bosing — Arabify ilova sifatida ochiladi.</li>
            </ol>
            <p className="muted small">Faqat Safari brauzerida ishlaydi.</p>
            <button className="btn btn-primary block" onClick={() => setSheet(false)}>Tushunarli</button>
          </div>
        </div>
      )}
    </>
  );
}

/** Yangi versiya tayyor bo'lganda pastdan chiqadigan xabar. */
export function UpdateToast() {
  const [worker, setWorker] = useState<ServiceWorker | null>(null);
  useEffect(() => {
    const h = (e: Event) => setWorker((e as CustomEvent<ServiceWorker>).detail);
    window.addEventListener("sw-update", h);
    return () => window.removeEventListener("sw-update", h);
  }, []);
  if (!worker) return null;
  return (
    <div className="toast">
      <span>Yangi versiya tayyor</span>
      <button className="btn btn-primary btn-sm" onClick={() => worker.postMessage("SKIP_WAITING")}>Yangilash</button>
    </div>
  );
}

export function OfflineBar() {
  if (useOnline()) return null;
  return <div className="offline"><WifiOff size={14} /> Internet yo'q — saqlangan ma'lumotlar ko'rsatilmoqda</div>;
}

export function State({ loading, error, children }: { loading: boolean; error: string | null; children: ReactNode }) {
  if (loading) return <div className="center muted pad">Yuklanmoqda…</div>;
  if (error) return <p className="error pad">{error}</p>;
  return <>{children}</>;
}
