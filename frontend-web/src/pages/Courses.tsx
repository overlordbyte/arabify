import { useState } from "react";
import { Link } from "react-router-dom";
import { pub, type CourseCard } from "../api";
import { formatPrice, useLoad } from "../util";
import { State } from "./ui";

export default function Courses() {
  const { data, error, loading } = useLoad(() => pub.get<CourseCard[]>("/api/catalog/courses"), []);
  const [cat, setCat] = useState("");
  const cats = Array.from(new Set(data?.map((c) => c.category) ?? []));
  const list = data?.filter((c) => !cat || c.category === cat) ?? [];

  return (
    <>
      <h1>Kurslar</h1>
      <div className="chips">
        <button className={"chip" + (cat === "" ? " on" : "")} onClick={() => setCat("")}>Hammasi</button>
        {cats.map((c) => <button key={c} className={"chip" + (cat === c ? " on" : "")} onClick={() => setCat(c)}>{c}</button>)}
      </div>
      <State loading={loading} error={error}>
        <div className="cards">
          {list.map((c) => (
            <Link key={c.id} to={"/courses/" + c.id} className="card">
              <div className="cover" style={{ background: c.coverColor }}>
                {c.coverUrl ? <img src={c.coverUrl} alt="" /> : <span className="ar">{c.coverGlyph}</span>}
              </div>
              <h3>{c.title}</h3>
              <p className="muted">{c.subtitle}</p>
              <p className="muted">{c.level} · {c.lessonCount} dars{c.materialCount ? " · " + c.materialCount + " material" : ""}</p>
              <p className="price">{formatPrice(c.price, c.free)}</p>
            </Link>
          ))}
        </div>
      </State>
    </>
  );
}
