import { Link } from "react-router-dom";
import { pub, type CourseCard, type Letter } from "../api";
import { formatPrice, useLoad } from "../util";

export default function Home() {
  const letters = useLoad(() => pub.get<Letter[]>("/api/catalog/letters"), []);
  const courses = useLoad(() => pub.get<CourseCard[]>("/api/catalog/courses"), []);

  return (
    <>
      <section className="hero">
        <h1>Arab tilini <span className="accent">noldan</span> o'rganing</h1>
        <p className="lead">28 harf, to'g'ri talaffuz, lug'at va kurslar. Hammasi o'zbek tilida.</p>
        <div className="row">
          <Link to="/alphabet" className="btn btn-primary">Alifbodan boshlash</Link>
          <Link to="/courses" className="btn btn-ghost">Kurslar</Link>
        </div>
      </section>

      <section>
        <h2>Alifbo</h2>
        <div className="letters small">
          {letters.data?.slice(0, 14).map((l) => (
            <Link key={l.id} to={"/alphabet/" + l.position} className="letter-tile">
              <span className="ar">{l.glyph}</span>
              <span className="muted">{l.name}</span>
            </Link>
          ))}
        </div>
        <p><Link to="/alphabet">Barcha 28 harf →</Link></p>
      </section>

      <section>
        <h2>Kurslar</h2>
        <div className="cards">
          {courses.data?.slice(0, 3).map((c) => (
            <Link key={c.id} to={"/courses/" + c.id} className="card">
              <div className="cover" style={{ background: c.coverColor }}><span className="ar">{c.coverGlyph}</span></div>
              <h3>{c.title}</h3>
              <p className="muted">{c.subtitle}</p>
              <p className="price">{formatPrice(c.price, c.free)}</p>
            </Link>
          ))}
        </div>
      </section>
    </>
  );
}
