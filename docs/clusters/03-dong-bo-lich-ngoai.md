# Cụm 3: Đồng Bộ Lịch Ngoài & Nhập iCalendar / QuickJS

> **Phạm vi bằng chứng**: Phân tích tĩnh từ `composeResources/.../files/calendar/import-calendar.js` (đọc toàn bộ 286 dòng), `timezones.json`, `vendor.json`, `evidence/sql.txt` (3 bảng), `evidence/utf16-full.txt`, `evidence/objc-shared-classes.txt`, `evidence/strings-vi-strings.tsv`.

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 3 cho phép người dùng tích hợp lịch bên ngoài vào Lunaya theo 2 hướng độc lập:
1. **Đồng bộ hai chiều / đọc lịch hệ thống Apple Calendar (EventKit)**:
   - Đọc danh sách lịch trên thiết bị (`ExternalCalendars_ios.kt`, `ExternalCalendarInfo`, `ExternalCalendarPrefs`) và hiển thị sự kiện từ Apple Calendar.
   - Đẩy sự kiện của Lunaya sang Apple Calendar qua `CalendarSyncService`, `CalendarSyncPlanner` và `SystemCalendar_ios.kt` (lưu ánh xạ vào `event.system_event_id`, trạng thái đồng bộ vào `sync_state` với `target = 'system_calendar'`).
2. **Đăng ký & Nhập lịch iCalendar (`.ics` / `webcal://` / `https://`)**:
   - Hỗ trợ nhập từ URL đăng ký (`CalendarSourcesScreen.kt`), mở file `.ics` từ hệ thống, hoặc chọn nhanh từ **7 nguồn ngày lễ iCloud gợi ý** (Việt Nam, Trung Quốc, Đài Loan, Nhật Bản, Hàn Quốc, Singapore, Mỹ) có kiểm tra sức khỏe định kỳ (`SuggestedSourceHealth`).
   - Giới hạn kích thước file tải về: `calendar_source_too_large`: **`"Lịch vượt giới hạn 2 MiB."`**.
   - Nếu tải/cập nhật lỗi, dữ liệu cũ đã cache vẫn được giữ nguyên (`calendar_source_failed`: `"Không cập nhật được nguồn. Dữ liệu đã có được giữ nguyên."`).
   - Cho phép bật/tắt từng nguồn (`enabled`), đổi tên nguồn, đặt múi giờ mặc định cho sự kiện floating (`floating_zone`), làm mới thủ công/nền và gỡ nguồn (xóa toàn bộ `imported_occurrence` của nguồn đó mà không ảnh hưởng sự kiện tự tạo).

---

## 2. Kiến trúc kỹ thuật

**Quan sát**: Điểm đặc biệt của Cụm 3 là việc nhúng **QuickJS** (qua **Cash App Zipline `1.28.0`**) cùng thư viện **ICAL.js `2.2.1`** (`ical.es5.min.cjs`) và kịch bản `import-calendar.js` để phân tích `.ics` đồng nhất và an toàn trong sandbox JS:
- **Repository & Services**: `CalendarSourceRepository`, `CalendarImportService`, `CalendarSyncService`, `CalendarSyncPlanner`, `DownloadCalendar`, `ReadImportedCalendar.kt`, `SuggestedSourceHealth.kt`.
- **iOS Bridges (`*_ios.kt`)**: `ExternalCalendars_ios.kt`, `SystemCalendar_ios.kt`, `SystemCalendarView.kt`, `QuickEvents_ios.kt`.
- **JS Sandbox (`files/calendar/`)**: `import-calendar.js` + `ical.es5.min.cjs` + `timezones.json` (dữ liệu múi giờ IANA `VTIMEZONE`).

```mermaid
flowchart TD
    SRC["URL .ics / iCloud Holidays / File .ics"] --> DL["DownloadCalendar (giới hạn 2 MiB)"]
    DL --> REPO["CalendarSourceRepository (calendar_source.raw_content)"]
    REPO --> READ["ReadImportedCalendar.kt"]
    TZ["timezones.json (597 IANA VTIMEZONE)"] --> READ
    READ --> QJS["QuickJS / Zipline Sandbox (ical.es5.min.cjs + import-calendar.js)"]
    QJS --> OCC["imported_occurrence & calendar_cache_window"]
    EVK["Apple EventKit (ExternalCalendars_ios / SystemCalendar_ios)"] <--> SYNC["CalendarSyncService & CalendarSyncPlanner"]
    SYNC --> EV_TBL["event.system_event_id & sync_state"]
```

---

## 3. Mô hình dữ liệu

### 3.1. 3 Bảng SQLDelight (`evidence/sql.txt` dòng 898–936)

**Quan sát**:

1. **`calendar_source`** (nguồn lịch đăng ký):
   - `id TEXT NOT NULL PRIMARY KEY`
   - `url TEXT NOT NULL`, `name TEXT NOT NULL`
   - `floating_zone TEXT NOT NULL` (múi giờ áp dụng cho sự kiện không có TZID)
   - `enabled INTEGER NOT NULL DEFAULT 1`
   - `revision INTEGER NOT NULL DEFAULT 1` (tăng mỗi lần sửa `url`, `name`, `floating_zone`, `enabled`, `deleted`, hoặc `commitRefresh`)
   - `raw_content TEXT` (nội dung `.ics` thô được cache; bị xóa `NULL` khi sửa URL hoặc xóa mềm)
   - `last_refresh INTEGER` (epoch millis lần tải gần nhất)
   - `deleted INTEGER NOT NULL DEFAULT 0`

2. **`imported_occurrence`** (các lần diễn ra đã bung từ `.ics` trong cửa sổ cache):
   - Khóa chính gộp: `PRIMARY KEY(source_id, uid, recurrence_id)` (`source_id` tham chiếu `calendar_source(id)`).
   - Nội dung: `title`, `location`, `notes`, `start_utc INTEGER`, `end_utc INTEGER`, `is_all_day INTEGER`.
   - Nhắc nhở & Ngày dân sự: `reminder_minutes INTEGER`, `start_civil_date TEXT`, `end_civil_date TEXT`, `alarm_json TEXT`.

3. **`calendar_cache_window`** (theo dõi khoảng thời gian `[from_utc, to_utc]` đã bung recurrence):
   - `PRIMARY KEY(source_id, from_utc, to_utc)`.
   - Truy vấn kiểm tra cache: `SELECT count(*) FROM calendar_cache_window WHERE source_id = ? AND from_utc <= ? AND to_utc >= ?`.

### 3.2. Tài nguyên `files/calendar/`

**Quan sát**:
- **`vendor.json`**: Khai báo 2 thành phần JS/Engine kèm SHA-256:
  - `ical.js` v`2.2.1` (`MPL-2.0`, file `ical.es5.min.cjs`, SHA-256 `74b6aa16936daa102ca216a29c8c25b53468762dd793bd9b106074aaa7961c65`).
  - `quickjs` v`2021-03-27` (`QuickJS-MIT`, từ `cashapp/zipline` v`1.28.0`).
- **`timezones.json`**: Dữ liệu IANA tzdata phiên bản **`2026e`** (`https://data.iana.org/time-zones/releases/tzdata2026e.tar.gz`), chứa **`597` định nghĩa `VTIMEZONE`** (ví dụ `Africa/Abidjan`, ...), giúp QuickJS xử lý chính xác quy tắc DST lịch sử và tương lai mà không cần tra hệ điều hành.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

**Quan sát trực tiếp từ `import-calendar.js` (dòng 1–286)**:

1. **Phát hiện & nạp múi giờ thiếu (`calendarTimezones`, `registerCalendarTimezone`)**:
   - Bước 1: Kotlin gọi `calendarTimezones(content, floatingZone, reminderZone)` để quét `X-WR-TIMEZONE`, `reminderZone` và mọi thuộc tính có tham số `TZID` trong `.ics`, trả về danh sách các TZID chưa có trong `VTIMEZONE` của file và chưa đăng ký trong `ICAL.TimezoneService`.
   - Bước 2: Kotlin lấy từng chuỗi `VTIMEZONE` tương ứng từ `timezones.json` và gọi `registerCalendarTimezone(content, expected)` / `registerCalendarDeviceTimezone(content, expected)` để nạp vào QuickJS.

2. **Kiểm định cấu trúc `.ics` (`readCalendar`)**:
   - Bắt buộc root là `vcalendar` (`Expected VCALENDAR`) và `VERSION:2.0` (`Unsupported calendar version`).
   - Mọi giá trị `date`, `date-time`, `period` đều được kiểm tra: không chấp nhận năm `0000` và phải parse-serialize khớp nguyên văn qua `ICAL.Time.fromString(value).toString() === value` (`Invalid civil date or time`).
   - Mọi `VEVENT` bắt buộc có `UID` và `DTSTART` (`Missing event identity or start`); nếu `end < start` báo lỗi `Event ends before it starts`.
   - Ngưỡng bảo vệ chống DoS / file quá lớn:
     - Số `VEVENT` gốc tối đa: `components.length > maximum` → `Too many events`.
     - Số lần lặp mở rộng tối đa: `steps > 200000` → `Recurrence expansion limit`.
     - Số occurrence đầu ra tối đa: `occurrences.length > maximum` → `Too many occurrences`.

3. **Khử trùng lặp & Xử lý ngoại lệ lặp**:
   - Comment tiếng Việt trong `import-calendar.js` (dòng 108): *"Bản sao giống hệt (trừ dấu thời gian và số phiên bản) của cùng một VEVENT chỉ giữ một; UID trùng mà khác nội dung vẫn là lỗi."* Các thuộc tính động bị bỏ qua khi so sánh fingerprint là `['dtstamp', 'last-modified', 'created', 'sequence']`. Nếu 2 `VEVENT` khác nội dung mà trùng `UID` → `Duplicate event UID`.
   - Hỗ trợ `RDATE` dạng `VALUE=PERIOD` (tính `periodEnds` riêng cho từng slot) và tự bổ sung `DTSTART` vào `RDATE` nếu sự kiện có `RDATE` mà không có `RRULE`.
   - Hỗ trợ `RECURRENCE-ID` (`exceptions`) và ngoại lệ sửa tương lai (`event.modifiesFuture()`), tự động nới rộng `horizon` nếu ngoại lệ dịch chuyển thời gian về trước (`backShift`).
   - Bỏ qua các sự kiện/ngoại lệ có `STATUS:CANCELLED`.

4. **Phân giải nhắc nhở `VALARM` & `reminderZone`**:
   - Nếu `VALARM` dùng `TRIGGER` dạng `DURATION`: hỗ trợ cả `RELATED=START` (mặc định) và `RELATED=END`; nếu là sự kiện cả ngày (`isDate`) và có `deviceZone` thì quy đổi theo múi giờ thiết bị (`deviceZone`), ngược lại dùng `floatingZone`.
   - Nếu một `VEVENT` có nhiều `VALARM`, thuật toán chọn **mốc nhắc sớm nhất** (`target < reminderTime`).
   - Khi truyền `reminderZone`, hàm tự mở rộng cửa sổ `[from, to]` thêm `±2 ngày` (cộng `offset` của alarm) để bắt được các sự kiện có alarm rơi vào cửa sổ nhắc nhở, rồi lọc chỉ trả về các occurrence có `reminderTime` nằm trong `[reminderFrom, reminderTo)`.

5. **7 nguồn ngày lễ iCloud gợi ý (`utf16-full.txt`)**:
   - `https://calendars.icloud.com/holidays/vn_vi.ics` (Việt Nam)
   - `https://calendars.icloud.com/holidays/cn_zh.ics` (Trung Quốc)
   - `https://calendars.icloud.com/holidays/tw_zh.ics` (Đài Loan)
   - `https://calendars.icloud.com/holidays/jp_ja.ics` (Nhật Bản)
   - `https://calendars.icloud.com/holidays/kr_ko.ics` (Hàn Quốc)
   - `https://calendars.icloud.com/holidays/sg_en.ics` (Singapore)
   - `https://calendars.icloud.com/holidays/us_en.ics` (Mỹ)

---

## 5. Tích hợp ngoài / nền tảng

**Quan sát**:
- **Apple EventKit (`ExternalCalendars_ios.kt`, `SystemCalendar_ios.kt`, `QuickEvents_ios.kt`)**: Đọc lịch hệ thống và đồng bộ sự kiện Lunaya sang EventKit theo kế hoạch từ `CalendarSyncPlanner` (có chuyển đổi `RepeatRule` sang `EKRecurrenceRule` qua `rruleFor`).
- **Mạng & Định dạng URL**: Tải `.ics` qua Ktor Client (`DownloadCalendar`), giới hạn tối đa **2 MiB**. Hỗ trợ kiểm tra định kỳ tình trạng khả dụng của các nguồn gợi ý (`SuggestedSourceHealth.probeDueSources`).
- **Deep Links**: `lunaya://import`, `lunaya://import/`, `lunaya://calendar-sync`, và Document Type mở tệp `.ics` trực tiếp từ iOS Files / Mail / Safari (`SceneDelegate`).

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Giá trị hằng số `maximum` và kích thước cửa sổ `calendar_cache_window`**: Cần kiểm tra thân hàm `ReadImportedCalendar.kt` và `CalendarImportService` xem `maximum` là bao nhiêu (ví dụ 2.000 hay 5.000) và mỗi lần `ensureRange` mở rộng cửa sổ cache bao nhiêu tháng.
2. **Chi tiết `CalendarSyncPlanner` với sự kiện Âm lịch**: EventKit (iOS `EKEvent`) không hỗ trợ lặp Âm lịch chuẩn Việt Nam natively; cần xác minh `CalendarSyncPlanner` bung trước bao nhiêu năm hoặc ghi từng occurrence đơn lẻ khi đồng bộ sự kiện Âm lịch sang Apple Calendar.
3. **Cơ chế `SuggestedSourceHealth`**: Xác định chu kỳ probe (ví dụ mỗi 7 ngày hay mỗi lần mở màn hình Nguồn lịch) và cách xử lý khi một URL iCloud trả về lỗi HTTP.
