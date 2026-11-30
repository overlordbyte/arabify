import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { LogOut, Moon, Smartphone, Sun, Volume2, VolumeX } from "lucide-react";
import { api, auth, type PurchaseItem, type UserInfo } from "../api";
import { InstallCard, State, TopBar } from "../components";
import { useInstall } from "../pwa";
import { useLearned, useSettings, type ThemeMode } from "../store";
import { formatPrice, useLoad, useSession } from "../util";

const STATUS: Record<string, string> = { PENDING: "Kutilmoqda", PAID: "To'langan" };
const THEMES: [ThemeMode, string][] = [["system", "Tizim"], ["light", "Yorug'"], ["dark", "Qorong'i"]];

export default function Profile() {
  const session = useSession();
  const nav = useNavigate();
  const { standalone } = useInstall();
  const [settings, setSettings] = useSettings();
  const [learned] = useLearned();
  const me = useLoad(() => (session ? api.get<UserInfo>("/api/app/me") : Promise.resolve(null)), [session]);
  const purchases = useLoad(() => (session ? api.get<PurchaseItem[]>("/api/app/purchases") : Promise.resolve([] as PurchaseItem[])), [session]);
  const [name, setName] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  async function save() {
    await api.patch("/api/app/me", { fullName: (name ?? me.data?.fullName ?? "").trim() });
    setSaved(true);
    me.reload();
  }
  const shownName = me.data?.fullName || "Mehmon";

  return (
    <>
      <TopBar title="Profil" back={false} />
      <div className="page">
        <div className="profile-head">
          <div className="avatar">{shownName.charAt(0).toUpperCase()}</div>
          <div>
            <strong>{shownName}</strong>
            <div className="muted small">{session ? (me.data ? "+" + me.data.phone.replace(/^\+/, "") : "…") : "Kirmagansiz"} · {learned.length} harf o'rganilgan</div>
          </div>
        </div>

        {!session && (
          <Link to="/login" className="btn btn-primary block">Telegram orqali kirish</Link>
        )}

        {session && (
          <State loading={me.loading} error={me.error}>
            {me.data && (
              <div className="form">
                <label>Ismingiz
                  <input className="input" value={name ?? me.data.fullName ?? ""} onChange={(e) => { setName(e.target.value); setSaved(false); }} />
                </label>
                <button className="btn btn-ghost" onClick={save}>Saqlash</button>
                {saved && <span className="ok">Saqlandi</span>}
              </div>
            )}
          </State>
        )}

        <h2>Sozlamalar</h2>
        <div className="settings">
          <div className="setting">
            <span>Mavzu</span>
            <div className="segment small">
              {THEMES.map(([m, label]) => (
                <button key={m} className={settings.theme === m ? "on" : ""} onClick={() => setSettings({ theme: m })}>
                  {m === "light" ? <Sun size={14} /> : m === "dark" ? <Moon size={14} /> : <Smartphone size={14} />} {label}
                </button>
              ))}
            </div>
          </div>
          <div className="setting">
            <span>Ovoz</span>
            <button className={"switch" + (settings.sound ? " on" : "")} role="switch" aria-checked={settings.sound} onClick={() => setSettings({ sound: !settings.sound })}>
              {settings.sound ? <Volume2 size={16} /> : <VolumeX size={16} />} {settings.sound ? "Yoqilgan" : "O'chiq"}
            </button>
          </div>
        </div>

        {!standalone && <InstallCard always />}

        {session && (
          <>
            <h2>Xaridlarim</h2>
            <State loading={purchases.loading} error={purchases.error}>
              {purchases.data?.length === 0 && <p className="muted">Hali xarid yo'q. <Link to="/courses">Kurslarni ko'rish</Link></p>}
              <div className="list">
                {purchases.data?.map((p) => (
                  <div key={p.id} className="lesson">
                    <Link to={"/courses/" + p.courseId}>{p.courseTitle}</Link>
                    <span className="muted small">{formatPrice(p.amount, p.amount === 0)} · {STATUS[p.status] ?? p.status}</span>
                  </div>
                ))}
              </div>
            </State>
            <button className="btn btn-ghost block danger" onClick={async () => { await auth.logout(); nav("/"); }}><LogOut size={18} /> Chiqish</button>
          </>
        )}
      </div>
    </>
  );
}
