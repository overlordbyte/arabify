// Backend qaytaradigan ma'lumotlar shakli.

export type Role = "ADMIN" | "EDITOR";

export interface AdminInfo {
  id: number;
  username: string;
  fullName: string;
  role: Role;
  active: boolean;
  lastLoginAt: string | null;
  createdAt: string;
}

export interface Page<T> {
  items: T[];
  total: number;
  page: number;
  size: number;
}

export interface DayValue {
  date: string;
  value: number;
}

export interface Dashboard {
  users: number;
  newUsers30d: number;
  courses: number;
  publishedCourses: number;
  words: number;
  letters: number;
  // Pul bilan bog'liq raqamlar muharrir uchun null keladi
  pendingPurchases: number | null;
  paidPurchases: number | null;
  revenueTotal: number | null;
  revenue30d: number | null;
  signupsByDay: DayValue[];
  revenueByDay: DayValue[] | null;
}

export interface UserRow {
  id: number;
  phone: string;
  fullName: string | null;
  telegramLinked: boolean;
  blocked: boolean;
  createdAt: string;
  lastLoginAt: string | null;
}

export interface UserPurchase {
  id: number;
  courseId: number;
  courseTitle: string;
  amount: number;
  status: string;
  provider: string;
  createdAt: string;
  paidAt: string | null;
}

export interface CourseRow {
  id: number;
  title: string;
  subtitle: string;
  category: string;
  level: string;
  coverGlyph: string;
  coverColor: string;
  coverKey: string | null;
  coverUrl: string | null;
  price: number;
  position: number;
  published: boolean;
  description: string;
  whatYouLearn: string[];
  lessonCount: number;
  materialCount: number;
  updatedAt: string;
}

export interface Lesson {
  id: number;
  courseId: number;
  moduleTitle: string;
  position: number;
  title: string;
  description: string;
  videoKey: string | null;
  durationSec: number;
  freePreview: boolean;
}

export interface Material {
  id: number;
  courseId: number;
  title: string;
  fileType: string;
  objectKey: string;
  sizeBytes: number;
}

export interface CourseFull {
  course: CourseRow;
  lessons: Lesson[];
  materials: Material[];
}

export interface LetterView {
  id: number;
  position: number;
  glyph: string;
  name: string;
  arabicName: string;
  sound: string;
  ipa: string;
  joinsLeft: boolean;
  pose: string;
  hint: string;
  steps: string[];
  tip: string;
  audioUrl: string | null;
}

export interface LetterRow {
  view: LetterView;
  audioKey: string | null;
}

export interface WordRow {
  id: number;
  arabic: string;
  transliteration: string;
  meaning: string;
  category: string;
  exampleArabic: string;
  exampleMeaning: string;
  audioKey: string | null;
  audioUrl: string | null;
}

export interface PurchaseRow {
  id: number;
  userId: number;
  userPhone: string;
  courseId: number;
  courseTitle: string;
  amount: number;
  status: string;
  provider: string;
  note: string;
  createdAt: string;
  paidAt: string | null;
}

export interface AuditEntry {
  id: number;
  adminId: number | null;
  adminName: string;
  action: string;
  target: string;
  details: string;
  createdAt: string;
}
