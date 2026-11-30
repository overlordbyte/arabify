import { useEffect, useState } from "react";
import {
  App, AutoComplete, Button, Card, Col, ColorPicker, Empty, Form, Input, InputNumber, Modal, Popconfirm, Row, Select, Space, Switch, Table, Tag, Typography,
} from "antd";
import { ArrowLeftOutlined, DeleteOutlined, EditOutlined, PlusOutlined, VideoCameraOutlined } from "@ant-design/icons";
import { useNavigate, useParams } from "react-router-dom";
import { api } from "../api";
import { CourseFull, CourseRow, Lesson, Material } from "../types";
import { duration, fileSize } from "../format";
import PageHeader from "../components/PageHeader";
import FileUpload from "../components/FileUpload";
import { CourseCover } from "./CoursesPage";

interface CourseFormValues {
  title: string;
  subtitle: string;
  description: string;
  whatYouLearnText: string;
  category: string;
  level: string;
  coverGlyph: string;
  coverColor: string;
  coverKey: string | null;
  price: number;
  position: number;
  published: boolean;
}

function toFormValues(c: CourseRow): CourseFormValues {
  return { ...c, whatYouLearnText: c.whatYouLearn.join("\n") };
}

function toRequest(v: CourseFormValues) {
  const { whatYouLearnText, ...rest } = v;
  return { ...rest, whatYouLearn: (whatYouLearnText || "").split("\n") };
}

export default function CourseEditPage() {
  const { id } = useParams();
  const isNew = id === "new";
  const navigate = useNavigate();
  const { message } = App.useApp();
  const [form] = Form.useForm<CourseFormValues>();
  const [data, setData] = useState<CourseFull | null>(null);
  const [saving, setSaving] = useState(false);
  const [lessonModal, setLessonModal] = useState<Partial<Lesson> | null>(null);
  const [materialModal, setMaterialModal] = useState(false);

  function load() {
    if (isNew) return;
    api.get<CourseFull>("/api/admin/courses/" + id).then((d) => {
      setData(d);
      form.setFieldsValue(toFormValues(d.course));
    });
  }

  useEffect(() => {
    if (isNew) {
      form.setFieldsValue({ coverColor: "#0E6E62", price: 0, position: 0, published: false, coverKey: null });
    }
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [id]);

  async function save(values: CourseFormValues) {
    setSaving(true);
    try {
      if (isNew) {
        const created = await api.post<CourseRow>("/api/admin/courses", toRequest(values));
        message.success("Kurs yaratildi");
        navigate("/courses/" + created.id, { replace: true });
      } else {
        await api.put<CourseRow>("/api/admin/courses/" + id, toRequest(values));
        message.success("Saqlandi");
        load();
      }
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSaving(false);
    }
  }

  async function removeCourse() {
    try {
      await api.del("/api/admin/courses/" + id);
      message.success("Kurs o'chirildi");
      navigate("/courses");
    } catch (e) {
      message.error((e as Error).message);
    }
  }

  const modules = Array.from(new Set((data?.lessons ?? []).map((l) => l.moduleTitle).filter(Boolean)));

  return (
    <>
      <PageHeader
        title={isNew ? "Yangi kurs" : data?.course.title ?? "..."}
        extra={
          <Space>
            <Button icon={<ArrowLeftOutlined />} onClick={() => navigate("/courses")}>
              Orqaga
            </Button>
            {!isNew && (
              <Popconfirm title="Kursni o'chirasizmi?" description="Barcha darslar va fayllar ham o'chadi." onConfirm={removeCourse} okText="Ha" cancelText="Yo'q">
                <Button danger icon={<DeleteOutlined />}>
                  O'chirish
                </Button>
              </Popconfirm>
            )}
          </Space>
        }
      />

      <Form form={form} layout="vertical" onFinish={save}>
        <Row gutter={16}>
          <Col xs={24} lg={16}>
            <Card title="Asosiy ma'lumot">
              <Form.Item name="title" label="Nomi" rules={[{ required: true, message: "Nomini kiriting" }]}>
                <Input maxLength={160} />
              </Form.Item>
              <Form.Item name="subtitle" label="Qisqa tavsif">
                <Input maxLength={255} />
              </Form.Item>
              <Form.Item name="description" label="To'liq tavsif">
                <Input.TextArea rows={4} maxLength={5000} showCount />
              </Form.Item>
              <Form.Item name="whatYouLearnText" label="Nimani o'rganasiz (har bir band yangi qatorda)">
                <Input.TextArea rows={4} />
              </Form.Item>
              <Row gutter={16}>
                <Col xs={24} sm={12}>
                  <Form.Item name="category" label="Bo'lim">
                    <Select
                      allowClear
                      options={["harf", "talaffuz", "soz", "sayohat"].map((v) => ({ value: v, label: v }))}
                    />
                  </Form.Item>
                </Col>
                <Col xs={24} sm={12}>
                  <Form.Item name="level" label="Daraja">
                    <Select
                      allowClear
                      options={["Boshlang'ich", "Boshlang'ich+", "O'rta", "Yuqori"].map((v) => ({ value: v, label: v }))}
                    />
                  </Form.Item>
                </Col>
              </Row>
            </Card>
          </Col>
          <Col xs={24} lg={8}>
            <Card title="Narx va ko'rinish">
              <Form.Item name="price" label="Narx (so'm, 0 = bepul)" rules={[{ required: true }]}>
                <InputNumber min={0} step={1000} style={{ width: "100%" }} formatter={(v) => String(v).replace(/\B(?=(\d{3})+(?!\d))/g, " ")} />
              </Form.Item>
              <Form.Item name="published" label="Katalogda ko'rinadi" valuePropName="checked">
                <Switch />
              </Form.Item>
              <Form.Item name="position" label="Tartib raqami">
                <InputNumber min={0} style={{ width: "100%" }} />
              </Form.Item>
              <Row gutter={12}>
                <Col span={14}>
                  <Form.Item name="coverGlyph" label="Muqova matni">
                    <Input className="arabic" style={{ fontSize: 18 }} />
                  </Form.Item>
                </Col>
                <Col span={10}>
                  <Form.Item name="coverColor" label="Rang" getValueFromEvent={(c) => c.toHexString().toUpperCase()}>
                    <ColorPicker disabledAlpha showText />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item name="coverKey" label="Muqova rasmi (ixtiyoriy)">
                <FileUpload folder="covers" accept="image/png,image/jpeg,image/webp" />
              </Form.Item>
              {data && <CourseCover course={data.course} />}
            </Card>
          </Col>
        </Row>
        <Button type="primary" htmlType="submit" loading={saving} size="large" style={{ marginTop: 16 }}>
          {isNew ? "Kursni yaratish" : "Saqlash"}
        </Button>
      </Form>

      {data && (
        <>
          <Card
            title={`Darslar (${data.lessons.length})`}
            style={{ marginTop: 24 }}
            extra={
              <Button icon={<PlusOutlined />} onClick={() => setLessonModal({ position: data.lessons.length + 1, freePreview: false, durationSec: 0 })}>
                Dars qo'shish
              </Button>
            }
            styles={{ body: { padding: 0 } }}
          >
            <Table
              rowKey="id"
              dataSource={data.lessons}
              pagination={false}
              scroll={{ x: 700 }}
              columns={[
                { title: "#", dataIndex: "position", width: 60 },
                { title: "Bo'lim", dataIndex: "moduleTitle", width: 200, render: (m: string) => m || "—" },
                { title: "Dars", dataIndex: "title" },
                {
                  title: "Video",
                  width: 140,
                  render: (_, l) => (l.videoKey ? <Tag icon={<VideoCameraOutlined />} color="green">{duration(l.durationSec)}</Tag> : <Tag color="orange">Yuklanmagan</Tag>),
                },
                { title: "Bepul", dataIndex: "freePreview", width: 80, render: (f: boolean) => (f ? <Tag color="blue">Ha</Tag> : "") },
                {
                  title: "",
                  width: 110,
                  render: (_, l) => (
                    <Space>
                      <Button size="small" icon={<EditOutlined />} onClick={() => setLessonModal(l)} aria-label="Tahrirlash" />
                      <Popconfirm
                        title="Darsni o'chirasizmi?"
                        onConfirm={async () => {
                          await api.del("/api/admin/lessons/" + l.id);
                          load();
                        }}
                      >
                        <Button size="small" danger icon={<DeleteOutlined />} aria-label="O'chirish" />
                      </Popconfirm>
                    </Space>
                  ),
                },
              ]}
            />
          </Card>

          <Card
            title={`Yuklab olinadigan materiallar (${data.materials.length})`}
            style={{ marginTop: 24 }}
            extra={
              <Button icon={<PlusOutlined />} onClick={() => setMaterialModal(true)}>
                Fayl qo'shish
              </Button>
            }
          >
            {data.materials.length === 0 ? (
              <Empty description="Hali fayl yo'q" />
            ) : (
              <Table
                rowKey="id"
                dataSource={data.materials}
                pagination={false}
                size="small"
                columns={[
                  { title: "Nomi", dataIndex: "title" },
                  { title: "Turi", dataIndex: "fileType", width: 90, render: (t: string) => <Tag>{t}</Tag> },
                  { title: "Hajmi", dataIndex: "sizeBytes", width: 110, render: fileSize },
                  {
                    title: "",
                    width: 60,
                    render: (_, m: Material) => (
                      <Popconfirm
                        title="Faylni o'chirasizmi?"
                        onConfirm={async () => {
                          await api.del("/api/admin/materials/" + m.id);
                          load();
                        }}
                      >
                        <Button size="small" danger icon={<DeleteOutlined />} aria-label="O'chirish" />
                      </Popconfirm>
                    ),
                  },
                ]}
              />
            )}
          </Card>

          <LessonModal
            courseId={data.course.id}
            lesson={lessonModal}
            modules={modules}
            onClose={() => setLessonModal(null)}
            onSaved={() => {
              setLessonModal(null);
              load();
            }}
          />
          <MaterialModal
            courseId={data.course.id}
            open={materialModal}
            onClose={() => setMaterialModal(false)}
            onSaved={() => {
              setMaterialModal(false);
              load();
            }}
          />
        </>
      )}
    </>
  );
}

function LessonModal({
  courseId, lesson, modules, onClose, onSaved,
}: {
  courseId: number;
  lesson: Partial<Lesson> | null;
  modules: string[];
  onClose: () => void;
  onSaved: () => void;
}) {
  const [form] = Form.useForm();
  const { message } = App.useApp();
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (lesson) {
      form.resetFields();
      form.setFieldsValue(lesson);
    }
  }, [lesson, form]);

  async function save() {
    const values = await form.validateFields();
    setSaving(true);
    try {
      if (lesson?.id) {
        await api.put("/api/admin/lessons/" + lesson.id, values);
      } else {
        await api.post("/api/admin/courses/" + courseId + "/lessons", values);
      }
      message.success("Dars saqlandi");
      onSaved();
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal open={!!lesson} title={lesson?.id ? "Darsni tahrirlash" : "Yangi dars"} onCancel={onClose} onOk={save} okText="Saqlash" cancelText="Bekor" confirmLoading={saving} width={640} destroyOnHidden>
      <Form form={form} layout="vertical">
        <Form.Item name="title" label="Dars nomi" rules={[{ required: true, message: "Nomini kiriting" }]}>
          <Input maxLength={160} />
        </Form.Item>
        <Form.Item name="moduleTitle" label="Bo'lim (bir xil nomli darslar bitta bo'limga guruhlanadi)">
          <AutoComplete options={modules.map((m) => ({ value: m }))} maxLength={160} placeholder="Masalan: Asosiy tovushlar" />
        </Form.Item>
        <Form.Item name="description" label="Tavsif">
          <Input.TextArea rows={3} maxLength={5000} />
        </Form.Item>
        <Row gutter={12}>
          <Col span={8}>
            <Form.Item name="position" label="Tartib" initialValue={1}>
              <InputNumber min={0} style={{ width: "100%" }} />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="durationSec" label="Davomiyligi (soniya)" initialValue={0}>
              <InputNumber min={0} style={{ width: "100%" }} />
            </Form.Item>
          </Col>
          <Col span={8}>
            <Form.Item name="freePreview" label="Bepul ko'rish" valuePropName="checked" initialValue={false}>
              <Switch />
            </Form.Item>
          </Col>
        </Row>
        <Form.Item name="videoKey" label="Video (MP4)">
          <FileUpload folder="videos" accept="video/mp4,video/webm,video/quicktime" />
        </Form.Item>
        <Typography.Text type="secondary">Video to'g'ridan-to'g'ri MinIO'ga yuklanadi. Katta fayllar uchun sahifani yopmang.</Typography.Text>
      </Form>
    </Modal>
  );
}

function MaterialModal({ courseId, open, onClose, onSaved }: { courseId: number; open: boolean; onClose: () => void; onSaved: () => void }) {
  const [form] = Form.useForm();
  const { message } = App.useApp();
  const [saving, setSaving] = useState(false);

  async function save() {
    const values = await form.validateFields();
    setSaving(true);
    try {
      await api.post("/api/admin/courses/" + courseId + "/materials", values);
      message.success("Fayl qo'shildi");
      form.resetFields();
      onSaved();
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <Modal open={open} title="Material qo'shish" onCancel={onClose} onOk={save} okText="Qo'shish" cancelText="Bekor" confirmLoading={saving} destroyOnHidden>
      <Form form={form} layout="vertical" initialValues={{ fileType: "PDF" }}>
        <Form.Item name="title" label="Nomi" rules={[{ required: true, message: "Nomini kiriting" }]}>
          <Input maxLength={160} placeholder="Masalan: Harflar jadvali (poster)" />
        </Form.Item>
        <Form.Item name="fileType" label="Turi">
          <Select options={["PDF", "MP3", "DOC", "ZIP", "OTHER"].map((t) => ({ value: t, label: t }))} />
        </Form.Item>
        <Form.Item name="objectKey" label="Fayl" rules={[{ required: true, message: "Faylni yuklang" }]}>
          <FileUpload folder="materials" accept=".pdf,.mp3,.m4a,.zip,.doc,.docx" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
