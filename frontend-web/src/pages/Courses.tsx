import { useState } from "react";
import { Link } from "react-router-dom";
import { api, pub, type CourseCard, type PurchaseItem } from "../api";
import { State, TopBar } from "../components";
import { formatPrice, useLoad, useSession } from "../util";

export default function Courses() {
  const session = useSession();
  const [tab, setTab] = useState<"all" | "mine">("all");
  const courses = useLoad(() => pub.get<CourseCard[]>("/api/catalog/courses"), []);
  const purchases = useLoad(() => (session ? api.get<PurchaseItem[]>("/api/app/purchases") : Promise.resolve([] as PurchaseItem[])), [session]);

  const paid = new Set(purchases.data?.filter((p) => p.status === "PAID").map((p) => p.courseId));
  const list = (courses.data ?? []).filter((c) => tab === "all" || c.free || paid.has(c.id));

  return (
    <>
      <TopBar title="Kurslar" back={false} />
      <div className="page">
        <div className="segment">
          <button className={tab === "all" ? "on" : ""} onClick={() => setTab("all")}>Katalog</button>
          <button className={tab === "mine" ? "on" : ""} onClick={() => setTab("mine")}>Mening kurslarim</button>
        </div>
        <State loading={courses.loading} error={courses.error}>
          {list.length === 0 && <p className="muted center pad">Bu yerda hali kurs yo'q.</p>}
          <div className="cards">
            {list.map((c) => (
              <Link key={c.id} to={"/courses/" + c.id} className="card">
                <div className="cover" style={{ background: c.coverColor }}>
                  {c.coverUrl ? <img src={c.coverUrl} alt="" /> : <span className="ar">{c.coverGlyph}</span>}
                </div>
                <div className="card-body">
                  <strong>{c.title}</strong>
                  <span className="muted small">{c.subtitle}</span>
                  <span className="muted small">{c.level} · {c.lessonCount} dars</span>
                  <span className="price">{paid.has(c.id) ? "Sotib olingan" : formatPrice(c.price, c.free)}</span>
                </div>
              </Link>
            ))}
          </div>
        </State>
      </div>
    </>
  );
}
