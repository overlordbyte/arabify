import { useEffect, useRef } from "react";
import { Navigate, Route, Routes, useLocation } from "react-router-dom";
import { OfflineBar, TabBar, UpdateToast } from "./components";
import { applyTheme } from "./store";
import { useSettings, useWelcomed } from "./store";
import Welcome from "./pages/Welcome";
import Home from "./pages/Home";
import Alphabet from "./pages/Alphabet";
import LetterPage from "./pages/LetterPage";
import Pronounce from "./pages/Pronounce";
import Dictionary from "./pages/Dictionary";
import Courses from "./pages/Courses";
import CoursePage from "./pages/CoursePage";
import Quiz from "./pages/Quiz";
import Login from "./pages/Login";
import Profile from "./pages/Profile";

const NO_TABS = ["/welcome", "/login"];

export default function App() {
  const { pathname } = useLocation();
  const screen = useRef<HTMLDivElement>(null);
  const [settings] = useSettings();
  const [welcomed] = useWelcomed();

  useEffect(() => {
    applyTheme(settings.theme);
    const mq = window.matchMedia("(prefers-color-scheme: dark)");
    const h = () => settings.theme === "system" && applyTheme("system");
    // Eski Safari faqat addListener'ni biladi
    if (mq.addEventListener) mq.addEventListener("change", h); else mq.addListener(h);
    return () => { if (mq.removeEventListener) mq.removeEventListener("change", h); else mq.removeListener(h); };
  }, [settings.theme]);
  useEffect(() => screen.current?.scrollTo(0, 0), [pathname]);

  return (
    <div className="app">
      <OfflineBar />
      <div className="screen" ref={screen}>
        <Routes>
          <Route path="/welcome" element={<Welcome />} />
          <Route path="/" element={welcomed ? <Home /> : <Navigate to="/welcome" replace />} />
          <Route path="/alphabet" element={<Alphabet />} />
          <Route path="/alphabet/:position" element={<LetterPage />} />
          <Route path="/pronounce/:position" element={<Pronounce />} />
          <Route path="/dictionary" element={<Dictionary />} />
          <Route path="/courses" element={<Courses />} />
          <Route path="/courses/:id" element={<CoursePage />} />
          <Route path="/quiz" element={<Quiz />} />
          <Route path="/login" element={<Login />} />
          <Route path="/profile" element={<Profile />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
      {!NO_TABS.includes(pathname) && <TabBar />}
      <UpdateToast />
    </div>
  );
}
