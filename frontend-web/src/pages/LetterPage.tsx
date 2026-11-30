import { Link, useNavigate, useParams } from "react-router-dom";
import { Box, Check, Volume2 } from "lucide-react";
import { pub, type Letter } from "../api";
import { State, TopBar } from "../components";
import { useLearned } from "../store";
import { letterForms, play, useLoad } from "../util";

export default function LetterPage() {
  const position = Number(useParams().position);
  const nav = useNavigate();
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const [learned, setLearned] = useLearned();
  const letter = data?.find((l) => l.position === position);
  const next = data?.find((l) => l.position === position + 1);
  const prev = data?.find((l) => l.position === position - 1);
  const done = learned.includes(position);

  return (
    <>
      <TopBar title={letter ? letter.name : "Harf"} />
      <State loading={loading} error={error}>
        {!letter ? <p className="muted pad">Harf topilmadi.</p> : (
          <div className="page">
            <div className="letter-card">
              <span className="ar huge">{letter.glyph}</span>
              <div className="muted">{letter.arabicName} · <strong>{letter.sound}</strong> · {letter.ipa}</div>
              <button className="btn btn-primary" onClick={() => play(letter.audioUrl, letter.arabicName)}><Volume2 size={18} /> Eshitish</button>
            </div>

            <h2>Shakllari</h2>
            <div className="forms">
              {letterForms(letter.glyph, letter.joinsLeft).map((f) => (
                <div key={f.label} className="letter-tile"><span className="ar">{f.glyph}</span><span className="muted small">{f.label}</span></div>
              ))}
            </div>
            {!letter.joinsLeft && <p className="muted small">Bu harf o'zidan keyingi harfga ulanmaydi.</p>}

            <h2>Talaffuz</h2>
            <p>{letter.hint}</p>
            <ol className="steps">{letter.steps.map((s, i) => <li key={i}>{s}</li>)}</ol>
            {letter.tip && <p className="tip">{letter.tip}</p>}
            <Link to={"/pronounce/" + letter.position} className="btn btn-ghost block"><Box size={18} /> 3D modelda ko'rish</Link>

            <button
              className={"btn block " + (done ? "btn-ghost" : "btn-primary")}
              onClick={() => { setLearned(position, !done); if (!done && next) nav("/alphabet/" + next.position, { replace: true }); }}
            >
              <Check size={18} /> {done ? "O'rganilgan (bekor qilish)" : next ? "O'rgandim — keyingisi" : "O'rgandim"}
            </button>
            <div className="row between">
              {prev ? <Link className="muted" to={"/alphabet/" + prev.position} replace>← {prev.name}</Link> : <span />}
              {next ? <Link className="muted" to={"/alphabet/" + next.position} replace>{next.name} →</Link> : <span />}
            </div>
          </div>
        )}
      </State>
    </>
  );
}
