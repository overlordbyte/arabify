import { useEffect, useState } from "react";
import { Button, Card, Flex, Table, Tag, Typography } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { useNavigate } from "react-router-dom";
import { api } from "../api";
import { CourseRow } from "../types";
import { money } from "../format";
import PageHeader from "../components/PageHeader";

export function CourseCover({ course }: { course: Pick<CourseRow, "coverUrl" | "coverColor" | "coverGlyph"> }) {
  return (
    <div className="cover" style={{ background: course.coverColor }}>
      {course.coverUrl ? <img src={course.coverUrl} alt="" /> : course.coverGlyph}
    </div>
  );
}

export default function CoursesPage() {
  const [courses, setCourses] = useState<CourseRow[]>([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    api.get<CourseRow[]>("/api/admin/courses").then(setCourses).finally(() => setLoading(false));
  }, []);

  return (
    <>
      <PageHeader
        title="Kurslar"
        subtitle="Katalogdagi kurslar, video darslar va yuklab olinadigan materiallar"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={() => navigate("/courses/new")}>
            Yangi kurs
          </Button>
        }
      />
      <Card styles={{ body: { padding: 0 } }}>
        <Table
          rowKey="id"
          loading={loading}
          dataSource={courses}
          pagination={false}
          scroll={{ x: 800 }}
          onRow={(c) => ({ onClick: () => navigate("/courses/" + c.id), style: { cursor: "pointer" } })}
          columns={[
            {
              title: "Kurs",
              render: (_, c) => (
                <Flex gap={12} align="center">
                  <CourseCover course={c} />
                  <div>
                    <Typography.Text strong>{c.title}</Typography.Text>
                    <br />
                    <Typography.Text type="secondary">{c.subtitle}</Typography.Text>
                  </div>
                </Flex>
              ),
            },
            { title: "Daraja", dataIndex: "level", width: 140 },
            { title: "Darslar", dataIndex: "lessonCount", width: 90, align: "center" },
            { title: "Fayllar", dataIndex: "materialCount", width: 90, align: "center" },
            {
              title: "Narx",
              dataIndex: "price",
              width: 140,
              render: (p: number) => (p === 0 ? <Tag color="green">Bepul</Tag> : money(p)),
            },
            {
              title: "Holat",
              dataIndex: "published",
              width: 130,
              render: (p: boolean) => (p ? <Tag color="blue">Katalogda</Tag> : <Tag>Yashirin</Tag>),
            },
          ]}
        />
      </Card>
    </>
  );
}
