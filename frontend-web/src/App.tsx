import { useEffect } from "react";
import { Link, NavLink, Route, Routes, useLocation } from "react-router-dom";
import { useSession } from "./util";
import Home from "./pages/Home";
import Alphabet from "./pages/Alphabet";
import LetterPage from "./pages/LetterPage";
import Dictionary from "./pages/Dictionary";
import Courses from "./pages/Courses";
import CoursePage from "./pages/CoursePage";
import Quiz from "./pages/Quiz";
import Login from "./pages/Login";
import Profile from "./pages/Profile";

export default function App() {
  const session = useSession();
  const { pathname } = useLocation();
  useEffect(() => window.scrollTo(0, 0), [pathname]);

  return (
    <>
      <header className="header">
        <div className="wrap header-in">
          <Link to="/" className="brand">
            <img src="/logo.svg" alt="" width={28} height={28} /> Arabify
          </Link>
          <nav className="nav">
            <NavLink to="/alphabet">Alifbo</NavLink>
            <NavLink to="/dictionary">Lug'at</NavLink>
            <NavLink to="/courses">Kurslar</NavLink>
            <NavLink to="/quiz">O'yin</NavLink>
          </nav>
          {session ? (
            <Link to="/profile" className="btn btn-ghost">Profil</Link>
          ) : (
            <Link to="/login" className="btn btn-primary">Kirish</Link>
          )}
        </div>
      </header>
      <main className="wrap main">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/alphabet" element={<Alphabet />} />
          <Route path="/alphabet/:position" element={<LetterPage />} />
          <Route path="/dictionary" element={<Dictionary />} />
          <Route path="/courses" element={<Courses />} />
          <Route path="/courses/:id" element={<CoursePage />} />
          <Route path="/quiz" element={<Quiz />} />
          <Route path="/login" element={<Login />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="*" element={<p className="muted">Sahifa topilmadi. <Link to="/">Bosh sahifa</Link></p>} />
        </Routes>
      </main>
      <footer className="footer wrap">© Arabify · arab tilini o'zbek tilida o'rganing</footer>
    </>
  );
}
