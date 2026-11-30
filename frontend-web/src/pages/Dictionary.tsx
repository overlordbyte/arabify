import { useEffect, useState } from "react";
import { pub, type Page, type Word } from "../api";
import { play, useLoad } from "../util";
import { State } from "./ui";

const SIZE = 20;

export default function Dictionary() {
  const [q, setQ] = useState("");
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [page, setPage] = useState(0);

  useEffect(() => {
    const t = setTimeout(() => { setQuery(q); setPage(0); }, 300);
    return () => clearTimeout(t);
  }, [q]);

  const cats = useLoad(() => pub.get<string[]>("/api/catalog/words/categories"), []);
  const words = useLoad(
    () => pub.get<Page<Word>>("/api/catalog/words?q=" + encodeURIComponent(query) + "&category=" + encodeURIComponent(category) + "&page=" + page + "&size=" + SIZE),
    [query, category, page],
  );
  const pages = words.data ? Math.max(1, Math.ceil(words.data.total / SIZE)) : 1;

  return (
    <>
      <h1>Lug'at</h1>
      <input className="input" placeholder="So'z qidirish (arabcha yoki o'zbekcha)" value={q} onChange={(e) => setQ(e.target.value)} />
      <div className="chips">
        <button className={"chip" + (category === "" ? " on" : "")} onClick={() => { setCategory(""); setPage(0); }}>Hammasi</button>
        {cats.data?.map((c) => (
          <button key={c} className={"chip" + (category === c ? " on" : "")} onClick={() => { setCategory(c); setPage(0); }}>{c}</button>
        ))}
      </div>
      <State loading={words.loading} error={words.error}>
        {words.data?.items.length === 0 && <p className="muted">Hech narsa topilmadi.</p>}
        <div className="list">
          {words.data?.items.map((w) => (
            <div key={w.id} className="word">
              <div>
                <span className="ar big">{w.arabic}</span>
                <div><strong>{w.meaning}</strong> <span className="muted">· {w.transliteration}</span></div>
                {w.exampleArabic && <div className="muted"><span className="ar">{w.exampleArabic}</span> — {w.exampleMeaning}</div>}
              </div>
              <button className="icon-btn" aria-label="Eshitish" onClick={() => play(w.audioUrl, w.arabic)}>🔊</button>
            </div>
          ))}
        </div>
        <div className="row between">
          <button className="btn btn-ghost" disabled={page === 0} onClick={() => setPage(page - 1)}>← Oldingi</button>
          <span className="muted">{page + 1} / {pages}</span>
          <button className="btn btn-ghost" disabled={page + 1 >= pages} onClick={() => setPage(page + 1)}>Keyingi →</button>
        </div>
      </State>
    </>
  );
}
