# Cụm 2: Sự Kiện, Kế Hoạch (Todo/Plan), Nhắc Nhở & Báo Thức

> **Phạm vi bằng chứng**: Phân tích tĩnh từ `evidence/sql.txt` (15 bảng SQLDelight + 1 View), `plan_templates.json`, `evidence/utf16-full.txt`, `evidence/objc-shared-classes.txt`, `evidence/strings-vi-strings.tsv`.

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 2 quản lý toàn bộ vòng đời sự kiện cá nhân/gia đình, việc cần làm (Todo/Plan), checklist chuẩn bị theo mẫu, người liên quan, nhắc nhở đa tầng, báo thức vượt chế độ im lặng và chia sẻ sự kiện:
- **Sự kiện (`event` & `event_meta`)**: Hỗ trợ sự kiện theo **Dương lịch** và **Âm lịch** (`is_lunar = 1`, lưu `lunar_day`, `lunar_month`, `lunar_leap`), sự kiện cả ngày (`is_all_day = 1`, `all_day_date`) hoặc theo giờ (`start_utc`, `end_utc`), phân loại theo danh mục màu (`event_category`), gắn với thành viên gia phả (`member_id`).
- **Quy tắc lặp nâng cao & Sửa chuỗi lặp (`RepeatRule`, `RecurringEditService`)**:
  - Hỗ trợ lặp Dương lịch (`NONE`, `DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`), lặp theo thứ tự trong tháng (`NthWeekday`), mặt nạ thứ trong tuần (`repeat_days`), ngày kết thúc (`repeat_until_days`) và lặp **Âm lịch** (`LUNAR_YEARLY`, v.v.).
  - Cho phép sửa/xoá linh hoạt theo 3 phạm vi: **Chỉ lần này** (`saveThis` / `deleteThis` — tạo ngoại lệ qua `excluded_occurrences` + bản ghi thay thế có `series_id`, `original_occurrence`), **Lần này và các lần sau** (`saveFollowing` / `deleteFollowing`), hoặc **Toàn bộ chuỗi** (`saveAllOccurrences` / `deleteAll`).
- **Kế hoạch & Mẫu chuẩn bị (`plan_template`, `plan_template_event`, `event_checklist_item`, `todo`)**:
  - Cung cấp **11 mẫu kế hoạch có sẵn** trong `plan_templates.json` (Giỗ, Sinh nhật, Tết Nguyên đán, Cưới hỏi, Khai trương, Động thổ, Dựng cột – cất nóc, Nhập trạch, Đầy tháng, Thôi nôi, Kỷ niệm) kèm checklist tự động tính ngày theo `daysBefore` và gợi ý chọn ngày tốt (`dayPickTasks`).
  - Cho phép người dùng tạo/chỉnh sửa mẫu kế hoạch riêng (`plan_template`) và checklist gắn từng lần lặp của sự kiện (`done_for`), có thể gán người phụ trách (`assignee`) hoặc liên kết bài văn khấn (`prayer_id`).
  - Việc cần làm độc lập (`todo`) cũng hỗ trợ ngày Âm/Dương, lặp lại, danh mục, nhắc nhở và bỏ qua lần lặp (`excluded_occurrences`).
- **Đếm ngược & Nhắc nhở đa tầng (`ReminderPlanner`, `event_nudge`, `event_auto_reminders`, `event_countdown`)**:
  - Hỗ trợ nhiều mốc nhắc cho một sự kiện (`event_meta.reminders`, `event_auto_reminders`), nhắc trước nhiều ngày (`event_nudge.days`), đếm ngược (`event_countdown`), và mốc việc cần làm (`TaskMilestoneService`, `MocViec.kt`).
- **Báo thức vượt im lặng (`AlarmKit`, `event_reminder_alarm`)**:
  - Kết nối Apple `AlarmKit` (iOS 26+ / `AlarmKitBridgeImpl`) cho phép đặt đồng hồ báo thức độc lập (`AlarmClockScreen.kt`) hoặc nâng cấp nhắc nhở sự kiện thành báo thức (`event_reminder_alarm`).
- **Live Activity chuẩn bị (`PrepActivityService`, `PrepLiveActivity`)**: Hiển thị tiến độ chuẩn bị sự kiện (checklist, đếm ngược) trên Lock Screen / Dynamic Island.
- **Chia sẻ sự kiện (`EventShareCodec`)**: Tạo link web `https://lunaya.vanvolabs.com/e#<payload>` hoặc xuất file `.ics` (`rememberIcsShare`).
- **Người liên quan (`acquaintance`, `item_people`)**: Quản lý danh sách người quen (ngày sinh, giờ sinh, giới tính) và gắn nhiều người vào sự kiện/mục (`owner_key` → `people` JSON).

---

## 2. Kiến trúc kỹ thuật

**Quan sát**:
- **Repositories & Codecs**: `EventRepository`, `EventCategoryRepository`, `ChecklistRepository.kt`, `TodoRepository`, `PlanTemplateRepository`, `AcquaintanceRepository`, `ItemPeopleRepository`, `EventMetaCodec.kt`, `TodoCodec.kt`, `PlanCodec.kt`, `PeopleCodec.kt`, `EventShareCodec`.
- **Domain Services**: `EventOccurrences.kt`, `RecurringEditService`, `RecurringEdits.kt`, `RepeatDays.kt`, `OccurrenceKeys.kt`, `TaskMilestoneService`, `MocViec.kt`, `ViecHienHanh.kt`, `ReminderPlanner.kt`, `ReminderService`, `PrepActivityService`, `CustomCountdowns.kt`.
- **Platform / iOS Bridges**: `Notifications_ios.kt`, `AlarmSchedule.kt`, `AlarmPlatform_ios.kt` (`IosAlarmPlatform`), `AlarmKitBridgeImpl` (Swift), `PrepActivityBridgeImpl` (Swift).
- **UI**: `ui.events.*` (`EventViewScreen.kt`, `EventEditScreen.kt`, `EventShareMenu.kt`, `PastEventsScreen.kt`), `ui.plan.*`, `ui.alarm.*` (`AlarmClockScreen.kt`, `AlarmEditScreen.kt`).

```mermaid
flowchart TD
    UI["UI (EventEditScreen / Plan / AlarmClockScreen)"] --> REPO["Repositories (Event, Todo, Checklist, PlanTemplate, Acquaintance)"]
    REPO --> DB["SQLDelight (15 bảng + View event_meta_full)"]
    REPO --> OCC["EventOccurrences & RecurringEditService"]
    OCC --> REM["ReminderPlanner"]
    REM --> NOTIF["Notifications_ios (UNUserNotificationCenter)"]
    REM --> ALARM["IosAlarmPlatform -> AlarmKitBridgeImpl (Swift)"]
    OCC --> PREP["PrepActivityService -> PrepActivityBridgeImpl (Live Activity)"]
    REPO --> SHARE["EventShareCodec -> lunaya.vanvolabs.com/e#... / .ics"]
```

---

## 3. Mô hình dữ liệu

### 3.1. 15 Bảng SQLDelight & 1 View (`evidence/sql.txt`)

**Quan sát** (trích nguyên văn tên bảng, cột và comment từ `sql.txt` dòng 885–1235):

| Bảng | Khóa chính | Cột chính & Ý nghĩa (từ SQL & comment) |
|---|---|---|
| `event` | `id TEXT` (UUID) | `title`, `location`, `notes`, `is_all_day`, `start_utc` (epoch millis), `end_utc`, `is_lunar`, `lunar_day`, `lunar_month`, `lunar_leap`, `repeat_rule` (mặc định `'NONE'`), `reminder_min` (phút trước sự kiện; NULL = không nhắc), `category_id`, `system_event_id` (ID lịch hệ thống), `updated_at` (last-write-wins), `deleted` (xóa mềm), `member_id` (người trong gia phả), `all_day_date` (ISO), `repeat_days` (bitmask thứ lặp: bit `i` = ngày bắt đầu + `i`), `repeat_until_days` (ngày cuối = bắt đầu + số ngày), `excluded_occurrences` (khóa các lần bỏ, nối bằng dấu phẩy), `series_id`, `original_occurrence` (bản ghi thay thế 1 lần trong chuỗi). |
| `event_category` | `id TEXT` | `name`, `color_argb INTEGER`, `sort_order`, `is_builtin`, `updated_at`, `deleted`. |
| `event_meta` | `event_id TEXT` | `repeat_nth INTEGER`, `reminders TEXT` (nhiều mốc nhắc), `anniversary INTEGER DEFAULT 0`, `updated_at`, `deleted`. |
| `event_nudge` | `event_id TEXT` | `days INTEGER NOT NULL` (số ngày nhắc sớm trước sự kiện). |
| `event_month_day` | `event_id TEXT` | `day INTEGER NOT NULL`. |
| `event_countdown` | `event_id TEXT` | Đánh dấu sự kiện có hiển thị đếm ngược (chỉ có cột `event_id`). |
| `event_auto_reminders` | `event_id TEXT` | `reminders TEXT NOT NULL` (mốc nhắc tự động sinh từ mẫu/cấu hình). |
| `event_reminder_alarm` | `event_id TEXT` | Đánh dấu sự kiện dùng báo thức AlarmKit thay/kèm thông báo thường. |
| `event_checklist_item` | `id TEXT` | `event_id`, `text`, `sort_order`, `done_for TEXT` (lưu các lần lặp đã hoàn thành), `updated_at`, `deleted`. |
| `checklist_item_meta` | `item_id TEXT` | `offset_days INTEGER` (số ngày trước sự kiện), `assignee TEXT`, `prayer_id TEXT` (liên kết bài văn khấn), `updated_at`, `deleted`. |
| `todo` | `id TEXT` | `title`, `notes`, `is_all_day`, `due_utc`, `all_day_date`, `is_lunar`, `lunar_day`, `lunar_month`, `lunar_leap`, `repeat_rule`, `repeat_days`, `repeat_until_days`, `reminder_min`, `category_id`, `done_for`, `updated_at`, `deleted`, `excluded_occurrences`. |
| `plan_template` | `id TEXT` | `name`, `items TEXT DEFAULT '[]'` (JSON checklist mẫu), `hidden INTEGER`, `sort_order`, `updated_at`, `deleted`. |
| `plan_template_event` | `template_id TEXT` | `event TEXT NOT NULL` (cấu hình sự kiện mặc định của mẫu). |
| `acquaintance` | `id TEXT` | `name`, `birth_date`, `birth_time`, `gender DEFAULT 'UNKNOWN'`, `sort_order`, `updated_at`, `deleted`. |
| `item_people` | `owner_key TEXT` | `people TEXT NOT NULL DEFAULT '[]'`, `updated_at`, `deleted`. |

- **View `event_meta_full`** (`sql.txt` dòng 1233–1235): Gộp `event_meta` với `event_nudge` (`nudge_days`), `event_month_day` (`month_day`), `event_countdown` (`countdown` 0/1), `event_auto_reminders` (`auto_reminders`), `event_reminder_alarm` (`reminder_alarm` 0/1).

### 3.2. Schema `plan_templates.json`

**Quan sát**: Mảng gồm **11 mẫu kế hoạch** (`slug`, `nameVi`, `nameEn`, `dayPickTasks`, `event`, `tasks`):
- `event`: `{ repeat?, reminders: int[], category: string, nudgeDays?: int }` (ví dụ `reminders: [0, 1440, 10080]` = đúng giờ, trước 1 ngày, trước 7 ngày).
- `tasks`: mảng `{ textVi, textEn, daysBefore }` (ví dụ Giỗ có 6 việc từ `daysBefore: 14` đến ngày lễ).
- `dayPickTasks`: có mặt ở 5 mẫu phong thủy/nghi lễ (`cuoi-hoi`, `khai-truong`, `dong-tho`, `cat-noc`, `nhap-trach`), mỗi mẫu có 1 task gợi ý chọn ngày tốt.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

1. **Quy tắc lặp Âm lịch & Dương lịch** — **Quan sát**:
   - Comment SQL trên bảng `event`: *"Sự kiện lặp theo ÂM lịch (giỗ, rằm): giữ ngày âm gốc, mỗi năm tính lại ngày dương."*
   - `repeat_days`: bitmask nguyên với bit `i` biểu diễn `ngày bắt đầu + i`.
   - `repeat_until_days`: ngày cuối còn lặp = `ngày bắt đầu + repeat_until_days` (`NULL` = lặp vô hạn).
   - `RepeatRule` trong `utf16-full.txt`: `NONE`, `DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`, `LUNAR_YEARLY`, kết hợp `NthWeekday` và `event_month_day`.

2. **Chỉnh sửa/Xóa chuỗi lặp (`RecurringEditService`)** — **Quan sát**:
   - Khi sửa/xóa một lần đơn lẻ (`saveThis` / `deleteThis`): thêm khóa lần đó vào `excluded_occurrences` (chuỗi phân tách bằng dấu phẩy); nếu sửa thì tạo bản ghi mới trỏ `series_id` về chuỗi gốc và ghi `original_occurrence`.
   - Khi sửa/xóa các lần sau (`saveFollowing` / `deleteFollowing`): cắt `repeat_until_days` của chuỗi cũ và/hoặc nhân bản checklist (`copyChecklist`) và người liên quan (`copyFollowingPeople`). Có kiểm tra mất mát checklist (`checklistLoss`).

3. **Lập lịch nhắc nhở (`ReminderPlanner`)** — **Quan sát**:
   - Tổng hợp nhiều nguồn nhắc: sự kiện (`EVENT`), việc cần làm (`TODO`), ngày lễ (`holidayReminders`), mốc chuẩn bị (`milestoneReminders`), nhắc tức thời (`immediateReminder`, `immediateTodoReminder`), và chống trùng lặp (`dedupe`).
   - Phân kênh qua `AlarmChannel`: `NOTIFICATION` (thông báo thường) vs `ALARM` (báo thức AlarmKit).

4. **Lưu ý kỹ thuật SQLite migration trong `sql.txt`** — **Quan sát**:
   - Comment trong `event` (dòng 999–1002): *"⚠️ `DROP COLUMN` cột cuối KHÔNG chạy được — SQLite parse lại một chuỗi kết bằng `,\n)` và đổ với 'incomplete input'. Test cần dựng lại trạng thái trước migration thì tạo lại bảng (`CREATE TABLE … AS SELECT`)."*

---

## 5. Tích hợp ngoài / nền tảng

**Quan sát**:
- **AlarmKit (`AlarmKitBridgeImpl` — Swift ↔ `IosAlarmPlatform`)**: Xin quyền (`requestAlarmKit`) và thay thế đồng bộ danh sách báo thức (`replaceAlarmKit`) với `AlarmKitItem`, `AlarmKitEntry`.
- **Live Activity (`PrepActivityBridgeImpl` — Swift ↔ `PrepActivityService`)**: Đồng bộ `PrepActivity(eventId=...)` sang `PrepLiveActivity` trong `LunayaWidget.appex`.
- **Siri AppIntents & Apple Watch**: `AddTodoIntent`, `TodayPlanIntent` (`PlanIntentBridge.kt`), `WatchTodoApply.kt` (đồng bộ hoàn thành todo từ Apple Watch).
- **Web Share Link (`EventShareCodec`)**: Chia sẻ sự kiện qua URL fragment `https://lunaya.vanvolabs.com/e#<encoded>` (mã hóa phía client trong fragment `#`, không gửi dữ liệu lên server).
- **Cloud Sync & Backup**: Toàn bộ 15 bảng (trừ các bảng dẫn xuất thuần local nếu có) tham gia đồng bộ E2EE qua Firestore (`EventSyncService`, `TodoSyncService`, `ChecklistSyncService`, `AcquaintanceSyncService`, `CategorySyncService`) dựa trên `updated_at` (LWW) và `deleted = 1`.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Định dạng payload `https://lunaya.vanvolabs.com/e#...`**: Cần kiểm tra mã `EventShareCodec` để biết thuật toán nén/mã hóa (ví dụ JSON + zlib/deflate + base64url) và giới hạn trường được `sanitize` khi chia sẻ.
2. **Xử lý tháng nhuận khi lặp `LUNAR_YEARLY`**: Cần xác minh trong `EventOccurrences.kt` cách xử lý nếu năm gốc là tháng nhuận (`lunar_leap = 1`) hoặc ngày 30 âm vào năm tháng thiếu (29 ngày).
3. **Ngưỡng số lượng thông báo iOS (64 pending notifications)**: Cần kiểm tra `NotificationBatch.kt` và `ReminderPlanner` xem app giới hạn/cuốn chiếu bao nhiêu ngày hoặc bao nhiêu thông báo trước khi vượt trần iOS.
