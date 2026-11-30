import { ReactNode, useState } from "react";
import { Layout, Menu, Button, Dropdown, Avatar, Space, Typography, theme, Grid } from "antd";
import {
  DashboardOutlined,
  TeamOutlined,
  PlayCircleOutlined,
  FontSizeOutlined,
  BookOutlined,
  ShoppingCartOutlined,
  SafetyCertificateOutlined,
  HistoryOutlined,
  MoonOutlined,
  SunOutlined,
  LogoutOutlined,
  UserOutlined,
  MenuOutlined,
} from "@ant-design/icons";
import { useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../auth";

const { Sider, Header, Content } = Layout;

export default function AppLayout({ children, dark, onToggleDark }: { children: ReactNode; dark: boolean; onToggleDark: () => void }) {
  const { admin, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const { token } = theme.useToken();
  const screens = Grid.useBreakpoint();
  const [collapsed, setCollapsed] = useState(false);
  const isAdmin = admin?.role === "ADMIN";

  const items = [
    { key: "/", icon: <DashboardOutlined />, label: "Bosh sahifa" },
    { type: "group" as const, label: "Kontent" },
    { key: "/courses", icon: <PlayCircleOutlined />, label: "Kurslar" },
    { key: "/letters", icon: <FontSizeOutlined />, label: "Harflar" },
    { key: "/words", icon: <BookOutlined />, label: "Lug'at" },
    ...(isAdmin
      ? [
          { type: "group" as const, label: "Boshqaruv" },
          { key: "/users", icon: <TeamOutlined />, label: "Foydalanuvchilar" },
          { key: "/purchases", icon: <ShoppingCartOutlined />, label: "Xaridlar" },
          { key: "/admins", icon: <SafetyCertificateOutlined />, label: "Adminlar" },
          { key: "/audit", icon: <HistoryOutlined />, label: "O'zgarishlar tarixi" },
        ]
      : []),
  ];

  const selected = "/" + (location.pathname.split("/")[1] ?? "");

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Sider
        width={240}
        breakpoint="lg"
        collapsedWidth={screens.md ? 80 : 0}
        collapsed={collapsed}
        onCollapse={setCollapsed}
        trigger={null}
        style={{ background: "#0a4a42" }}
      >
        <div className="logo">
          <img src="/logo.svg" alt="" />
          {!collapsed && <span>Arabify</span>}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[selected]}
          items={items}
          onClick={(e) => {
            navigate(e.key);
            if (!screens.md) setCollapsed(true);
          }}
          style={{ background: "transparent", borderInlineEnd: 0 }}
        />
      </Sider>
      <Layout>
        <Header
          style={{
            background: token.colorBgContainer,
            padding: "0 16px",
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
            borderBottom: "1px solid " + token.colorBorderSecondary,
          }}
        >
          <Button type="text" icon={<MenuOutlined />} onClick={() => setCollapsed(!collapsed)} aria-label="Menyu" />
          <Space>
            <Button type="text" icon={dark ? <SunOutlined /> : <MoonOutlined />} onClick={onToggleDark} aria-label="Mavzu" />
            <Dropdown
              menu={{
                items: [
                  { key: "profile", icon: <UserOutlined />, label: "Profil va parol" },
                  { key: "logout", icon: <LogoutOutlined />, label: "Chiqish", danger: true },
                ],
                onClick: (e) => (e.key === "logout" ? logout() : navigate("/profile")),
              }}
            >
              <Space style={{ cursor: "pointer" }}>
                <Avatar style={{ background: "#0E6E62" }}>{admin?.username.charAt(0).toUpperCase()}</Avatar>
                {screens.sm && (
                  <span>
                    <Typography.Text strong>{admin?.fullName || admin?.username}</Typography.Text>{" "}
                    <Typography.Text type="secondary">· {admin?.role === "ADMIN" ? "Admin" : "Muharrir"}</Typography.Text>
                  </span>
                )}
              </Space>
            </Dropdown>
          </Space>
        </Header>
        <Content style={{ padding: screens.md ? 24 : 12, maxWidth: 1400, width: "100%", margin: "0 auto" }}>{children}</Content>
      </Layout>
    </Layout>
  );
}
