import { App, Button, Card, Descriptions, Form, Input } from "antd";
import { api, setToken } from "../api";
import { useAuth } from "../auth";
import { dateTime } from "../format";
import PageHeader from "../components/PageHeader";

export default function ProfilePage() {
  const { admin } = useAuth();
  const { message } = App.useApp();
  const [form] = Form.useForm();

  async function changePassword(values: { currentPassword: string; newPassword: string }) {
    try {
      // Parol o'zgargach eski token ishlamaydi, server yangisini qaytaradi
      const res = await api.post<{ token: string }>("/api/admin/auth/password", values);
      setToken(res.token);
      message.success("Parol o'zgartirildi");
      form.resetFields();
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  return (
    <>
      <PageHeader title="Profil" />
      <Card style={{ maxWidth: 560 }}>
        <Descriptions column={1} size="small" style={{ marginBottom: 24 }}>
          <Descriptions.Item label="Login">{admin?.username}</Descriptions.Item>
          <Descriptions.Item label="Rol">{admin?.role === "ADMIN" ? "Admin" : "Muharrir"}</Descriptions.Item>
          <Descriptions.Item label="Oxirgi kirish">{dateTime(admin?.lastLoginAt)}</Descriptions.Item>
        </Descriptions>
        <Form form={form} layout="vertical" onFinish={changePassword}>
          <Form.Item name="currentPassword" label="Joriy parol" rules={[{ required: true }]}>
            <Input.Password autoComplete="current-password" />
          </Form.Item>
          <Form.Item name="newPassword" label="Yangi parol (kamida 10 belgi)" rules={[{ required: true, min: 10, message: "Kamida 10 belgi" }]}>
            <Input.Password autoComplete="new-password" />
          </Form.Item>
          <Form.Item
            name="confirm"
            label="Yangi parolni takrorlang"
            dependencies={["newPassword"]}
            rules={[
              { required: true },
              ({ getFieldValue }) => ({
                validator: (_, v) => (v === getFieldValue("newPassword") ? Promise.resolve() : Promise.reject(new Error("Parollar bir xil emas"))),
              }),
            ]}
          >
            <Input.Password autoComplete="new-password" />
          </Form.Item>
          <Button type="primary" htmlType="submit">
            Parolni o'zgartirish
          </Button>
        </Form>
      </Card>
    </>
  );
}
