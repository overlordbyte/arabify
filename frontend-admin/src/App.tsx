import { useState } from "react";
import { ConfigProvider, theme, App as AntApp, Spin } from "antd";
import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./auth";
import AppLayout from "./components/AppLayout";
import LoginPage from "./pages/LoginPage";
import DashboardPage from "./pages/DashboardPage";
import UsersPage from "./pages/UsersPage";
import CoursesPage from "./pages/CoursesPage";
import CourseEditPage from "./pages/CourseEditPage";
import LettersPage from "./pages/LettersPage";
import WordsPage from "./pages/WordsPage";
import PurchasesPage from "./pages/PurchasesPage";
import AdminsPage from "./pages/AdminsPage";
import AuditPage from "./pages/AuditPage";
import ProfilePage from "./pages/ProfilePage";

const DARK_KEY = "arabify_admin_dark";

export default function App() {
  const [dark, setDark] = useState(localStorage.getItem(DARK_KEY) === "1");

  function toggleDark() {
    localStorage.setItem(DARK_KEY, dark ? "0" : "1");
    setDark(!dark);
  }

  return (
    <ConfigProvider
      theme={{
        algorithm: dark ? theme.darkAlgorithm : theme.defaultAlgorithm,
        token: { colorPrimary: "#0E6E62", borderRadius: 10, fontFamily: "Manrope, system-ui, sans-serif" },
      }}
    >
      <AntApp>
        <AuthProvider>
          <AppRoutes dark={dark} onToggleDark={toggleDark} />
        </AuthProvider>
      </AntApp>
    </ConfigProvider>
  );
}

function AppRoutes({ dark, onToggleDark }: { dark: boolean; onToggleDark: () => void }) {
  const { admin, loading } = useAuth();

  if (loading) {
    return <Spin fullscreen />;
  }
  if (!admin) {
    return (
      <Routes>
        <Route path="*" element={<LoginPage />} />
      </Routes>
    );
  }

  const isAdmin = admin.role === "ADMIN";
  return (
    <AppLayout dark={dark} onToggleDark={onToggleDark}>
      <Routes>
        <Route path="/" element={<DashboardPage />} />
        <Route path="/courses" element={<CoursesPage />} />
        <Route path="/courses/:id" element={<CourseEditPage />} />
        <Route path="/letters" element={<LettersPage />} />
        <Route path="/words" element={<WordsPage />} />
        {isAdmin && <Route path="/users" element={<UsersPage />} />}
        {isAdmin && <Route path="/purchases" element={<PurchasesPage />} />}
        {isAdmin && <Route path="/admins" element={<AdminsPage />} />}
        {isAdmin && <Route path="/audit" element={<AuditPage />} />}
        <Route path="/profile" element={<ProfilePage />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AppLayout>
  );
}
