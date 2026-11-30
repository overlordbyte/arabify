import { Link, useParams } from "react-router-dom";
import { pub, type Letter } from "../api";
import { letterForms, play, useLoad } from "../util";
import { State } from "./ui";

export default function LetterPage() {
  const position = Number(useParams().position);
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const letter = data?.find((l) => l.position === position);
  const prev = data?.find((l) => l.position === position - 1);
  const next = data?.find((l) => l.position === position + 1);

  return (
    <State loading={loading} error={error}>
      {!letter ? (
        <p className="muted">Harf topilmadi. <Link to="/alphabet">Alifboga qaytish</Link></p>
      ) : (
        <>
          <p><Link to="/alphabet">← Alifbo</Link></p>
          <div className="letter-hero">
            <span className="ar huge">{letter.glyph}</span>
            <div>
              <h1>{letter.name} <span className="ar">{letter.arabicName}</span></h1>
              <p className="muted">Tovush: <strong>{letter.sound}</strong> · {letter.ipa}</p>
              <button className="btn btn-primary" onClick={() => play(letter.audioUrl, letter.arabicName)}>🔊 Eshitish</button>
            </div>
          </div>

          <h2>Shakllari</h2>
          <div className="forms">
            {letterForms(letter.glyph, letter.joinsLeft).map((f) => (
              <div key={f.label} className="letter-tile"><span className="ar">{f.glyph}</span><span className="muted">{f.label}</span></div>
            ))}
          </div>
          {!letter.joinsLeft && <p className="muted">Bu harf o'zidan keyingi harfga ulanmaydi.</p>}

          <h2>Qanday talaffuz qilinadi</h2>
          <p>{letter.hint}</p>
          <ol className="steps">{letter.steps.map((s, i) => <li key={i}>{s}</li>)}</ol>
          {letter.tip && <p className="tip">💡 {letter.tip}</p>}

          <div className="row between">
            {prev ? <Link className="btn btn-ghost" to={"/alphabet/" + prev.position}>← {prev.name}</Link> : <span />}
            {next ? <Link className="btn btn-ghost" to={"/alphabet/" + next.position}>{next.name} →</Link> : <span />}
          </div>
        </>
      )}
    </State>
  );
}
