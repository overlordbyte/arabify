// Backend bilan ishlash uchun oddiy yordamchilar.
// Token brauzer xotirasida saqlanadi va har so'rovga qo'shiladi.

const TOKEN_KEY = "arabify_admin_token";

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function setToken(token: string | null) {
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
}

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

async function request<T>(method: string, url: string, body?: unknown): Promise<T> {
  const headers: Record<string, string> = {};
  const token = getToken();
  if (token) headers["Authorization"] = "Bearer " + token;
  if (body !== undefined) headers["Content-Type"] = "application/json";

  const response = await fetch(url, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (response.status === 401 && !url.endsWith("/auth/login")) {
    // Token eskirgan yoki akkaunt o'chirilgan: login sahifasiga qaytamiz
    setToken(null);
    window.location.href = "/login";
    throw new ApiError(401, "Qaytadan kiring");
  }
  if (!response.ok) {
    let message = "Xato yuz berdi (" + response.status + ")";
    try {
      const data = await response.json();
      if (data.error) message = data.error;
    } catch {
      // javob JSON emas
    }
    throw new ApiError(response.status, message);
  }
  if (response.status === 204) return undefined as T;
  return (await response.json()) as T;
}

export const api = {
  get: <T>(url: string) => request<T>("GET", url),
  post: <T>(url: string, body?: unknown) => request<T>("POST", url, body ?? {}),
  put: <T>(url: string, body: unknown) => request<T>("PUT", url, body),
  del: (url: string) => request<void>("DELETE", url),
};

/**
 * Faylni MinIO'ga yuklaydi: avval backenddan imzolangan havola olinadi,
 * keyin fayl shu havolaga to'g'ridan-to'g'ri yuboriladi. Yuklangan fayl kalitini qaytaradi.
 */
export async function uploadFile(folder: string, file: File, onProgress?: (percent: number) => void): Promise<string> {
  const contentType = file.type || "application/octet-stream";
  const { objectKey, uploadUrl } = await api.post<{ objectKey: string; uploadUrl: string }>("/api/admin/files/upload-url", {
    folder,
    fileName: file.name,
    contentType,
  });

  await new Promise<void>((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    xhr.open("PUT", uploadUrl);
    xhr.setRequestHeader("Content-Type", contentType);
    xhr.upload.onprogress = (e) => {
      if (e.lengthComputable && onProgress) onProgress(Math.round((e.loaded / e.total) * 100));
    };
    xhr.onload = () => (xhr.status >= 200 && xhr.status < 300 ? resolve() : reject(new Error("Yuklashda xato: " + xhr.status)));
    xhr.onerror = () => reject(new Error("MinIO'ga ulanib bo'lmadi"));
    xhr.send(file);
  });
  return objectKey;
}

export async function fileUrl(key: string): Promise<string> {
  const { url } = await api.get<{ url: string }>("/api/admin/files/url?key=" + encodeURIComponent(key));
  return url;
}
