import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api, pub, type CourseDetail, type FileLink, type LessonItem, type PurchaseItem } from "../api";
import { formatDuration, formatPrice, useLoad, useSession } from "../util";
import { State } from "./ui";

export default function CoursePage() {
  const id = Number(useParams().id);
  const session = useSession();
  const { data, error, loading, reload } = useLoad(
    () => (session ? api.get<CourseDetail>("/api/app/courses/" + id) : pub.get<CourseDetail>("/api/catalog/courses/" + id)),
    [id, session],
  );
  const [video, setVideo] = useState<{ lesson: LessonItem; url: string } | null>(null);
  const [msg, setMsg] = useState<string | null>(null);

  async function run(fn: () => Promise<void>) {
    setMsg(null);
    try { await fn(); } catch (e) { setMsg((e as Error).message); }
  }

  const openLesson = (lesson: LessonItem) => run(async () => {
    const link = await api.get<FileLink>("/api/app/lessons/" + lesson.id + "/video");
    setVideo({ lesson, url: link.url });
  });
  const complete = (lesson: LessonItem) => run(async () => {
    await api.post("/api/app/lessons/" + lesson.id + "/complete");
    reload();
  });
  const purchase = () => run(async () => {
    await api.post<PurchaseItem>("/api/app/courses/" + id + "/purchase");
    setMsg("So'rov yuborildi. To'lov tasdiqlangach kurs ochiladi.");
    reload();
  });
  const download = (mid: number) => run(async () => {
    const link = await api.get<FileLink>("/api/app/materials/" + mid + "/download");
    window.open(link.url, "_blank", "noopener");
  });

  return (
    <State loading={loading} error={error}>
      {data && (
        <>
          <p><Link to="/courses">← Kurslar</Link></p>
          <div className="course-head" style={{ background: data.course.coverColor }}>
            <span className="ar huge">{data.course.coverGlyph}</span>
          </div>
          <h1>{data.course.title}</h1>
          <p className="muted">{data.course.subtitle} · {data.course.level}</p>
          <p>{data.description}</p>
          {data.whatYouLearn.length > 0 && (
            <>
              <h2>Nimani o'rganasiz</h2>
              <ul className="checks">{data.whatYouLearn.map((w, i) => <li key={i}>{w}</li>)}</ul>
            </>
          )}

          {!data.hasAccess && (
            <div className="buy">
              <strong className="price">{formatPrice(data.course.price, data.course.free)}</strong>
              {!session ? (
                <Link to="/login" className="btn btn-primary">Kirish va sotib olish</Link>
              ) : data.purchaseStatus === "PENDING" ? (
                <span className="muted">To'lov tasdiqlanishi kutilmoqda…</span>
              ) : (
                <button className="btn btn-primary" onClick={purchase}>Sotib olish</button>
              )}
            </div>
          )}
          {msg && <p className="error">{msg}</p>}

          {video && (
            <div className="player">
              <h3>{video.lesson.title}</h3>
              <video src={video.url} controls autoPlay playsInline />
            </div>
          )}

          <h2>Darslar</h2>
          <div className="list">
            {data.lessons.map((l) => (
              <div key={l.id} className="lesson">
                <div>
                  <strong>{l.position}. {l.title}</strong> {l.completed && <span className="ok">✓</span>}
                  <div className="muted">{l.moduleTitle}{l.durationSec ? " · " + formatDuration(l.durationSec) : ""}{l.freePreview ? " · bepul ko'rish" : ""}</div>
                  {l.description && <div className="muted">{l.description}</div>}
                </div>
                <div className="row">
                  {l.locked ? <span title="Yopiq">🔒</span> : !l.hasVideo ? <span className="muted">video yo'q</span> : session ? (
                    <>
                      <button className="btn btn-ghost" onClick={() => openLesson(l)}>▶ Ko'rish</button>
                      {!l.completed && <button className="btn btn-ghost" onClick={() => complete(l)}>Tugatdim</button>}
                    </>
                  ) : <Link to="/login" className="btn btn-ghost">Kirish</Link>}
                </div>
              </div>
            ))}
          </div>

          {data.materials.length > 0 && (
            <>
              <h2>Materiallar</h2>
              <div className="list">
                {data.materials.map((m) => (
                  <div key={m.id} className="lesson">
                    <div><strong>{m.title}</strong> <span className="muted">{m.fileType} · {(m.sizeBytes / 1024 / 1024).toFixed(1)} MB</span></div>
                    {m.locked ? <span>🔒</span> : <button className="btn btn-ghost" onClick={() => download(m.id)}>Yuklab olish</button>}
                  </div>
                ))}
              </div>
            </>
          )}
        </>
      )}
    </State>
  );
}
