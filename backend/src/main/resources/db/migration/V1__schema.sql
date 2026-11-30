-- Arabify ma'lumotlar bazasi sxemasi.
-- Jadvallar bir-biriga oddiy id ustunlari orqali bog'lanadi.

-- Ilova foydalanuvchilari. Telefon raqami Telegram orqali tasdiqlangan.
CREATE TABLE users (
    id               BIGSERIAL PRIMARY KEY,
    phone            VARCHAR(20)  NOT NULL UNIQUE,
    telegram_user_id BIGINT UNIQUE,
    full_name        VARCHAR(120),
    blocked          BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    last_login_at    TIMESTAMPTZ
);

-- Bitta kirish urinishi: ilova raqamni yuboradi, bot kod beradi, ilova kodni qaytaradi.
CREATE TABLE login_requests (
    id                BIGSERIAL PRIMARY KEY,
    public_id         VARCHAR(40)  NOT NULL UNIQUE, -- botga havoladagi ?start= qiymati
    token_hash        VARCHAR(64)  NOT NULL UNIQUE, -- ilovadagi maxfiy login token (faqat hash)
    phone             VARCHAR(20)  NOT NULL,
    client_ip         VARCHAR(64),
    status            VARCHAR(20)  NOT NULL,        -- WAITING_CONTACT, CODE_SENT, USED, FAILED
    pending_telegram_user_id BIGINT,               -- kim botni ochdi (hali tasdiqlanmagan)
    telegram_user_id  BIGINT,                      -- raqami tasdiqlangan Telegram akkaunt
    code_hash         VARCHAR(64),
    code_sent_at      TIMESTAMPTZ,
    code_send_count   INT          NOT NULL DEFAULT 0,
    attempts          INT          NOT NULL DEFAULT 0,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT now(),
    expires_at        TIMESTAMPTZ  NOT NULL
);
CREATE INDEX idx_login_requests_phone ON login_requests (phone, created_at);
CREATE INDEX idx_login_requests_ip ON login_requests (client_ip, created_at);

-- Uzoq muddatli token: access token eskirganda yangisini olish uchun.
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    expires_at  TIMESTAMPTZ  NOT NULL,
    revoked     BOOLEAN      NOT NULL DEFAULT FALSE
);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);

-- Alifbo harflari.
CREATE TABLE letters (
    id           BIGSERIAL PRIMARY KEY,
    position     INT          NOT NULL UNIQUE,  -- 1 dan 28 gacha
    glyph        VARCHAR(8)   NOT NULL,
    name         VARCHAR(40)  NOT NULL,
    arabic_name  VARCHAR(20)  NOT NULL,
    sound        VARCHAR(20)  NOT NULL,
    ipa          VARCHAR(20)  NOT NULL DEFAULT '',
    joins_left   BOOLEAN      NOT NULL,
    pose         VARCHAR(40)  NOT NULL,         -- 3D modeldagi og'iz holati
    hint         TEXT         NOT NULL DEFAULT '',
    steps        TEXT         NOT NULL DEFAULT '', -- har bir qadam alohida qatorda
    tip          TEXT         NOT NULL DEFAULT '',
    audio_key    VARCHAR(255),                  -- MinIO'dagi fayl kaliti
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Lug'at: oddiy so'zlar ro'yxati.
CREATE TABLE words (
    id               BIGSERIAL PRIMARY KEY,
    arabic           VARCHAR(120) NOT NULL,
    transliteration  VARCHAR(120) NOT NULL,
    meaning          VARCHAR(200) NOT NULL,
    category         VARCHAR(40)  NOT NULL,
    example_arabic   VARCHAR(255) NOT NULL DEFAULT '',
    example_meaning  VARCHAR(255) NOT NULL DEFAULT '',
    audio_key        VARCHAR(255),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_words_category ON words (category);

-- Pullik va bepul kurslar.
CREATE TABLE courses (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(160) NOT NULL,
    subtitle        VARCHAR(255) NOT NULL DEFAULT '',
    description     TEXT         NOT NULL DEFAULT '',
    what_you_learn  TEXT         NOT NULL DEFAULT '', -- har bir band alohida qatorda
    category        VARCHAR(40)  NOT NULL DEFAULT '',
    level           VARCHAR(40)  NOT NULL DEFAULT '',
    cover_glyph     VARCHAR(40)  NOT NULL DEFAULT '',
    cover_color     VARCHAR(9)   NOT NULL DEFAULT '#0E6E62',
    cover_key       VARCHAR(255),
    price           BIGINT       NOT NULL DEFAULT 0, -- so'mda, 0 = bepul
    position        INT          NOT NULL DEFAULT 0,
    published       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Kursdagi video darslar.
CREATE TABLE lessons (
    id            BIGSERIAL PRIMARY KEY,
    course_id     BIGINT       NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
    module_title  VARCHAR(160) NOT NULL DEFAULT '',
    position      INT          NOT NULL DEFAULT 0,
    title         VARCHAR(160) NOT NULL,
    description   TEXT         NOT NULL DEFAULT '',
    video_key     VARCHAR(255),
    duration_sec  INT          NOT NULL DEFAULT 0,
    free_preview  BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_lessons_course ON lessons (course_id, position);

-- Kursga tegishli yuklab olinadigan fayllar (PDF, MP3).
CREATE TABLE course_materials (
    id            BIGSERIAL PRIMARY KEY,
    course_id     BIGINT       NOT NULL REFERENCES courses (id) ON DELETE CASCADE,
    title         VARCHAR(160) NOT NULL,
    file_type     VARCHAR(10)  NOT NULL DEFAULT 'PDF',
    object_key    VARCHAR(255) NOT NULL,
    size_bytes    BIGINT       NOT NULL DEFAULT 0,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_materials_course ON course_materials (course_id);

-- Kurs xaridlari. Faqat PAID holatidagi xarid kursni ochadi.
CREATE TABLE purchases (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id),
    course_id   BIGINT       NOT NULL REFERENCES courses (id),
    amount      BIGINT       NOT NULL,
    status      VARCHAR(20)  NOT NULL, -- PENDING, PAID, CANCELLED, REFUNDED
    provider    VARCHAR(20)  NOT NULL, -- APP, MANUAL, FREE
    note        VARCHAR(255) NOT NULL DEFAULT '',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    paid_at     TIMESTAMPTZ
);
CREATE INDEX idx_purchases_user ON purchases (user_id);
CREATE INDEX idx_purchases_status ON purchases (status, created_at);

-- Foydalanuvchi tugatgan darslar.
CREATE TABLE lesson_progress (
    id            BIGSERIAL PRIMARY KEY,
    user_id       BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    lesson_id     BIGINT       NOT NULL REFERENCES lessons (id) ON DELETE CASCADE,
    completed_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    UNIQUE (user_id, lesson_id)
);

-- Admin panel foydalanuvchilari.
CREATE TABLE admins (
    id               BIGSERIAL PRIMARY KEY,
    username         VARCHAR(60)  NOT NULL UNIQUE,
    password_hash    VARCHAR(100) NOT NULL,
    full_name        VARCHAR(120) NOT NULL DEFAULT '',
    role             VARCHAR(20)  NOT NULL, -- ADMIN (hammasi) yoki EDITOR (faqat kontent)
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    failed_attempts  INT          NOT NULL DEFAULT 0,
    token_version    INT          NOT NULL DEFAULT 0, -- parol o'zgarsa oshadi, eski tokenlar ishlamay qoladi
    locked_until     TIMESTAMPTZ,
    last_login_at    TIMESTAMPTZ,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Adminlar nima o'zgartirgani haqida yozuvlar.
CREATE TABLE admin_audit_log (
    id          BIGSERIAL PRIMARY KEY,
    admin_id    BIGINT,
    admin_name  VARCHAR(60)  NOT NULL,
    action      VARCHAR(60)  NOT NULL,
    target      VARCHAR(120) NOT NULL DEFAULT '',
    details     TEXT         NOT NULL DEFAULT '',
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX idx_audit_created ON admin_audit_log (created_at);

-- Bir foydalanuvchida bitta kurs uchun bir vaqtda faqat bitta faol (kutilayotgan yoki to'langan) xarid bo'ladi.
CREATE UNIQUE INDEX uq_purchases_active ON purchases (user_id, course_id) WHERE status IN ('PENDING', 'PAID');
