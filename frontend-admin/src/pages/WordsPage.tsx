import { useEffect, useState } from "react";
import { App, Button, Card, Flex, Form, Input, Modal, Popconfirm, Select, Space, Table, Tag, AutoComplete } from "antd";
import { DeleteOutlined, EditOutlined, PlusOutlined, SearchOutlined, SoundOutlined } from "@ant-design/icons";
import { api } from "../api";
import { Page, WordRow } from "../types";
import PageHeader from "../components/PageHeader";
import FileUpload from "../components/FileUpload";

export default function WordsPage() {
  const [data, setData] = useState<Page<WordRow> | null>(null);
  const [categories, setCategories] = useState<string[]>([]);
  const [q, setQ] = useState("");
  const [category, setCategory] = useState("");
  const [page, setPage] = useState(0);
  const [editing, setEditing] = useState<Partial<WordRow> | null>(null);
  const { message } = App.useApp();

  function load() {
    const params = new URLSearchParams({ q, category, page: String(page), size: "20" });
    api.get<Page<WordRow>>("/api/admin/words?" + params).then(setData);
    api.get<string[]>("/api/admin/words/categories").then(setCategories);
  }

  useEffect(load, [q, category, page]);

  async function remove(id: number) {
    await api.del("/api/admin/words/" + id);
    message.success("So'z o'chirildi");
    load();
  }

  return (
    <>
      <PageHeader
        title="Lug'at"
        subtitle="Ilovadagi oddiy so'zlar ro'yxati"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => setEditing({})}>
            So'z qo'shish
          </Button>
        }
      />
      <Card styles={{ body: { padding: 0 } }}>
        <Flex gap={12} wrap style={{ padding: 16 }}>
          <Input
            allowClear
            prefix={<SearchOutlined />}
            placeholder="Arabcha, lotincha yoki o'zbekcha qidirish"
            style={{ maxWidth: 360 }}
            onChange={(e) => {
              setPage(0);
              setQ(e.target.value);
            }}
          />
          <Select
            allowClear
            placeholder="Bo'lim"
            style={{ width: 180 }}
            options={categories.map((c) => ({ value: c, label: c }))}
            onChange={(v) => {
              setPage(0);
              setCategory(v ?? "");
            }}
          />
        </Flex>
        <Table
          rowKey="id"
          loading={!data}
          dataSource={data?.items}
          scroll={{ x: 800 }}
          pagination={{ current: page + 1, pageSize: 20, total: data?.total, onChange: (p) => setPage(p - 1), showSizeChanger: false }}
          columns={[
            { title: "Arabcha", dataIndex: "arabic", width: 160, render: (a: string) => <span className="arabic">{a}</span> },
            { title: "O'qilishi", dataIndex: "transliteration", width: 140 },
            { title: "Ma'nosi", dataIndex: "meaning" },
            { title: "Bo'lim", dataIndex: "category", width: 120, render: (c: string) => <Tag>{c}</Tag> },
            {
              title: "Misol",
              render: (_, w) => (
                <>
                  <span className="arabic" style={{ fontSize: 16 }}>{w.exampleArabic}</span> {w.exampleMeaning && `— ${w.exampleMeaning}`}
                </>
              ),
            },
            {
              title: "",
              width: 130,
              render: (_, w) => (
                <Space>
                  {w.audioUrl && <Button size="small" icon={<SoundOutlined />} onClick={() => new Audio(w.audioUrl!).play()} aria-label="Eshitish" />}
                  <Button size="small" icon={<EditOutlined />} onClick={() => setEditing(w)} aria-label="Tahrirlash" />
                  <Popconfirm title="So'zni o'chirasizmi?" onConfirm={() => remove(w.id)} okText="Ha" cancelText="Yo'q">
                    <Button size="small" danger icon={<DeleteOutlined />} aria-label="O'chirish" />
                  </Popconfirm>
                </Space>
              ),
            },
          ]}
        />
      </Card>
      <WordModal
        word={editing}
        categories={categories}
        onClose={() => setEditing(null)}
        onSaved={() => {
          setEditing(null);
          load();
        }}
      />
    </>
  );
}

function WordModal({ word, categories, onClose, onSaved }: { word: Partial<WordRow> | null; categories: string[]; onClose: () => void; onSaved: () => void }) {
  const [form] = Form.useForm();
  const { message } = App.useApp();
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (word) {
      form.resetFields();
      form.setFieldsValue(word);
    }
  }, [word, form]);

  async function save() {
    const values = await form.validateFields();
    setSaving(true);
    try {
      if (word?.id) {
        await api.put("/api/admin/words/" + word.id, values);
      } else {
        await api.post("/api/admin/words", values);
      }
      message.success("Saqlandi");
      onSaved();
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal open={!!word} title={word?.id ? "So'zni tahrirlash" : "Yangi so'z"} onCancel={onClose} onOk={save} okText="Saqlash" cancelText="Bekor" confirmLoading={saving} destroyOnHidden>
      <Form form={form} layout="vertical">
        <Form.Item name="arabic" label="Arabcha (harakatlari bilan)" rules={[{ required: true, message: "Kiriting" }]}>
          <Input className="arabic" dir="rtl" />
        </Form.Item>
        <Form.Item name="transliteration" label="Lotincha o'qilishi" rules={[{ required: true, message: "Kiriting" }]}>
          <Input />
        </Form.Item>
        <Form.Item name="meaning" label="O'zbekcha ma'nosi" rules={[{ required: true, message: "Kiriting" }]}>
          <Input />
        </Form.Item>
        <Form.Item name="category" label="Bo'lim" rules={[{ required: true, message: "Tanlang yoki yozing" }]}>
          <AutoComplete options={categories.map((c) => ({ value: c }))} />
        </Form.Item>
        <Form.Item name="exampleArabic" label="Misol ibora (arabcha)">
          <Input className="arabic" dir="rtl" />
        </Form.Item>
        <Form.Item name="exampleMeaning" label="Misol tarjimasi">
          <Input />
        </Form.Item>
        <Form.Item name="audioKey" label="Talaffuz (MP3)">
          <FileUpload folder="audio" accept="audio/mpeg,audio/mp4,audio/ogg,audio/wav" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
