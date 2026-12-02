-- ============================================================================
-- Lịch Vạn Niên — SQLite / SQLDelight Schema (v36 Production Baseline)
-- Trích xuất và chuẩn hoá từ app.lunaya.lichviet v1.0.16 (build 498)
-- Tổng cộng: 27 bảng chính + 1 view (event_meta_full) + 11 index
-- (Đã loại bỏ 4 bảng tạm dùng trong migration: day_note_moi, day_note_v27, event_v28, todo_v36)
-- ============================================================================

PRAGMA foreign_keys = ON;
-- ----------------------------------------------------------------------------

-- 1. TABLES

-- ----------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS acquaintance (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT NOT NULL,
  birth_time TEXT DEFAULT NULL,
  gender TEXT NOT NULL DEFAULT 'UNKNOWN',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS calendar_source (
  id TEXT NOT NULL PRIMARY KEY,
  url TEXT NOT NULL,
  name TEXT NOT NULL,
  floating_zone TEXT NOT NULL,
  enabled INTEGER NOT NULL DEFAULT 1,
  revision INTEGER NOT NULL DEFAULT 1,
  raw_content TEXT,
  last_refresh INTEGER,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS imported_occurrence (
  source_id TEXT NOT NULL REFERENCES calendar_source(id),
  uid TEXT NOT NULL,
  recurrence_id TEXT NOT NULL,
  title TEXT NOT NULL,
  location TEXT,
  notes TEXT,
  start_utc INTEGER NOT NULL,
  end_utc INTEGER NOT NULL,
  is_all_day INTEGER NOT NULL,
  reminder_minutes INTEGER,
  start_civil_date TEXT,
  end_civil_date TEXT,
  alarm_json TEXT,
  PRIMARY KEY(source_id, uid, recurrence_id)
);

CREATE TABLE IF NOT EXISTS calendar_cache_window (
  source_id TEXT NOT NULL REFERENCES calendar_source(id),
  from_utc INTEGER NOT NULL,
  to_utc INTEGER NOT NULL,
  PRIMARY KEY(source_id, from_utc, to_utc)
);

CREATE TABLE IF NOT EXISTS event_checklist_item (
  id TEXT NOT NULL PRIMARY KEY,
  event_id TEXT NOT NULL,
  text TEXT NOT NULL,
  sort_order INTEGER NOT NULL DEFAULT 0,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS checklist_item_meta (
  item_id TEXT NOT NULL PRIMARY KEY,
  offset_days INTEGER DEFAULT NULL,
  assignee TEXT DEFAULT NULL,
  prayer_id TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS day_note (
    id         TEXT    NOT NULL PRIMARY KEY,
    date_key   TEXT    NOT NULL,
    content    TEXT    NOT NULL,
    updated_at INTEGER NOT NULL,
    deleted    INTEGER NOT NULL DEFAULT 0,
    -- `fmt` v1 (chuỗi JSON) khớp `content`; NULL = ghi chú trơn, máy chưa từng có định dạng (26.sqm).
    format     TEXT DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS event (
    id              TEXT    NOT NULL PRIMARY KEY,  -- UUID, để đồng bộ cloud
    title           TEXT    NOT NULL,
    location        TEXT,
    notes           TEXT,
    is_all_day      INTEGER NOT NULL DEFAULT 0,
    start_utc       INTEGER NOT NULL,              -- epoch millis
    end_utc         INTEGER,
    -- Sự kiện lặp theo ÂM lịch (giỗ, rằm): giữ ngày âm gốc, mỗi năm tính lại ngày dương.
    is_lunar        INTEGER NOT NULL DEFAULT 0,
    lunar_day       INTEGER,
    lunar_month     INTEGER,
    lunar_leap      INTEGER,
    repeat_rule     TEXT    NOT NULL DEFAULT 'NONE',
    reminder_min    INTEGER,                       -- phút trước sự kiện; NULL = không nhắc
    category_id     TEXT,
    system_event_id TEXT,                          -- ID bên lịch hệ thống; NULL nếu chưa sync
    updated_at      INTEGER NOT NULL,              -- last-write-wins khi đồng bộ
    deleted         INTEGER NOT NULL DEFAULT 0,    -- xoá mềm, để đồng bộ được việc xoá
    -- Người trong gia phả mà sự kiện thuộc về; NULL = sự kiện người dùng tự tạo.
    -- Thêm ở migration 11. Xem KDoc `Event.memberId`.
    member_id       TEXT    DEFAULT NULL,
    -- Ngày bắt đầu (ISO) của mục cả ngày theo lịch lúc tạo; NULL = bản ghi cũ. Thêm ở migration 13.
    --
    --  **`DROP COLUMN` cột cuối KHÔNG chạy được**  SQLite parse lại một chuỗi kết bằng
    -- `,\n)` và đổ với *"incomplete input"*. Test cần dựng lại trạng thái trước migration
    -- thì **tạo lại bảng** (`CREATE TABLE  AS SELECT`), xem
    -- `FamilyRepositoryTest.migrationAddsFamilyTablesWithoutChangingExistingEvents`.
    all_day_date    TEXT    DEFAULT NULL,
    -- Mặt nạ thứ lặp của sự kiện hằng tuần, bit i = ngày bắt đầu + i; NULL = thứ của ngày bắt đầu. Thêm ở migration 20.
    repeat_days     INTEGER DEFAULT NULL,
    -- Ngày cuối còn lặp = ngày bắt đầu + số ngày này; NULL = không giới hạn. Thêm ở migration 21.
    repeat_until_days INTEGER DEFAULT NULL,
    -- Khoá các lần đã bỏ khỏi chuỗi, nối bằng dấu phẩy; NULL = không bỏ lần nào. Thêm ở migration 27.
    excluded_occurrences TEXT DEFAULT NULL,
    -- Chuỗi lặp mà sự kiện này thay một lần của nó, và khoá lần ấy. Thêm ở migration 27.
    series_id       TEXT    DEFAULT NULL,
    original_occurrence TEXT DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS event_category (
    id          TEXT    NOT NULL PRIMARY KEY,
    name        TEXT    NOT NULL,
    color_argb  INTEGER NOT NULL,
    sort_order  INTEGER NOT NULL DEFAULT 0,
    is_builtin  INTEGER NOT NULL DEFAULT 0,
    updated_at  INTEGER NOT NULL DEFAULT 0,
    deleted     INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS event_meta (
  event_id TEXT NOT NULL PRIMARY KEY,
  repeat_nth INTEGER DEFAULT NULL,
  reminders TEXT DEFAULT NULL,
  anniversary INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS event_nudge (
  event_id TEXT NOT NULL PRIMARY KEY,
  days INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS event_month_day (
  event_id TEXT NOT NULL PRIMARY KEY,
  day INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS event_countdown (
  event_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS event_auto_reminders (
  event_id TEXT NOT NULL PRIMARY KEY,
  reminders TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS event_reminder_alarm (
  event_id TEXT NOT NULL PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS family_member (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  birth_date TEXT,
  death_date TEXT,
  notes TEXT NOT NULL DEFAULT '',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
  ,birth_name TEXT NOT NULL DEFAULT ''
  ,home_name TEXT NOT NULL DEFAULT ''
  ,gender TEXT NOT NULL DEFAULT 'UNKNOWN'
  ,sort_order INTEGER NOT NULL DEFAULT 0
  ,location TEXT NOT NULL DEFAULT ''
  ,tree_id TEXT NOT NULL DEFAULT ''
  ,deceased INTEGER NOT NULL DEFAULT 0
  ,birth_time TEXT DEFAULT NULL
  ,death_time TEXT DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS family_relation (
  id TEXT NOT NULL PRIMARY KEY,
  from_id TEXT NOT NULL,
  to_id TEXT NOT NULL,
  kind TEXT NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
  ,tree_id TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS family_tree (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS family_self (
  tree_id TEXT NOT NULL PRIMARY KEY,
  member_id TEXT NOT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS family_member_field (
  id TEXT NOT NULL PRIMARY KEY,
  member_id TEXT NOT NULL,
  tree_id TEXT NOT NULL DEFAULT '',
  section TEXT NOT NULL,
  preset TEXT NOT NULL DEFAULT '',
  label TEXT NOT NULL DEFAULT '',
  value TEXT NOT NULL DEFAULT '',
  date TEXT DEFAULT NULL,
  lunar INTEGER NOT NULL DEFAULT 0,
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS item_people (
  owner_key TEXT NOT NULL PRIMARY KEY,
  people TEXT NOT NULL DEFAULT '[]',
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS plan_template (
  id TEXT NOT NULL PRIMARY KEY,
  name TEXT NOT NULL,
  items TEXT NOT NULL DEFAULT '[]',
  hidden INTEGER NOT NULL DEFAULT 0,
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS plan_template_event (
  template_id TEXT NOT NULL PRIMARY KEY,
  event TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS prayer (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  body TEXT NOT NULL,
  occasion TEXT NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sync_state (
    target          TEXT    NOT NULL PRIMARY KEY,  -- 'system_calendar' | '<loại>:<uid>' | '<loại>-full:<uid>'
    last_sync_utc   INTEGER,
    last_error      TEXT,
    cursor          TEXT
);

CREATE TABLE IF NOT EXISTS tarot_draw (
    -- `<ngày Julius>:<kiểu trải>:<vị trí>`  một lá là một dòng. Khoá gộp ba phần thay vì id
    -- tự tăng: rút lại đúng lá ấy trong cùng ngày là **ghi đè**, không phải thêm dòng mới.
    id         TEXT    NOT NULL PRIMARY KEY,
    julian_day INTEGER NOT NULL,
    -- 1 = tarot một lá  3 = tarot ba lá  101 / 103 = bói bài tây.
    --  **Dải `1xx` là cách phân biệt HAI BỘ BÀI trong cùng một bảng.** Chủ dự án chốt
    -- 13/09/2026 rằng lịch sử hai bên phải tách; tách bằng **truy vấn**, không bằng bảng
    -- thứ hai  dữ liệu đã ghi vẫn đọc được, và không cần migration.
    kieu_trai  INTEGER NOT NULL,
    vi_tri     INTEGER NOT NULL,          -- 0-based; trải ba lá là quá khứ/hiện tại/tương lai
    slug       TEXT    NOT NULL,          -- khớp `LaBai.slug`, ví dụ `major_03_empress`
    reversed   INTEGER NOT NULL DEFAULT 0,
    drawn_at   INTEGER NOT NULL           -- epoch millis, để sắp trong cùng một ngày
);

CREATE TABLE IF NOT EXISTS todo (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  notes TEXT DEFAULT NULL,
  is_all_day INTEGER NOT NULL DEFAULT 1,
  due_utc INTEGER NOT NULL,
  all_day_date TEXT DEFAULT NULL,
  is_lunar INTEGER NOT NULL DEFAULT 0,
  lunar_day INTEGER DEFAULT NULL,
  lunar_month INTEGER DEFAULT NULL,
  lunar_leap INTEGER NOT NULL DEFAULT 0,
  repeat_rule TEXT NOT NULL DEFAULT 'NONE',
  repeat_days INTEGER DEFAULT NULL,
  repeat_until_days INTEGER DEFAULT NULL,
  reminder_min INTEGER DEFAULT NULL,
  category_id TEXT DEFAULT NULL,
  done_for TEXT DEFAULT NULL,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0,
  excluded_occurrences TEXT DEFAULT NULL
);



-- ----------------------------------------------------------------------------

-- 2. VIEWS

-- ----------------------------------------------------------------------------

CREATE VIEW IF NOT EXISTS event_meta_full AS
SELECT m.*, n.days AS nudge_days, d.day AS month_day, CASE WHEN c.event_id IS NULL THEN 0 ELSE 1 END AS countdown,
  a.reminders AS auto_reminders, CASE WHEN r.event_id IS NULL THEN 0 ELSE 1 END AS reminder_alarm FROM event_meta m
LEFT JOIN event_nudge n ON n.event_id = m.event_id
LEFT JOIN event_month_day d ON d.event_id = m.event_id
LEFT JOIN event_countdown c ON c.event_id = m.event_id
LEFT JOIN event_auto_reminders a ON a.event_id = m.event_id
LEFT JOIN event_reminder_alarm r ON r.event_id = m.event_id;



-- ----------------------------------------------------------------------------

-- 3. INDEXES

-- ----------------------------------------------------------------------------

CREATE UNIQUE INDEX IF NOT EXISTS calendar_source_url_idx ON calendar_source(url) WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS imported_occurrence_start_idx ON imported_occurrence(start_utc, end_utc);

CREATE INDEX IF NOT EXISTS checklist_event_idx ON event_checklist_item(event_id) WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS day_note_date ON day_note(date_key);

CREATE INDEX IF NOT EXISTS event_start_idx ON event(start_utc) WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS event_lunar_idx ON event(lunar_month, lunar_day) WHERE is_lunar = 1 AND deleted = 0;

CREATE INDEX IF NOT EXISTS event_sync_idx  ON event(updated_at);

CREATE INDEX IF NOT EXISTS event_member_idx ON event(member_id) WHERE member_id IS NOT NULL AND deleted = 0;

CREATE INDEX IF NOT EXISTS event_series_idx ON event(series_id) WHERE series_id IS NOT NULL AND deleted = 0;

CREATE INDEX IF NOT EXISTS family_field_member_idx ON family_member_field(member_id) WHERE deleted = 0;

CREATE INDEX IF NOT EXISTS tarot_draw_day_idx ON tarot_draw(julian_day DESC);

