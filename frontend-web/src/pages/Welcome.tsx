import { Link, useNavigate } from "react-router-dom";
import { Box, Gamepad2, Volume2 } from "lucide-react";
import { InstallCard } from "../components";
import { useWelcomed } from "../store";

export default function Welcome() {
  const nav = useNavigate();
  const [, setWelcomed] = useWelcomed();
  const start = (to: string) => { setWelcomed(true); nav(to, { replace: true }); };
  return (
    <div className="welcome">
      <img src="/icons/icon-512.png" alt="Arabify" width={120} height={120} className="welcome-logo" />
      <h1>Arabify</h1>
      <p className="lead">Arab tilini o'zbek tilida, noldan o'rganing</p>
      <ul className="features">
        <li><Volume2 size={22} /> 28 harf — ovozi va talaffuzi bilan</li>
        <li><Box size={22} /> 3D model: til va jag' qanday turishini ko'ring</li>
        <li><Gamepad2 size={22} /> Lug'at, o'yinlar va kurslar</li>
      </ul>
      <div className="grow" />
      <InstallCard always />
      <button className="btn btn-primary block" onClick={() => start("/")}>Boshlash</button>
      <Link className="btn btn-ghost block" to="/login" onClick={() => setWelcomed(true)}>Hisobim bor — kirish</Link>
    </div>
  );
}
