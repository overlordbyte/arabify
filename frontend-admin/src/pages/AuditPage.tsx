import { useEffect, useState } from "react";
import { Card, Table, Tag } from "antd";
import { api } from "../api";
import { AuditEntry, Page } from "../types";
import { dateTime } from "../format";
import PageHeader from "../components/PageHeader";

const LABELS: Record<string, string> = {
  LOGIN: "Kirdi",
  CREATE_COURSE: "Kurs yaratdi",
  UPDATE_COURSE: "Kursni o'zgartirdi",
  DELETE_COURSE: "Kursni o'chirdi",
  CREATE_LESSON: "Dars qo'shdi",
  UPDATE_LESSON: "Darsni o'zgartirdi",
  DELETE_LESSON: "Darsni o'chirdi",
  CREATE_MATERIAL: "Fayl qo'shdi",
  DELETE_MATERIAL: "Faylni o'chirdi",
  UPDATE_LETTER: "Harfni o'zgartirdi",
  CREATE_WORD: "So'z qo'shdi",
  UPDATE_WORD: "So'zni o'zgartirdi",
  DELETE_WORD: "So'zni o'chirdi",
  BLOCK_USER: "Blokladi",
  UNBLOCK_USER: "Blokdan chiqardi",
  CONFIRM_PURCHASE: "To'lovni tasdiqladi",
  CANCEL_PURCHASE: "Xaridni bekor qildi",
  REFUND_PURCHASE: "Pulni qaytardi",
  GRANT_COURSE: "Kursni ochib berdi",
  CREATE_ADMIN: "Admin qo'shdi",
  UPDATE_ADMIN: "Adminni o'zgartirdi",
  RESET_PASSWORD: "Parolni tikladi",
  CHANGE_OWN_PASSWORD: "O'z parolini o'zgartirdi",
};

export default function AuditPage() {
  const [page, setPage] = useState(0);
  const [data, setData] = useState<Page<AuditEntry> | null>(null);

  useEffect(() => {
    api.get<Page<AuditEntry>>(`/api/admin/audit?page=${page}&size=50`).then(setData);
  }, [page]);

  return (
    <>
      <PageHeader title="O'zgarishlar tarixi" subtitle="Adminlar nima qilgani: kim, qachon, nimani" />
      <Card styles={{ body: { padding: 0 } }}>
        <Table
          rowKey="id"
          loading={!data}
          dataSource={data?.items}
          scroll={{ x: 700 }}
          pagination={{ current: page + 1, pageSize: 50, total: data?.total, onChange: (p) => setPage(p - 1), showSizeChanger: false }}
          columns={[
            { title: "Vaqt", dataIndex: "createdAt", width: 170, render: dateTime },
            { title: "Admin", dataIndex: "adminName", width: 140 },
            { title: "Amal", dataIndex: "action", width: 200, render: (a: string) => <Tag>{LABELS[a] ?? a}</Tag> },
            { title: "Nima", dataIndex: "target", width: 160 },
            { title: "Tafsilot", dataIndex: "details" },
          ]}
        />
      </Card>
    </>
  );
}
