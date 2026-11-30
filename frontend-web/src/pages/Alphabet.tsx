import { Link } from "react-router-dom";
import { Box, Check, Volume2 } from "lucide-react";
import { pub, type Letter } from "../api";
import { State, TopBar } from "../components";
import { useLearned } from "../store";
import { play, useLoad } from "../util";

export default function Alphabet() {
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const [learned] = useLearned();
  return (
    <>
      <TopBar title="Alifbo" back={false} right={<Link to="/pronounce/1" className="icon-btn" aria-label="3D talaffuz"><Box size={22} /></Link>} />
      <div className="page">
        <p className="muted">Harfni bosing — dars ochiladi. <Volume2 size={14} className="inline" /> — ovozini eshitish.</p>
        <State loading={loading} error={error}>
          <div className="letters">
            {data?.map((l) => (
              <div key={l.id} className={"letter-tile" + (learned.includes(l.position) ? " learned" : "")}>
                <Link to={"/alphabet/" + l.position} className="letter-link">
                  <span className="ar">{l.glyph}</span>
                  <strong>{l.name}</strong>
                </Link>
                <button className="tile-sound" aria-label={l.name + " ovozi"} onClick={() => play(l.audioUrl, l.arabicName)}><Volume2 size={15} /></button>
                {learned.includes(l.position) && <Check className="tile-check" size={14} />}
              </div>
            ))}
          </div>
        </State>
      </div>
    </>
  );
}
