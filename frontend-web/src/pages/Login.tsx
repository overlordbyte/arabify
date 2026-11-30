import { useState } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { api, auth } from "../api";
import { TopBar } from "../components";
import { useSession } from "../util";

/** Kirish: telefon -> Telegram bot -> 6 xonali kod. SMS yo'q. */
export default function Login() {
  const session = useSession();
  const nav = useNavigate();
  const [phone, setPhone] = useState("");
  const [name, setName] = useState("");
  const [code, setCode] = useState("");
  const [step, setStep] = useState<"phone" | "code">("phone");
  const [login, setLogin] = useState<{ token: string; botUrl: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);

  if (session) return <Navigate to="/profile" replace />;

  async function start(e: React.FormEvent) {
    e.preventDefault();
    const digits = phone.replace(/\D/g, "").replace(/^998/, "");
    if (digits.length !== 9) return setError("Telefon raqamni to'liq kiriting (90 123 45 67)");
    setBusy(true); setError(null);
    try {
      const r = await auth.start("+998" + digits);
      setLogin({ token: r.loginToken, botUrl: r.botUrl });
      setStep("code");
    } catch (err) { setError((err as Error).message); }
    setBusy(false);
  }

  async function verify(e: React.FormEvent) {
    e.preventDefault();
    if (!login) return;
    setBusy(true); setError(null);
    try {
      await auth.verify(login.token, code);
      if (name.trim()) await api.patch("/api/app/me", { fullName: name.trim() }).catch(() => undefined);
      nav("/profile");
    } catch (err) { setError((err as Error).message); }
    setBusy(false);
  }

  return (
    <>
    <TopBar title="Kirish" />
    <div className="page">
      <img src="/icons/icon-192.png" alt="" width={72} height={72} className="login-logo" />
      {step === "phone" ? (
        <form onSubmit={start} className="form">
          <p className="muted">Tasdiqlash kodi Telegram bot orqali keladi.</p>
          <label>Ismingiz (ixtiyoriy)
            <input className="input" value={name} onChange={(e) => setName(e.target.value)} placeholder="Masalan, Aziza" />
          </label>
          <label>Telefon raqam (Telegram'dagi)
            <div className="phone"><span>+998</span>
              <input className="input" inputMode="tel" value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="90 123 45 67" />
            </div>
          </label>
          {error && <p className="error">{error}</p>}
          <button className="btn btn-primary block" disabled={busy}>{busy ? "Yuborilmoqda…" : "Telegram orqali kod olish"}</button>
        </form>
      ) : (
        <form onSubmit={verify} className="form">
          <ol className="steps">
            <li><a href={login?.botUrl} target="_blank" rel="noopener noreferrer">Telegram botni oching</a> va «Raqamni ulashish» tugmasini bosing.</li>
            <li>Bot yuborgan 6 xonali kodni shu yerga yozing.</li>
          </ol>
          <input className="input code" inputMode="numeric" autoFocus maxLength={6} value={code} placeholder="000000"
            onChange={(e) => setCode(e.target.value.replace(/\D/g, "").slice(0, 6))} />
          {error && <p className="error">{error}</p>}
          <button className="btn btn-primary block" disabled={busy || code.length !== 6}>{busy ? "Tekshirilmoqda…" : "Tasdiqlash"}</button>
          <button type="button" className="btn btn-ghost block" onClick={() => { setStep("phone"); setCode(""); setError(null); }}>← Orqaga</button>
        </form>
      )}
    </div>
    </>
  );
}
