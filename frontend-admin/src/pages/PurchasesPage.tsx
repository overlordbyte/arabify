import { useEffect, useState } from "react";
import { App, Button, Card, Popconfirm, Segmented, Space, Table, Tag, Typography } from "antd";
import { api } from "../api";
import { Page, PurchaseRow } from "../types";
import { dateTime, money, phone, purchaseStatus } from "../format";
import PageHeader from "../components/PageHeader";

export default function PurchasesPage() {
  const [status, setStatus] = useState("PENDING");
  const [page, setPage] = useState(0);
  const [data, setData] = useState<Page<PurchaseRow> | null>(null);
  const { message } = App.useApp();

  function load() {
    const params = new URLSearchParams({ status, page: String(page), size: "20" });
    api.get<Page<PurchaseRow>>("/api/admin/purchases?" + params).then(setData);
  }

  useEffect(load, [status, page]);

  async function act(id: number, action: "confirm" | "cancel" | "refund", done: string) {
    try {
      await api.post(`/api/admin/purchases/${id}/${action}`);
      message.success(done);
      load();
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  return (
    <>
      <PageHeader title="Xaridlar" subtitle="To'lov tizimi ulanmaguncha to'lovlar shu yerda qo'lda tasdiqlanadi" />
      <Card styles={{ body: { padding: 0 } }}>
        <div style={{ padding: 16, overflowX: "auto" }}>
          <Segmented
            value={status}
            onChange={(v) => {
              setPage(0);
              setStatus(String(v));
            }}
            options={[
              { value: "PENDING", label: "Kutilmoqda" },
              { value: "PAID", label: "To'langan" },
              { value: "CANCELLED", label: "Bekor" },
              { value: "REFUNDED", label: "Qaytarilgan" },
              { value: "", label: "Hammasi" },
            ]}
          />
        </div>
        <Table
          rowKey="id"
          loading={!data}
          dataSource={data?.items}
          scroll={{ x: 900 }}
          pagination={{ current: page + 1, pageSize: 20, total: data?.total, onChange: (p) => setPage(p - 1), showSizeChanger: false }}
          columns={[
            { title: "№", dataIndex: "id", width: 70 },
            { title: "Foydalanuvchi", dataIndex: "userPhone", render: phone },
            { title: "Kurs", dataIndex: "courseTitle" },
            { title: "Summa", dataIndex: "amount", width: 140, render: money },
            {
              title: "Holat",
              dataIndex: "status",
              width: 160,
              render: (s: string, p) => (
                <Space direction="vertical" size={0}>
                  <Tag color={purchaseStatus[s]?.color}>{purchaseStatus[s]?.label ?? s}</Tag>
                  {p.provider === "MANUAL" && <Typography.Text type="secondary">qo'lda: {p.note}</Typography.Text>}
                </Space>
              ),
            },
            { title: "Yaratilgan", dataIndex: "createdAt", width: 160, render: dateTime },
            {
              title: "",
              width: 220,
              render: (_, p) => (
                <Space>
                  {p.status === "PENDING" && (
                    <>
                      <Popconfirm title="To'lov qabul qilinganini tasdiqlaysizmi?" description="Kurs foydalanuvchiga ochiladi." onConfirm={() => act(p.id, "confirm", "Tasdiqlandi")} okText="Ha" cancelText="Yo'q">
                        <Button type="primary" size="small">
                          Tasdiqlash
                        </Button>
                      </Popconfirm>
                      <Popconfirm title="Xaridni bekor qilasizmi?" onConfirm={() => act(p.id, "cancel", "Bekor qilindi")} okText="Ha" cancelText="Yo'q">
                        <Button size="small">Bekor qilish</Button>
                      </Popconfirm>
                    </>
                  )}
                  {p.status === "PAID" && (
                    <Popconfirm title="Pul qaytarildimi?" description="Kurs foydalanuvchidan yopiladi." onConfirm={() => act(p.id, "refund", "Qaytarildi")} okText="Ha" cancelText="Yo'q">
                      <Button danger size="small">
                        Qaytarish
                      </Button>
                    </Popconfirm>
                  )}
                </Space>
              ),
            },
          ]}
        />
      </Card>
    </>
  );
}
