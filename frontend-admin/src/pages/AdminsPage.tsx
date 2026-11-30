import { useEffect, useState } from "react";
import { App, Button, Card, Form, Input, Modal, Select, Space, Switch, Table, Tag } from "antd";
import { EditOutlined, KeyOutlined, PlusOutlined } from "@ant-design/icons";
import { api } from "../api";
import { useAuth } from "../auth";
import { AdminInfo } from "../types";
import { dateTime } from "../format";
import PageHeader from "../components/PageHeader";

const ROLES = [
  { value: "ADMIN", label: "Admin: hammasi" },
  { value: "EDITOR", label: "Muharrir: faqat kontent" },
];

export default function AdminsPage() {
  const [admins, setAdmins] = useState<AdminInfo[]>([]);
  const [editing, setEditing] = useState<Partial<AdminInfo> | null>(null);
  const [passwordFor, setPasswordFor] = useState<AdminInfo | null>(null);
  const { admin: me } = useAuth();
  const { message } = App.useApp();
  const [form] = Form.useForm();
  const [pwForm] = Form.useForm();

  function load() {
    api.get<AdminInfo[]>("/api/admin/admins").then(setAdmins);
  }

  useEffect(load, []);

  useEffect(() => {
    if (editing) {
      form.resetFields();
      form.setFieldsValue({ role: "EDITOR", active: true, ...editing });
    }
  }, [editing, form]);

  async function save() {
    const values = await form.validateFields();
    try {
      if (editing?.id) {
        await api.put("/api/admin/admins/" + editing.id, values);
      } else {
        await api.post("/api/admin/admins", values);
      }
      message.success("Saqlandi");
      setEditing(null);
      load();
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  async function savePassword() {
    const values = await pwForm.validateFields();
    try {
      await api.post(`/api/admin/admins/${passwordFor!.id}/password`, values);
      message.success("Parol yangilandi");
      setPasswordFor(null);
      pwForm.resetFields();
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  return (
    <>
      <PageHeader
        title="Adminlar"
        subtitle="Admin panelga kira oladigan xodimlar"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setEditing({})}>
            Admin qo'shish
          </Button>
        }
      />
      <Card styles={{ body: { padding: 0 } }}>
        <Table
          rowKey="id"
          dataSource={admins}
          pagination={false}
          scroll={{ x: 700 }}
          columns={[
            { title: "Login", dataIndex: "username", render: (u: string, a) => <>{u} {a.id === me?.id && <Tag>siz</Tag>}</> },
            { title: "Ism", dataIndex: "fullName" },
            { title: "Rol", dataIndex: "role", render: (r: string) => (r === "ADMIN" ? <Tag color="purple">Admin</Tag> : <Tag color="cyan">Muharrir</Tag>) },
            { title: "Holat", dataIndex: "active", render: (a: boolean) => (a ? <Tag color="green">Faol</Tag> : <Tag>O'chirilgan</Tag>) },
            { title: "Oxirgi kirish", dataIndex: "lastLoginAt", render: dateTime },
            {
              title: "",
              width: 110,
              render: (_, a) => (
                <Space>
                  <Button size="small" icon={<EditOutlined />} onClick={() => setEditing(a)} aria-label="Tahrirlash" />
                  <Button size="small" icon={<KeyOutlined />} onClick={() => setPasswordFor(a)} aria-label="Parol" />
                </Space>
              ),
            },
          ]}
        />
      </Card>

      <Modal open={!!editing} title={editing?.id ? "Adminni tahrirlash" : "Yangi admin"} onCancel={() => setEditing(null)} onOk={save} okText="Saqlash" cancelText="Bekor" destroyOnHidden>
        <Form form={form} layout="vertical">
          {!editing?.id && (
            <Form.Item name="username" label="Login" rules={[{ required: true, pattern: /^[a-zA-Z0-9_.]{3,60}$/, message: "3-60 belgi: lotin harflari, raqam, _ va ." }]}>
              <Input autoComplete="off" />
            </Form.Item>
          )}
          <Form.Item name="fullName" label="Ism">
            <Input />
          </Form.Item>
          <Form.Item name="role" label="Rol" rules={[{ required: true }]}>
            <Select options={ROLES} />
          </Form.Item>
          {editing?.id ? (
            <Form.Item name="active" label="Faol" valuePropName="checked">
              <Switch />
            </Form.Item>
          ) : (
            <Form.Item name="password" label="Parol (kamida 10 belgi)" rules={[{ required: true, min: 10, message: "Kamida 10 belgi" }]}>
              <Input.Password autoComplete="new-password" />
            </Form.Item>
          )}
        </Form>
      </Modal>

      <Modal open={!!passwordFor} title={`${passwordFor?.username}: yangi parol`} onCancel={() => setPasswordFor(null)} onOk={savePassword} okText="Saqlash" cancelText="Bekor" destroyOnHidden>
        <Form form={pwForm} layout="vertical">
          <Form.Item name="password" label="Yangi parol (kamida 10 belgi)" rules={[{ required: true, min: 10, message: "Kamida 10 belgi" }]}>
            <Input.Password autoComplete="new-password" />
          </Form.Item>
        </Form>
      </Modal>
    </>
  );
}
