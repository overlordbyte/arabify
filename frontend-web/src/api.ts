// Backend bilan ishlash. Tokenlar localStorage'da; access token eskirsa refresh token bilan yangilanadi.

const ACCESS = "arabify_access";
const REFRESH = "arabify_refresh";

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export type UserInfo = { id: number; phone: string; fullName: string | null };
type Tokens = { accessToken: string; refreshToken: string; user: UserInfo };

export const hasSession = () => !!localStorage.getItem(REFRESH);

function saveTokens(t: Tokens) {
  localStorage.setItem(ACCESS, t.accessToken);
  localStorage.setItem(REFRESH, t.refreshToken);
  window.dispatchEvent(new Event("auth-changed"));
}

export function clearTokens() {
  localStorage.removeItem(ACCESS);
  localStorage.removeItem(REFRESH);
  window.dispatchEvent(new Event("auth-changed"));
}

async function raw(method: string, url: string, body?: unknown, token?: string | null): Promise<Response> {
  const headers: Record<string, string> = {};
  if (token) headers["Authorization"] = "Bearer " + token;
  if (body !== undefined) headers["Content-Type"] = "application/json";
  return fetch(url, { method, headers, body: body === undefined ? undefined : JSON.stringify(body) });
}

let refreshing: Promise<boolean> | null = null;

/** Bir vaqtda bir nechta so'rov 401 olsa ham, yangilash faqat bir marta bajariladi. */
function refresh(): Promise<boolean> {
  if (!refreshing) {
    refreshing = (async () => {
      const refreshToken = localStorage.getItem(REFRESH);
      if (!refreshToken) return false;
      try {
        const res = await raw("POST", "/api/auth/refresh", { refreshToken });
        if (!res.ok) {
          if (res.status === 401 || res.status === 403) clearTokens();
          return false;
        }
        saveTokens((await res.json()) as Tokens);
        return true;
      } catch {
        return false;
      } finally {
        setTimeout(() => (refreshing = null), 0);
      }
    })();
  }
  return refreshing;
}

async function parse<T>(res: Response): Promise<T> {
  if (!res.ok) {
    let message = "Xato yuz berdi (" + res.status + ")";
    try {
      const data = await res.json();
      if (data.error) message = data.error;
    } catch {
      /* javob JSON emas */
    }
    throw new ApiError(res.status, message);
  }
  if (res.status === 204) return undefined as T;
  return (await res.json()) as T;
}

async function request<T>(method: string, url: string, body?: unknown, auth = false): Promise<T> {
  let res = await raw(method, url, body, auth ? localStorage.getItem(ACCESS) : null);
  if (auth && res.status === 401 && (await refresh())) {
    res = await raw(method, url, body, localStorage.getItem(ACCESS));
  }
  return parse<T>(res);
}

/** Ochiq (tokensiz) so'rovlar: katalog. */
export const pub = { get: <T>(url: string) => request<T>("GET", url) };

/** Kirgan foydalanuvchi so'rovlari. */
export const api = {
  get: <T>(url: string) => request<T>("GET", url, undefined, true),
  post: <T>(url: string, body?: unknown) => request<T>("POST", url, body ?? {}, true),
  patch: <T>(url: string, body: unknown) => request<T>("PATCH", url, body, true),
};

// ---- Kirish (Telegram bot orqali) ----
export const auth = {
  start: (phone: string) =>
    request<{ loginToken: string; botUrl: string; expiresInSeconds: number }>("POST", "/api/auth/start", { phone }),
  status: (loginToken: string) => request<{ status: string }>("POST", "/api/auth/status", { loginToken }),
  async verify(loginToken: string, code: string): Promise<UserInfo> {
    const t = await request<Tokens>("POST", "/api/auth/verify", { loginToken, code });
    saveTokens(t);
    return t.user;
  },
  async logout() {
    const refreshToken = localStorage.getItem(REFRESH);
    clearTokens();
    if (refreshToken) await raw("POST", "/api/auth/logout", { refreshToken }).catch(() => undefined);
  },
};

// ---- Turlar ----
export type Letter = {
  id: number; position: number; glyph: string; name: string; arabicName: string; sound: string; ipa: string;
  joinsLeft: boolean; pose: string; hint: string; steps: string[]; tip: string; audioUrl: string | null;
};
export type Word = {
  id: number; arabic: string; transliteration: string; meaning: string; category: string;
  exampleArabic: string; exampleMeaning: string; audioUrl: string | null;
};
export type Page<T> = { items: T[]; total: number; page: number; size: number };
export type CourseCard = {
  id: number; title: string; subtitle: string; category: string; level: string; coverGlyph: string;
  coverColor: string; coverUrl: string | null; price: number; free: boolean; lessonCount: number; materialCount: number;
};
export type LessonItem = {
  id: number; moduleTitle: string; position: number; title: string; description: string; durationSec: number;
  freePreview: boolean; hasVideo: boolean; locked: boolean; completed: boolean;
};
export type MaterialItem = { id: number; title: string; fileType: string; sizeBytes: number; locked: boolean };
export type CourseDetail = {
  course: CourseCard; description: string; whatYouLearn: string[]; lessons: LessonItem[];
  materials: MaterialItem[]; hasAccess: boolean; purchaseStatus: string | null;
};
export type FileLink = { url: string; expiresInSeconds: number };
export type PurchaseItem = {
  id: number; courseId: number; courseTitle: string; amount: number; status: string; createdAt: string; paidAt: string | null;
};
