import { useEffect, useState } from "react";
import { Card, Col, Row, Statistic, Tooltip, Typography, Skeleton, Flex } from "antd";
import { TeamOutlined, PlayCircleOutlined, BookOutlined, ClockCircleOutlined, DollarOutlined, CheckCircleOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import dayjs from "dayjs";
import { api } from "../api";
import { useAuth } from "../auth";
import { Dashboard, DayValue } from "../types";
import { money } from "../format";
import PageHeader from "../components/PageHeader";

function BarChart({ data, format }: { data: DayValue[]; format: (v: number) => string }) {
  const max = Math.max(1, ...data.map((d) => d.value));
  return (
    <>
      <div className="bar-chart">
        {data.map((d) => (
          <Tooltip key={d.date} title={`${dayjs(d.date).format("DD.MM")}: ${format(d.value)}`}>
            <div className="bar" style={{ height: `${(d.value / max) * 100}%` }} />
          </Tooltip>
        ))}
      </div>
      <Flex justify="space-between" style={{ marginTop: 6 }}>
        <Typography.Text type="secondary">{dayjs(data[0]?.date).format("DD.MM")}</Typography.Text>
        <Typography.Text type="secondary">Bugun</Typography.Text>
      </Flex>
    </>
  );
}

export default function DashboardPage() {
  const [data, setData] = useState<Dashboard | null>(null);
  const { admin } = useAuth();
  const navigate = useNavigate();
  const isAdmin = admin?.role === "ADMIN";

  useEffect(() => {
    api.get<Dashboard>("/api/admin/dashboard").then(setData);
  }, []);

  if (!data) return <Skeleton active />;

  const cards = [
    { title: "Foydalanuvchilar", value: data.users, extra: `+${data.newUsers30d} so'nggi 30 kunda`, icon: <TeamOutlined />, to: isAdmin ? "/users" : null },
    { title: "Kurslar", value: data.courses, extra: `${data.publishedCourses} tasi katalogda`, icon: <PlayCircleOutlined />, to: "/courses" },
    { title: "Lug'atdagi so'zlar", value: data.words, extra: `${data.letters} harf`, icon: <BookOutlined />, to: "/words" },
  ];
  if (isAdmin) {
    cards.push({ title: "To'lov kutilmoqda", value: data.pendingPurchases ?? 0, extra: `${data.paidPurchases} ta to'langan xarid`, icon: <ClockCircleOutlined />, to: "/purchases" });
  }

  return (
    <>
      <PageHeader title={`Xush kelibsiz, ${admin?.fullName || admin?.username}`} subtitle="Arabify bo'yicha umumiy ko'rinish" />
      <Row gutter={[16, 16]}>
        {cards.map((c) => (
          <Col xs={24} sm={12} xl={6} key={c.title}>
            <Card hoverable={!!c.to} onClick={() => c.to && navigate(c.to)}>
              <Statistic title={c.title} value={c.value} prefix={c.icon} />
              <Typography.Text type="secondary">{c.extra}</Typography.Text>
            </Card>
          </Col>
        ))}
      </Row>
      <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
        <Col xs={24} lg={12}>
          <Card title="Ro'yxatdan o'tganlar, 30 kun">
            <BarChart data={data.signupsByDay} format={(v) => `${v} kishi`} />
          </Card>
        </Col>
        {isAdmin && data.revenueByDay && (
        <Col xs={24} lg={12}>
          <Card
            title="Tushum, 30 kun"
            extra={
              <Flex gap={16}>
                <Statistic value={data.revenue30d ?? 0} formatter={(v) => money(Number(v))} prefix={<DollarOutlined />} valueStyle={{ fontSize: 16 }} />
                <Statistic value={data.revenueTotal ?? 0} formatter={(v) => "jami " + money(Number(v))} prefix={<CheckCircleOutlined />} valueStyle={{ fontSize: 16 }} />
              </Flex>
            }
          >
            <BarChart data={data.revenueByDay} format={money} />
          </Card>
        </Col>
        )}
      </Row>
    </>
  );
}
