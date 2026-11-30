import { useEffect, useState } from "react";
import { App, Button, Card, Col, Drawer, Form, Input, Row, Switch, Table, Tag, Typography } from "antd";
import { EditOutlined, SoundOutlined } from "@ant-design/icons";
import { api } from "../api";
import { LetterRow } from "../types";
import PageHeader from "../components/PageHeader";
import FileUpload from "../components/FileUpload";

// 3D modeldagi og'iz holatlari (mobil ilova va prototipdagi poses.json bilan bir xil nomlar)
const POSES = [
  "open", "rounded", "bilabial", "labiodental", "interdental", "interdental_emph", "alveolar", "alveolar_emph", "sibilant",
  "sibilant_emph", "postalveolar", "lateral", "trill", "palatal", "velar", "uvular", "pharyngeal",
];

export default function LettersPage() {
  const [letters, setLetters] = useState<LetterRow[]>([]);
  const [editing, setEditing] = useState<LetterRow | null>(null);
  const [loading, setLoading] = useState(true);

  function load() {
    api.get<LetterRow[]>("/api/admin/letters").then(setLetters).finally(() => setLoading(false));
  }

  useEffect(load, []);

  return (
    <>
      <PageHeader title="Harflar" subtitle="28 harf: nomi, talaffuzi, 3D poza va ovoz fayli" />
      <Card styles={{ body: { padding: 0 } }}>
        <Table
          rowKey={(r) => r.view.id}
          loading={loading}
          dataSource={letters}
          pagination={false}
          scroll={{ x: 800 }}
          columns={[
            { title: "#", width: 56, render: (_, r) => r.view.position },
            { title: "Harf", width: 80, render: (_, r) => <span className="arabic-big">{r.view.glyph}</span> },
            {
              title: "Nomi",
              render: (_, r) => (
                <>
                  <Typography.Text strong>{r.view.name}</Typography.Text> <span className="arabic">{r.view.arabicName}</span>
                </>
              ),
            },
            { title: "Tovush", width: 120, render: (_, r) => `${r.view.sound} ${r.view.ipa}` },
            { title: "3D poza", width: 150, render: (_, r) => <Tag>{r.view.pose}</Tag> },
            {
              title: "Ovoz",
              width: 90,
              render: (_, r) =>
                r.view.audioUrl ? (
                  <Button size="small" icon={<SoundOutlined />} onClick={() => new Audio(r.view.audioUrl!).play()} aria-label="Eshitish" />
                ) : (
                  <Tag color="orange">Yo'q</Tag>
                ),
            },
            { title: "", width: 60, render: (_, r) => <Button size="small" icon={<EditOutlined />} onClick={() => setEditing(r)} aria-label="Tahrirlash" /> },
          ]}
        />
      </Card>
      <LetterDrawer
        letter={editing}
        onClose={() => setEditing(null)}
        onSaved={() => {
          setEditing(null);
          load();
        }}
      />
    </>
  );
}

function LetterDrawer({ letter, onClose, onSaved }: { letter: LetterRow | null; onClose: () => void; onSaved: () => void }) {
  const [form] = Form.useForm();
  const { message } = App.useApp();
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (letter) {
      form.setFieldsValue({ ...letter.view, stepsText: letter.view.steps.join("\n"), audioKey: letter.audioKey });
    }
  }, [letter, form]);

  async function save() {
    const { stepsText, ...values } = await form.validateFields();
    setSaving(true);
    try {
      await api.put("/api/admin/letters/" + letter!.view.id, { ...values, steps: (stepsText || "").split("\n") });
      message.success("Harf saqlandi");
      onSaved();
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <Drawer
      open={!!letter}
      onClose={onClose}
      width={Math.min(560, window.innerWidth)}
      title={letter ? `${letter.view.glyph}  ${letter.view.name}` : ""}
      extra={
        <Button type="primary" onClick={save} loading={saving}>
          Saqlash
        </Button>
      }
    >
      <Form form={form} layout="vertical">
        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="glyph" label="Harf" rules={[{ required: true }]}>
              <Input className="arabic" />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="name" label="Nomi" rules={[{ required: true }]}>
              <Input />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="arabicName" label="Arabcha nomi" rules={[{ required: true }]}>
              <Input className="arabic" />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="sound" label="Tovush" rules={[{ required: true }]}>
              <Input />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="ipa" label="IPA">
              <Input />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="joinsLeft" label="Keyingi harfga ulanadi" valuePropName="checked">
              <Switch />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="pose" label="3D model pozasi" rules={[{ required: true }]}>
          <Input list="poses" />
        </Form.Item>
        <datalist id="poses">
          {POSES.map((p) => (
            <option key={p} value={p} />
          ))}
        </datalist>
        <Form.Item name="hint" label="Qisqa tushuntirish">
          <Input.TextArea rows={2} />
        </Form.Item>
        <Form.Item name="stepsText" label="Talaffuz qadamlari (har biri yangi qatorda)">
          <Input.TextArea rows={4} />
        </Form.Item>
        <Form.Item name="tip" label="Fanak maslahati">
          <Input.TextArea rows={2} />
        </Form.Item>
        <Form.Item name="audioKey" label="Ovoz fayli (MP3)">
          <FileUpload folder="audio" accept="audio/mpeg,audio/mp4,audio/ogg,audio/wav" />
        </Form.Item>
      </Form>
    </Drawer>
  );
}
