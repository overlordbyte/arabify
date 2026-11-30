import { Link } from "react-router-dom";
import { pub, type Letter } from "../api";
import { play, useLoad } from "../util";
import { State } from "./ui";

export default function Alphabet() {
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  return (
    <>
      <h1>Arab alifbosi</h1>
      <p className="muted">Harfni bosing: shakllari va talaffuzi ochiladi. 🔊 — ovozini eshitish.</p>
      <State loading={loading} error={error}>
        <div className="letters">
          {data?.map((l) => (
            <div key={l.id} className="letter-tile">
              <Link to={"/alphabet/" + l.position} className="letter-link">
                <span className="ar">{l.glyph}</span>
                <strong>{l.name}</strong>
                <span className="muted">{l.sound}</span>
              </Link>
              <button className="icon-btn" aria-label={l.name + " ovozi"} onClick={() => play(l.audioUrl, l.arabicName)}>🔊</button>
            </div>
          ))}
        </div>
      </State>
    </>
  );
}
