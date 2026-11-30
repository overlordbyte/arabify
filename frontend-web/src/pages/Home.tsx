import { Link } from "react-router-dom";
import { Box, Check, Gamepad2, Lock, Play } from "lucide-react";
import { pub, type Letter } from "../api";
import { InstallCard, State } from "../components";
import { useLearned } from "../store";
import { useLoad, useSession } from "../util";

const PER_LESSON = 2;

export default function Home() {
  const session = useSession();
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const [learned] = useLearned();

  const lessons: Letter[][] = [];
  data?.forEach((l, i) => { (lessons[Math.floor(i / PER_LESSON)] ??= []).push(l); });
  const doneAt = (g: Letter[]) => g.every((l) => learned.includes(l.position));
  const current = lessons.findIndex((g) => !doneAt(g));
  const pct = data ? Math.round((learned.length / data.length) * 100) : 0;

  return (
    <div className="page">
      <div className="hello">
        <div>
          <div className="muted small">Salom!</div>
          <h1>Bugun nima o'rganamiz?</h1>
        </div>
      </div>
      <InstallCard />

      <div className="progress-card">
        <div className="row between"><strong>Alifbo</strong><span className="muted">{learned.length} / {data?.length ?? 28} harf</span></div>
        <div className="bar"><div style={{ width: pct + "%" }} /></div>
      </div>

      {!session && (
        <Link to="/login" className="promo">
          <strong>Natijalarni saqlang</strong>
          <span className="muted small">Kirib, kurslar va xaridlaringizni yo'qotmang →</span>
        </Link>
      )}

      <div className="quick">
        <Link to="/quiz" className="quick-item"><Gamepad2 size={26} /><span>Harf o'yini</span></Link>
        <Link to="/pronounce/1" className="quick-item"><Box size={26} /><span>3D talaffuz</span></Link>
      </div>

      <h2>Dars yo'li</h2>
      <State loading={loading} error={error}>
        <div className="path">
          {lessons.map((g, i) => {
            const done = doneAt(g);
            const state = done ? "done" : i === current ? "current" : "next";
            const offset = [0, 46, 0, -46][i % 4];
            return (
              <div key={i} className="path-row" style={{ transform: `translateX(${offset}px)` }}>
                <Link to={"/alphabet/" + g[0].position} className={"node " + state} aria-label={g.map((l) => l.name).join(", ")}>
                  {done ? <Check size={30} /> : state === "current" ? <Play size={28} fill="currentColor" /> : state === "next" ? <span className="ar">{g[0].glyph}</span> : <Lock size={24} />}
                </Link>
                <div className="node-label">
                  <strong className="ar">{g.map((l) => l.glyph).join(" ")}</strong>
                  <span className="muted small">{g.map((l) => l.name).join(" · ")}</span>
                </div>
              </div>
            );
          })}
        </div>
      </State>
    </div>
  );
}
