import { useEffect, useState } from "react";
import { Search, Volume2 } from "lucide-react";
import { pub, type Page, type Word } from "../api";
import { State, TopBar } from "../components";
import { play, useLoad } from "../util";

const SIZE = 20;

export default function Dictionary() {
  const [q, setQ] = useState("");
  const [query, setQuery] = useState("");
  const [category, setCategory] = useState("");
  const [page, setPage] = useState(0);
  const [items, setItems] = useState<Word[]>([]);

  useEffect(() => {
    const t = setTimeout(() => setQuery(q), 300);
    return () => clearTimeout(t);
  }, [q]);
  useEffect(() => { setPage(0); setItems([]); }, [query, category]);

  const cats = useLoad(() => pub.get<string[]>("/api/catalog/words/categories"), []);
  const words = useLoad(
    () => pub.get<Page<Word>>("/api/catalog/words?q=" + encodeURIComponent(query) + "&category=" + encodeURIComponent(category) + "&page=" + page + "&size=" + SIZE),
    [query, category, page],
  );
  useEffect(() => {
    if (words.data) setItems((prev) => (words.data!.page === 0 ? words.data!.items : [...prev, ...words.data!.items]));
  }, [words.data]);

  const more = words.data ? items.length < words.data.total : false;

  return (
    <>
      <TopBar title="Lug'at" back={false} />
      <div className="page">
        <div className="search">
          <Search size={18} />
          <input placeholder="Arabcha yoki o'zbekcha qidiring" value={q} onChange={(e) => setQ(e.target.value)} />
        </div>
        <div className="chips scroll">
          <button className={"chip" + (category === "" ? " on" : "")} onClick={() => setCategory("")}>Hammasi</button>
          {cats.data?.map((c) => <button key={c} className={"chip" + (category === c ? " on" : "")} onClick={() => setCategory(c)}>{c}</button>)}
        </div>
        <State loading={words.loading && items.length === 0} error={words.error}>
          {items.length === 0 && <p className="muted center pad">Hech narsa topilmadi.</p>}
          <div className="list">
            {items.map((w) => (
              <div key={w.id} className="word">
                <div className="grow">
                  <span className="ar big">{w.arabic}</span>
                  <div><strong>{w.meaning}</strong> <span className="muted">· {w.transliteration}</span></div>
                  {w.exampleArabic && <div className="muted small"><span className="ar">{w.exampleArabic}</span> — {w.exampleMeaning}</div>}
                </div>
                <button className="icon-btn round" aria-label="Eshitish" onClick={() => play(w.audioUrl, w.arabic)}><Volume2 size={20} /></button>
              </div>
            ))}
          </div>
          {more && <button className="btn btn-ghost block" disabled={words.loading} onClick={() => setPage(page + 1)}>{words.loading ? "Yuklanmoqda…" : "Yana ko'rsatish"}</button>}
        </State>
      </div>
    </>
  );
}
