import { useMemo, useState } from "react";
import { pub, type Letter } from "../api";
import { Volume2 } from "lucide-react";
import { State, TopBar } from "../components";
import { play, useLoad } from "../util";

const ROUNDS = 10;

function shuffle<T>(a: T[]): T[] {
  const r = [...a];
  for (let i = r.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [r[i], r[j]] = [r[j], r[i]];
  }
  return r;
}

export default function Quiz() {
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const [game, setGame] = useState(0);
  const [i, setI] = useState(0);
  const [score, setScore] = useState(0);
  const [picked, setPicked] = useState<number | null>(null);

  const questions = useMemo(() => {
    if (!data) return [];
    return shuffle(data).slice(0, ROUNDS).map((answer) => ({
      answer,
      options: shuffle([answer, ...shuffle(data.filter((l) => l.id !== answer.id)).slice(0, 3)]),
    }));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [data, game]);

  const q = questions[i];
  const done = i >= questions.length && questions.length > 0;

  function pick(l: Letter) {
    if (picked !== null) return;
    setPicked(l.id);
    if (l.id === q.answer.id) setScore((s) => s + 1);
  }
  function next() {
    setPicked(null);
    setI(i + 1);
  }
  function restart() {
    setGame(game + 1); setI(0); setScore(0); setPicked(null);
  }

  return (
    <>
      <TopBar title="Harf o'yini" />
      <div className="page">
      <State loading={loading} error={error}>
        {done ? (
          <div className="result">
            <h2>Natija: {score} / {questions.length}</h2>
            <button className="btn btn-primary" onClick={restart}>Qayta o'ynash</button>
          </div>
        ) : q ? (
          <>
            <p className="muted">Savol {i + 1} / {questions.length}</p>
            <button className="btn btn-primary block" onClick={() => play(q.answer.audioUrl, q.answer.arabicName)}><Volume2 size={18} /> Eshitish</button>
            <div className="options">
              {q.options.map((o) => {
                const state = picked === null ? "" : o.id === q.answer.id ? " right" : o.id === picked ? " wrong" : "";
                return <button key={o.id} className={"option ar" + state} onClick={() => pick(o)}>{o.glyph}</button>;
              })}
            </div>
            {picked !== null && (
              <div className="row between">
                <span>{picked === q.answer.id ? "To'g'ri! 🎉" : "To'g'ri javob: " + q.answer.name + " (" + q.answer.sound + ")"}</span>
                <button className="btn btn-primary" onClick={next}>{i + 1 >= questions.length ? "Yakunlash" : "Keyingi"}</button>
              </div>
            )}
          </>
        ) : null}
      </State>
      </div>
    </>
  );
}
