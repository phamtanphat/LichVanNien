# Đồng Bộ Lịch Ngoài & Nhập iCalendar (QuickJS)

## Context & Entry

- **Phạm vi**: Cụm 3 của Lunaya Lịch Việt (`app.lunaya.lichviet` v1.0.16), xử lý tích hợp lịch hệ thống Apple Calendar (EventKit) và đăng ký/nhập nguồn lịch iCalendar (`.ics` / `webcal://` / `https://`) qua QuickJS/Zipline (`ui.events`, `files/calendar/*`).
- **Routes điều hướng (`app.lunaya.calendar.ui.nav.*`)**:

| Route Destination | Màn hình / Tệp UI chính | Vai trò |
|---|---|---|
| `EventImportDestination` | `ui.events/EventImportScreen.kt` | Nhập sự kiện từ tệp `.ics`, URL hoặc link chia sẻ |
| `CalendarSourcesDestination` | `ui.events/CalendarSourcesScreen.kt` | Quản lý nguồn lịch đăng ký (`.ics`) và lịch hệ thống (EventKit) |
| `ImportedEventsDestination` | `ui.events/ImportedEventsScreen.kt` | Danh sách sự kiện đã nhập từ lịch ngoài |

- **Deep Links, Document Types & Bridges (IPC)**:
  - Deep links: `lunaya://import`, `lunaya://import/`, `lunaya://calendar-sync`; Launch Action: `IMPORT_EVENT`.
  - Document Type (`SceneDelegate`): mở trực tiếp tệp `.ics` từ iOS Files, Mail hoặc Safari.
  - Apple EventKit IPC (`*_ios.kt`): `ExternalCalendars_ios.kt` (`ExternalCalendarInfo`, `ExternalCalendarPrefs`), `SystemCalendar_ios.kt`, `SystemCalendarView.kt`, `QuickEvents_ios.kt`.
  - QuickJS / Cash App Zipline (`1.28.0`) ↔ Kotlin (`ReadImportedCalendar.kt`): chạy `import-calendar.js`, `ical.es5.min.cjs` (`2.2.1`) và `timezones.json`.
- **Network endpoints (`DownloadCalendar` qua Ktor Client & `SuggestedSourceHealth.kt`)**:
  - Hỗ trợ tải `.ics` qua `https://` hoặc `webcal://`.
  - 7 nguồn ngày lễ iCloud gợi ý:
    - `https://calendars.icloud.com/holidays/vn_vi.ics` (Việt Nam)
    - `https://calendars.icloud.com/holidays/cn_zh.ics` (Trung Quốc)
    - `https://calendars.icloud.com/holidays/tw_zh.ics` (Đài Loan)
    - `https://calendars.icloud.com/holidays/jp_ja.ics` (Nhật Bản)
    - `https://calendars.icloud.com/holidays/kr_ko.ics` (Hàn Quốc)
    - `https://calendars.icloud.com/holidays/sg_en.ics` (Singapore)
    - `https://calendars.icloud.com/holidays/us_en.ics` (Mỹ)

## Workflow & Rules

- **Hướng 1 — Apple Calendar (EventKit)**:
  - Đọc danh sách lịch trên thiết bị (`ExternalCalendars_ios.kt`) và hiển thị sự kiện từ Apple Calendar.
  - Đẩy sự kiện Lunaya sang Apple Calendar qua `CalendarSyncService`, `CalendarSyncPlanner` và `SystemCalendar_ios.kt`, chuyển `RepeatRule` sang `EKRecurrenceRule` qua `rruleFor`, lưu ánh xạ vào `event.system_event_id` và trạng thái vào `sync_state` (`target = 'system_calendar'`).
- **Hướng 2 — Đăng ký & Nhập iCalendar (`.ics`)**:
  - Tải qua `DownloadCalendar` với giới hạn kích thước **2 MiB**; vượt ngưỡng báo `calendar_source_too_large` (`"Lịch vượt giới hạn 2 MiB."`).
  - Khi tải/cập nhật lỗi, dữ liệu cache cũ được giữ nguyên (`calendar_source_failed`: `"Không cập nhật được nguồn. Dữ liệu đã có được giữ nguyên."`).
  - `CalendarSourceRepository` cho phép bật/tắt (`enabled`), đổi tên, đặt `floating_zone`, làm mới thủ công/nền và gỡ nguồn (xóa toàn bộ `imported_occurrence` của nguồn mà không ảnh hưởng sự kiện tự tạo).
  - Kiểm tra sức khỏe định kỳ 7 nguồn gợi ý qua `SuggestedSourceHealth.probeDueSources`.
- **Quy trình phân tích `.ics` trong QuickJS (`import-calendar.js`, 286 dòng)**:
  - **Nạp múi giờ**: Kotlin gọi `calendarTimezones(content, floatingZone, reminderZone)` quét `X-WR-TIMEZONE`, `reminderZone` và các tham số `TZID` chưa có trong `VTIMEZONE` của file hoặc `ICAL.TimezoneService`; sau đó nạp chuỗi `VTIMEZONE` từ `timezones.json` qua `registerCalendarTimezone(content, expected)` và `registerCalendarDeviceTimezone(content, expected)`.
  - **Kiểm định cấu trúc (`readCalendar`)**:
    - Bắt buộc root `vcalendar` (`Expected VCALENDAR`) và `VERSION:2.0` (`Unsupported calendar version`).
    - Kiểm tra `date`, `date-time`, `period`: cấm năm `0000` và bắt buộc `ICAL.Time.fromString(value).toString() === value` (`Invalid civil date or time`).
    - Mọi `VEVENT` phải có `UID` và `DTSTART` (`Missing event identity or start`); nếu `end < start` báo `Event ends before it starts`.
    - Ngưỡng chống DoS: `components.length > maximum` → `Too many events`; `steps > 200000` → `Recurrence expansion limit`; `occurrences.length > maximum` → `Too many occurrences`.
  - **Khử trùng lặp & Ngoại lệ lặp**:
    - Bỏ qua thuộc tính động `['dtstamp', 'last-modified', 'created', 'sequence']` khi so sánh fingerprint; bản sao giống hệt giữ một, trùng `UID` mà khác nội dung → `Duplicate event UID`.
    - Hỗ trợ `RDATE` `VALUE=PERIOD` (`periodEnds` riêng từng slot), tự bổ sung `DTSTART` vào `RDATE` nếu có `RDATE` mà không có `RRULE`; hỗ trợ `RECURRENCE-ID` (`exceptions`), `event.modifiesFuture()` (tự nới `horizon` khi `backShift`), bỏ qua `STATUS:CANCELLED`.
  - **Phân giải `VALARM` & `reminderZone`**:
    - `TRIGGER` dạng `DURATION` hỗ trợ `RELATED=START` (mặc định) và `RELATED=END`; sự kiện cả ngày (`isDate`) dùng `deviceZone` nếu có, ngược lại dùng `floatingZone`.
    - Nhiều `VALARM` trên một `VEVENT` chọn mốc nhắc sớm nhất (`target < reminderTime`).
    - Khi truyền `reminderZone`, tự mở rộng cửa sổ `[from, to]` thêm `±2 ngày` (cộng `offset` alarm) rồi lọc chỉ trả về occurrence có `reminderTime` nằm trong `[reminderFrom, reminderTo)`.

## Data & State

- **3 bảng SQLDelight (`evidence/sql.txt` dòng 898–936)**:

| Bảng | Khóa chính | Cột chính |
|---|---|---|
| `calendar_source` | `id TEXT` | `url`, `name`, `floating_zone`, `enabled` (`1`), `revision` (`1`, tăng khi sửa hoặc `commitRefresh`), `raw_content` (cache `.ics`, `NULL` khi sửa URL/xóa mềm), `last_refresh`, `deleted` (`0`) |
| `imported_occurrence` | `(source_id, uid, recurrence_id)` | `title`, `location`, `notes`, `start_utc`, `end_utc`, `is_all_day`, `reminder_minutes`, `start_civil_date`, `end_civil_date`, `alarm_json` |
| `calendar_cache_window` | `(source_id, from_utc, to_utc)` | Truy vấn kiểm tra cache: `SELECT count(*) FROM calendar_cache_window WHERE source_id = ? AND from_utc <= ? AND to_utc >= ?` |

- **Tài nguyên `files/calendar/`**:
  - `import-calendar.js` (286 dòng).
  - `vendor.json`: `ical.js` v`2.2.1` (`MPL-2.0`, `ical.es5.min.cjs`, SHA-256 `74b6aa16936daa102ca216a29c8c25b53468762dd793bd9b106074aaa7961c65`); `quickjs` v`2021-03-27` (`QuickJS-MIT`, `cashapp/zipline` v`1.28.0`).
  - `timezones.json`: IANA tzdata `2026e` (`https://data.iana.org/time-zones/releases/tzdata2026e.tar.gz`), **597 định nghĩa `VTIMEZONE`**.
- **Classes & Services**: `CalendarSourceRepository`, `CalendarImportService`, `CalendarSyncService`, `CalendarSyncPlanner`, `DownloadCalendar`, `ReadImportedCalendar.kt`, `SuggestedSourceHealth.kt`.

## Locked Architecture Decision D5 (Phase 23)

- **Decision D5 — Pure-KMP RFC 5545 Parser (`IcsParser` + `IanaTimezoneTable`):**
  - Instead of embedding native QuickJS/Zipline C++ runtimes across Android ABIs and iOS arm64, `LichVanNien` implements a pure Kotlin Multiplatform RFC 5545 parser (`app.lichvannien.domain.ics.IcsParser`) paired with `IanaTimezoneTable` (defaulting floating times to `Asia/Ho_Chi_Minh` UTC+7).
  - **Hard DoS Guardrails:** Rejects payloads exceeding `2 MiB` (`2,097,152` bytes) with `ImportError.PayloadTooLarge`, caps RRULE expansion at `200,000` steps with `ImportError.StepLimitExceeded`, caps total events/occurrences per file, and bounds expansion to `[today - 2y, today + 5y]`.
  - **Network Security (SSRF Guard):** Accepts only `https://` (rewriting `webcal://` to `https://`), rejecting plaintext `http://`, `file://`, and loopback/RFC-1918/link-local hosts (`127.0.0.0/8`, `10.0.0.0/8`, `172.16.0.0/12`, `192.168.0.0/16`, `169.254.0.0/16`, `localhost`, `::1`).

## Open Questions

- **Hằng số `maximum` & kích thước `calendar_cache_window`** *(binary arm64 đã strip symbol)*: Cần dịch ngược `ReadImportedCalendar.kt` và `CalendarImportService` để xác định ngưỡng `maximum` cho `VEVENT` / `occurrences` và số tháng mở rộng mỗi lần gọi `ensureRange`.
- **Đồng bộ sự kiện Âm lịch sang EventKit**: Apple `EKEvent` không hỗ trợ lặp Âm lịch Việt Nam natively; cần xác minh `CalendarSyncPlanner` bung trước bao nhiêu năm hoặc ghi từng occurrence đơn lẻ.
- **Cơ chế `SuggestedSourceHealth`**: Xác định chu kỳ probe của `probeDueSources` (ví dụ mỗi 7 ngày hay khi mở màn hình Nguồn lịch) và cách xử lý khi URL iCloud trả về lỗi HTTP.
