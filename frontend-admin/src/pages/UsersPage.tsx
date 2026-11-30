import { useEffect, useState } from "react";
import { App, Badge, Button, Card, Descriptions, Drawer, Empty, Form, Input, Modal, Popconfirm, Select, Table, Tag, Typography } from "antd";
import { GiftOutlined, SearchOutlined, StopOutlined, CheckOutlined } from "@ant-design/icons";
import { api } from "../api";
import { CourseRow, Page, UserPurchase, UserRow } from "../types";
import { dateTime, money, phone, purchaseStatus } from "../format";
import PageHeader from "../components/PageHeader";

export default function UsersPage() {
  const [data, setData] = useState<Page<UserRow> | null>(null);
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [selected, setSelected] = useState<number | null>(null);

  function load() {
    const params = new URLSearchParams({ q, page: String(page), size: "20" });
    api.get<Page<UserRow>>("/api/admin/users?" + params).then(setData);
  }

  useEffect(load, [q, page]);

  return (
    <>
      <PageHeader title="Foydalanuvchilar" subtitle="Telegram orqali tasdiqlangan ilova foydalanuvchilari" />
      <Card styles={{ body: { padding: 0 } }}>
        <div style={{ padding: 16 }}>
          <Input
            allowClear
            prefix={<SearchOutlined />}
            placeholder="Telefon yoki ism bo'yicha qidirish"
            style={{ maxWidth: 360 }}
            onChange={(e) => {
              setPage(0);
              setQ(e.target.value.replace(/[\s+]/g, ""));
            }}
          />
        </div>
        <Table
          rowKey="id"
          loading={!data}
          dataSource={data?.items}
          scroll={{ x: 800 }}
          onRow={(u) => ({ onClick: () => setSelected(u.id), style: { cursor: "pointer" } })}
          pagination={{ current: page + 1, pageSize: 20, total: data?.total, onChange: (p) => setPage(p - 1), showSizeChanger: false }}
          columns={[
            { title: "ID", dataIndex: "id", width: 70 },
            { title: "Telefon", dataIndex: "phone", render: phone },
            { title: "Ism", dataIndex: "fullName", render: (n: string | null) => n || <Typography.Text type="secondary">—</Typography.Text> },
            { title: "Telegram", dataIndex: "telegramLinked", width: 110, render: (t: boolean) => (t ? <Badge status="success" text="Ulangan" /> : <Badge status="default" text="Yo'q" />) },
            { title: "Ro'yxatdan o'tgan", dataIndex: "createdAt", width: 170, render: dateTime },
            { title: "Oxirgi kirish", dataIndex: "lastLoginAt", width: 170, render: dateTime },
            { title: "Holat", dataIndex: "blocked", width: 120, render: (b: boolean) => (b ? <Tag color="red">Bloklangan</Tag> : <Tag color="green">Faol</Tag>) },
          ]}
        />
      </Card>
      <UserDrawer userId={selected} onClose={() => setSelected(null)} onChanged={load} />
    </>
  );
}

function UserDrawer({ userId, onClose, onChanged }: { userId: number | null; onClose: () => void; onChanged: () => void }) {
  const [detail, setDetail] = useState<{ user: UserRow; purchases: UserPurchase[] } | null>(null);
  const [grantOpen, setGrantOpen] = useState(false);
  const { message } = App.useApp();

  function load() {
    if (userId) api.get<{ user: UserRow; purchases: UserPurchase[] }>("/api/admin/users/" + userId).then(setDetail);
  }

  useEffect(() => {
    setDetail(null);
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [userId]);

  async function setBlocked(blocked: boolean) {
    await api.post("/api/admin/users/" + userId + "/block", { blocked });
    message.success(blocked ? "Foydalanuvchi bloklandi" : "Blokdan chiqarildi");
    load();
    onChanged();
  }

  const user = detail?.user;
  return (
    <Drawer open={!!userId} onClose={onClose} width={Math.min(620, window.innerWidth)} title={user ? phone(user.phone) : ""} loading={!detail}>
      {user && (
        <>
          <Descriptions column={1} bordered size="small">
            <Descriptions.Item label="ID">{user.id}</Descriptions.Item>
            <Descriptions.Item label="Ism">{user.fullName || "—"}</Descriptions.Item>
            <Descriptions.Item label="Telegram">{user.telegramLinked ? "Ulangan" : "Ulanmagan"}</Descriptions.Item>
            <Descriptions.Item label="Ro'yxatdan o'tgan">{dateTime(user.createdAt)}</Descriptions.Item>
            <Descriptions.Item label="Oxirgi kirish">{dateTime(user.lastLoginAt)}</Descriptions.Item>
          </Descriptions>
          <div style={{ display: "flex", gap: 8, margin: "16px 0", flexWrap: "wrap" }}>
            <Button icon={<GiftOutlined />} onClick={() => setGrantOpen(true)}>
              Kursni ochib berish
            </Button>
            {user.blocked ? (
              <Button icon={<CheckOutlined />} onClick={() => setBlocked(false)}>
                Blokdan chiqarish
              </Button>
            ) : (
              <Popconfirm title="Bloklaysizmi?" description="Foydalanuvchi darhol tizimdan chiqariladi." onConfirm={() => setBlocked(true)} okText="Ha" cancelText="Yo'q">
                <Button danger icon={<StopOutlined />}>
                  Bloklash
                </Button>
              </Popconfirm>
            )}
          </div>
          <Typography.Title level={5}>Xaridlar</Typography.Title>
          {detail.purchases.length === 0 ? (
            <Empty description="Xarid yo'q" />
          ) : (
            <Table
              rowKey="id"
              size="small"
              pagination={false}
              dataSource={detail.purchases}
              columns={[
                { title: "Kurs", dataIndex: "courseTitle" },
                { title: "Summa", dataIndex: "amount", render: money },
                { title: "Holat", dataIndex: "status", render: (s: string) => <Tag color={purchaseStatus[s]?.color}>{purchaseStatus[s]?.label ?? s}</Tag> },
                { title: "Sana", dataIndex: "createdAt", render: dateTime },
              ]}
            />
          )}
          <GrantModal
            userId={user.id}
            open={grantOpen}
            onClose={() => setGrantOpen(false)}
            onDone={() => {
              setGrantOpen(false);
              load();
            }}
          />
        </>
      )}
    </Drawer>
  );
}

export function GrantModal({ userId, open, onClose, onDone }: { userId: number; open: boolean; onClose: () => void; onDone: () => void }) {
  const [courses, setCourses] = useState<CourseRow[]>([]);
  const [form] = Form.useForm();
  const { message } = App.useApp();

  useEffect(() => {
    if (open) api.get<CourseRow[]>("/api/admin/courses").then(setCourses);
  }, [open]);

  async function save() {
    const values = await form.validateFields();
    try {
      await api.post("/api/admin/purchases/grant", { userId, ...values });
      message.success("Kurs ochib berildi");
      form.resetFields();
      onDone();
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  return (
    <Modal open={open} title="Kursni to'lovsiz ochib berish" onCancel={onClose} onOk={save} okText="Ochib berish" cancelText="Bekor" destroyOnHidden>
      <Form form={form} layout="vertical">
        <Form.Item name="courseId" label="Kurs" rules={[{ required: true, message: "Kursni tanlang" }]}>
          <Select options={courses.filter((c) => c.price > 0).map((c) => ({ value: c.id, label: c.title }))} />
        </Form.Item>
        <Form.Item name="note" label="Izoh (nima uchun)">
          <Input maxLength={255} placeholder="Masalan: konkurs g'olibi" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
