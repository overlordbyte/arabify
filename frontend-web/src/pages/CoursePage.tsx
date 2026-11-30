import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { Check, Download, Lock, Play } from "lucide-react";
import { State, TopBar } from "../components";
import { api, pub, type CourseDetail, type FileLink, type LessonItem, type PurchaseItem } from "../api";
import { formatDuration, formatPrice, useLoad, useSession } from "../util";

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
    <>
    <TopBar title={data?.course.title ?? "Kurs"} />
    <State loading={loading} error={error}>
      {data && (
        <div className="page">
          <div className="course-head" style={{ background: data.course.coverColor }}>
            <span className="ar huge">{data.course.coverGlyph}</span>
          </div>
          <h2 className="first">{data.course.title}</h2>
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
                  <strong>{l.position}. {l.title}</strong> {l.completed && <Check size={16} className="ok inline" />}
                  <div className="muted">{l.moduleTitle}{l.durationSec ? " · " + formatDuration(l.durationSec) : ""}{l.freePreview ? " · bepul ko'rish" : ""}</div>
                  {l.description && <div className="muted">{l.description}</div>}
                </div>
                <div className="row">
                  {l.locked ? <Lock size={18} className="muted" /> : !l.hasVideo ? <span className="muted">video yo'q</span> : session ? (
                    <>
                      <button className="btn btn-primary btn-sm" onClick={() => openLesson(l)}><Play size={14} /> Ko'rish</button>
                      {!l.completed && <button className="btn btn-ghost btn-sm" onClick={() => complete(l)}><Check size={14} /> Tugatdim</button>}
                    </>
                  ) : <Link to="/login" className="btn btn-ghost btn-sm">Kirish</Link>}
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
                    {m.locked ? <Lock size={18} className="muted" /> : <button className="btn btn-ghost btn-sm" onClick={() => download(m.id)}><Download size={14} /> Yuklab olish</button>}
                  </div>
                ))}
              </div>
            </>
          )}
        </div>
      )}
    </State>
    </>
  );
}
