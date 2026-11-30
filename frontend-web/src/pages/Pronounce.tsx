import { useEffect, useRef, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { Pause, Play, Volume2 } from "lucide-react";
import { pub, type Letter } from "../api";
import { State, TopBar } from "../components";
import { play, useLoad } from "../util";

type HeadApi = {
  setPose(name: string, ms: number): void;
  setView(v: string): void;
  setCut(on: boolean): void;
  setLayers(l: { skin: boolean; bone: boolean; teeth: boolean }): void;
};

const VIEWS = [["front", "Old"], ["mouth", "Og'iz"], ["side", "Yon"]] as const;
const PHASES = ["Tayyorlanish", "Talaffuz", "Qo'yib yuborish"];

/** 3D bosh modeli: harf qanday talaffuz qilinishini ko'rsatadi (til, lablar, jag'). */
export default function Pronounce() {
  const nav = useNavigate();
  const position = Number(useParams().position);
  const { data, error, loading } = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const frame = useRef<HTMLIFrameElement>(null);
  const timer = useRef<number[]>([]);
  const [ready, setReady] = useState(false);
  const [phase, setPhase] = useState(0);
  const [playing, setPlaying] = useState(false);
  const [view, setView] = useState("front");
  const [cut, setCut] = useState(false);
  const [slow, setSlow] = useState(false);
  const [layers, setLayers] = useState({ skin: true, bone: false, teeth: true });

  const letter = data?.find((l) => l.position === position);
  const head = (): HeadApi | undefined => (frame.current?.contentWindow as unknown as { head?: HeadApi } | null)?.head;
  const dur = slow ? 900 : 450;

  useEffect(() => {
    const h = (e: MessageEvent) => e.data === "arabify-head-ready" && e.origin === location.origin && setReady(true);
    window.addEventListener("message", h);
    return () => window.removeEventListener("message", h);
  }, []);
  useEffect(() => () => timer.current.forEach(clearTimeout), []);

  const poseName = !letter ? "rest" : phase === 1 ? letter.pose : phase === 2 ? "release" : "rest";
  useEffect(() => { if (ready) head()?.setPose(poseName, dur); }, [ready, poseName, dur]);
  useEffect(() => { if (ready) head()?.setView(view); }, [ready, view]);
  useEffect(() => { if (ready) head()?.setCut(cut); }, [ready, cut]);
  useEffect(() => { if (ready) head()?.setLayers(layers); }, [ready, layers]);

  function stop() { timer.current.forEach(clearTimeout); timer.current = []; setPlaying(false); setPhase(0); }
  function run() {
    if (!letter) return;
    if (playing) return stop();
    const step = slow ? 1600 : 900;
    setPlaying(true); setPhase(0);
    const at = (ms: number, fn: () => void) => timer.current.push(window.setTimeout(fn, ms));
    at(step * 0.6, () => setPhase(1));
    at(step * 1.6, () => { setPhase(2); play(letter.audioUrl, letter.arabicName); });
    at(step * 2.8, () => { setPhase(0); setPlaying(false); });
  }
  function toggleCut() { const n = !cut; setCut(n); if (n) setView("side"); }
  const go = (p: number) => { stop(); nav("/pronounce/" + p, { replace: true }); };

  return (
    <>
      <TopBar title="3D talaffuz" />
      <State loading={loading} error={error}>
        <div className="page tight">
          <div className="letter-strip">
            {data?.map((l) => (
              <button key={l.id} className={"strip-item ar" + (l.position === position ? " on" : "")} onClick={() => go(l.position)}>{l.glyph}</button>
            ))}
          </div>

          <div className="stage">
            <iframe ref={frame} src="/head/head.html" title="3D bosh modeli" />
            {!ready && <div className="stage-load muted">3D model yuklanmoqda…</div>}
          </div>

          {letter && (
            <>
              <div className="row between">
                <div><span className="ar big">{letter.glyph}</span> <strong>{letter.name}</strong> <span className="muted">· {letter.sound}</span></div>
                <button className="btn btn-ghost btn-sm" onClick={() => play(letter.audioUrl, letter.arabicName)}><Volume2 size={16} /> Ovoz</button>
              </div>
              <div className="phases">
                {PHASES.map((p, i) => (
                  <button key={p} className={"phase" + (phase === i ? " on" : "")} onClick={() => { stop(); setPhase(i); }}>
                    <span>{i + 1}</span>{p}
                  </button>
                ))}
              </div>
              <p className="muted">{letter.steps[phase] ?? letter.hint}</p>
              <button className="btn btn-primary block" disabled={!ready} onClick={run}>
                {playing ? <><Pause size={18} /> To'xtatish</> : <><Play size={18} /> Talaffuzni ko'rsatish</>}
              </button>
            </>
          )}

          <div className="chips">
            {VIEWS.map(([v, label]) => <button key={v} className={"chip" + (view === v ? " on" : "")} onClick={() => setView(v)}>{label}</button>)}
            <button className={"chip" + (cut ? " on" : "")} onClick={toggleCut}>Kesim</button>
            <button className={"chip" + (slow ? " on" : "")} onClick={() => setSlow(!slow)}>Sekin</button>
          </div>
          <div className="chips">
            {(["skin", "bone", "teeth"] as const).map((k) => (
              <button key={k} className={"chip" + (layers[k] ? " on" : "")} onClick={() => setLayers({ ...layers, [k]: !layers[k] })}>
                {{ skin: "Teri", bone: "Suyak", teeth: "Tishlar" }[k]}
              </button>
            ))}
          </div>
        </div>
      </State>
    </>
  );
}
