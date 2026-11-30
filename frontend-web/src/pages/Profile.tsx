import { useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { api, auth, type PurchaseItem, type UserInfo } from "../api";
import { formatPrice, useLoad, useSession } from "../util";
import { State } from "./ui";

const STATUS: Record<string, string> = { PENDING: "Kutilmoqda", PAID: "To'langan" };

export default function Profile() {
  const session = useSession();
  const nav = useNavigate();
  const me = useLoad(() => (session ? api.get<UserInfo>("/api/app/me") : Promise.resolve(null)), [session]);
  const purchases = useLoad(() => (session ? api.get<PurchaseItem[]>("/api/app/purchases") : Promise.resolve([])), [session]);
  const [name, setName] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  if (!session) return <Navigate to="/login" replace />;

  async function save() {
    await api.patch("/api/app/me", { fullName: (name ?? me.data?.fullName ?? "").trim() });
    setSaved(true);
    me.reload();
  }

  return (
    <div className="narrow">
      <h1>Profil</h1>
      <State loading={me.loading} error={me.error}>
        {me.data && (
          <div className="form">
            <p className="muted">Telefon: +{me.data.phone.replace(/^\+/, "")}</p>
            <label>Ism
              <input className="input" value={name ?? me.data.fullName ?? ""} onChange={(e) => { setName(e.target.value); setSaved(false); }} />
            </label>
            <button className="btn btn-primary" onClick={save}>Saqlash</button>
            {saved && <span className="ok">Saqlandi ✓</span>}
          </div>
        )}
      </State>

      <h2>Xaridlarim</h2>
      <State loading={purchases.loading} error={purchases.error}>
        {purchases.data?.length === 0 && <p className="muted">Hali xarid yo'q. <Link to="/courses">Kurslarni ko'rish</Link></p>}
        <div className="list">
          {purchases.data?.map((p) => (
            <div key={p.id} className="lesson">
              <Link to={"/courses/" + p.courseId}>{p.courseTitle}</Link>
              <span className="muted">{formatPrice(p.amount, p.amount === 0)} · {STATUS[p.status] ?? p.status}</span>
            </div>
          ))}
        </div>
      </State>

      <button className="btn btn-ghost" onClick={async () => { await auth.logout(); nav("/"); }}>Chiqish</button>
    </div>
  );
}
