import { useState } from "react";
import { Button, Progress, Space, Typography, Upload, App } from "antd";
import { UploadOutlined, DeleteOutlined, EyeOutlined } from "@ant-design/icons";
import { fileUrl, uploadFile } from "../api";

/**
 * Faylni MinIO'ga yuklaydigan maydon. Qiymat sifatida fayl kaliti saqlanadi.
 * Ant Design Form ichida value/onChange orqali ishlaydi.
 */
export default function FileUpload({
  folder,
  accept,
  value,
  onChange,
}: {
  folder: "videos" | "materials" | "covers" | "audio";
  accept: string;
  value?: string | null;
  onChange?: (key: string | null) => void;
}) {
  const { message } = App.useApp();
  const [percent, setPercent] = useState<number | null>(null);

  async function handle(file: File) {
    setPercent(0);
    try {
      const key = await uploadFile(folder, file, setPercent);
      onChange?.(key);
      message.success("Fayl yuklandi");
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setPercent(null);
    }
  }

  async function preview() {
    if (!value) return;
    // Oynani darhol ochamiz (aks holda brauzer uni bloklaydi), havolani keyin qo'yamiz
    const win = window.open("about:blank", "_blank");
    const url = await fileUrl(value);
    if (win) {
      win.opener = null;
      win.location.href = url;
    }
  }

  return (
    <Space direction="vertical" style={{ width: "100%" }}>
      {value && (
        <Space wrap>
          <Typography.Text code ellipsis style={{ maxWidth: 320 }}>
            {value.split("/").pop()}
          </Typography.Text>
          <Button size="small" icon={<EyeOutlined />} onClick={preview}>
            Ko'rish
          </Button>
          <Button size="small" danger icon={<DeleteOutlined />} onClick={() => onChange?.(null)}>
            Olib tashlash
          </Button>
        </Space>
      )}
      <Upload
        accept={accept}
        showUploadList={false}
        beforeUpload={(file) => {
          handle(file);
          return false;
        }}
      >
        <Button icon={<UploadOutlined />} disabled={percent !== null}>
          {value ? "Boshqa fayl yuklash" : "Fayl tanlash"}
        </Button>
      </Upload>
      {percent !== null && <Progress percent={percent} size="small" />}
    </Space>
  );
}
