# Sự Kiện, Kế Hoạch (Todo/Plan), Nhắc Nhở & Báo Thức

## Context & Entry

- **Phạm vi**: Cụm 2 của Lunaya Lịch Việt (`app.lunaya.lichviet` v1.0.16), quản lý vòng đời sự kiện Âm/Dương, kế hoạch (Todo/Plan), checklist mẫu, người liên quan, nhắc nhở đa tầng, báo thức vượt im lặng, Live Activity và chia sẻ sự kiện (`ui.events`, `ui.plan`, `ui.alarm`, `domain.plan`, `domain.share`).
- **Routes điều hướng (`app.lunaya.calendar.ui.nav.*`)**:

| Route Destination | Màn hình / Tệp UI chính | Vai trò |
|---|---|---|
| `TopDestination.Events` | `EventsScreen.kt`, `EventsPane.kt` | Quản lý sự kiện, kế hoạch (Plan/Todo), đếm ngược |
| `EventViewDestination` | `ui.events/EventViewScreen.kt`, `EventShareMenu.kt` | Xem chi tiết sự kiện, checklist, chia sẻ sự kiện |
| `EventEditDestination` | `ui.events/EventEditScreen.kt` | Tạo/sửa sự kiện (lặp Âm/Dương, AI tạo nháp, nhắc nhở, người liên quan) |
| `PastEventsDestination` | `ui.events/PastEventsScreen.kt`, `PastEventsList.kt`, `SuKienDaQua.kt` | Lịch sử sự kiện đã qua |
| `AlarmClockDestination` | `ui.alarm/AlarmClockScreen.kt` | Đồng hồ báo thức độc lập (tích hợp AlarmKit) |
| `AlarmEditDestination` | `ui.alarm/AlarmEditScreen.kt` | Tạo/sửa báo thức theo lịch |

- **Deep Links, AppIntents & Native Bridges (IPC)**:
  - Deep links: `lunaya://event/`, `lunaya://plan`, `lunaya://tool/alarm-clock`; Launch Actions: `NEW_EVENT`, `OPEN_EVENT`, `OPEN_PLAN`.
  - Siri AppIntents (`PlanIntentBridge.kt`): `AddTodoIntent`, `TodayPlanIntent`.
  - Apple Watch IPC: `WatchBridgeImpl` (+ `WatchCommandQueue`), `WatchCommandBridge.kt`, `WatchTodoApply.kt`.
  - AlarmKit IPC: `IosAlarmPlatform` (`AlarmPlatform_ios.kt`) ↔ `AlarmKitBridgeImpl` (Swift, iOS 26+: `requestAlarmKit`, `replaceAlarmKit`, `AlarmKitItem`, `AlarmKitEntry`).
  - Live Activity IPC: `PrepActivityService` ↔ `PrepActivityBridgeImpl` (Swift) → `PrepLiveActivity` (`LunayaWidget.appex`, `PrepActivity(eventId=...)`).
  - Notifications IPC: `Notifications_ios.kt` (`UNUserNotificationCenter`), `NotificationScheduler`, `NotificationBatch.kt`.
- **Network endpoints**:
  - Chia sẻ sự kiện web (`EventShareCodec`): `https://lunaya.vanvolabs.com/e#<payload>` (dữ liệu nằm trong URL fragment `#`, không gửi lên server).
  - Đồng bộ E2EE Firestore (`FirestoreBridgeImpl`): `EventSyncService`, `TodoSyncService`, `ChecklistSyncService`, `AcquaintanceSyncService`, `CategorySyncService` (dựa trên `updated_at` LWW và `deleted = 1`).

## Workflow & Rules

- **Sự kiện Dương lịch / Âm lịch (`EventRepository`, `EventOccurrences.kt`, `EventDraftDate.kt`)**:
  - Hỗ trợ sự kiện cả ngày (`is_all_day = 1`, `all_day_date` ISO) hoặc theo giờ (`start_utc`, `end_utc`), sự kiện Âm lịch (`is_lunar = 1`, `lunar_day`, `lunar_month`, `lunar_leap`), gắn danh mục màu (`event_category`) và thành viên gia phả (`member_id`).
- **Quy tắc lặp (`RepeatRule`, `RepeatDays.kt`, `NthWeekday`)**:
  - Hỗ trợ `NONE`, `DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`, `LUNAR_YEARLY`.
  - Sự kiện lặp Âm lịch giữ nguyên ngày âm gốc và mỗi năm tính lại ngày dương tương ứng.
  - `repeat_days`: bitmask nguyên với bit `i` biểu diễn `ngày bắt đầu + i`; `repeat_until_days`: ngày cuối còn lặp = `ngày bắt đầu + repeat_until_days` (`NULL` = lặp vô hạn).
- **Sửa/Xóa chuỗi lặp (`RecurringEditService`, `RecurringEdits.kt`, `OccurrenceKeys.kt`)**:
  - **Chỉ lần này** (`saveThis` / `deleteThis`): thêm khóa lần lặp vào `excluded_occurrences` (phân tách bằng dấu phẩy); nếu sửa thì tạo bản ghi thay thế trỏ `series_id` về chuỗi gốc và ghi `original_occurrence`.
  - **Lần này và các lần sau** (`saveFollowing` / `deleteFollowing`): cắt `repeat_until_days` của chuỗi cũ, nhân bản checklist (`copyChecklist`) và người liên quan (`copyFollowingPeople`); kiểm tra mất mát checklist (`checklistLoss`).
  - **Toàn bộ chuỗi** (`saveAllOccurrences` / `deleteAll`).
- **Kế hoạch, Checklist & Todo (`PlanTemplateRepository`, `ChecklistRepository.kt`, `TodoRepository`, `TaskMilestoneService`, `MocViec.kt`, `ViecHienHanh.kt`)**:
  - Nạp 11 mẫu kế hoạch từ `plan_templates.json`, tự tính ngày việc cần làm theo `daysBefore`, gợi ý chọn ngày tốt (`dayPickTasks`), hỗ trợ `assignee` và liên kết `prayer_id`, theo dõi hoàn thành từng lần lặp qua `done_for`.
- **Nhắc nhở đa tầng & Báo thức (`ReminderPlanner.kt`, `ReminderService`, `DoiNhac.kt`, `AlarmSchedule.kt`)**:
  - Tổng hợp nguồn nhắc: `EVENT`, `TODO`, `holidayReminders`, `milestoneReminders`, `immediateReminder`, `immediateTodoReminder` và chống trùng lặp (`dedupe`).
  - Phân kênh qua `AlarmChannel`: `NOTIFICATION` (thông báo thường) vs `ALARM` (báo thức AlarmKit khi bật `event_reminder_alarm`).
- **Chia sẻ & Người liên quan**: Xuất `.ics` (`rememberIcsShare`) hoặc link `lunaya.vanvolabs.com/e#<payload>`; quản lý người quen (`AcquaintanceRepository`) và gắn nhiều người vào mục (`ItemPeopleRepository`).
- **Lưu ý kỹ thuật SQLite migration (`sql.txt` dòng 999–1002)**: `DROP COLUMN` cột cuối không chạy được trên SQLite (lỗi `'incomplete input'`), test dựng trạng thái trước migration phải tạo lại bảng (`CREATE TABLE … AS SELECT`).

## Data & State

- **15 bảng SQLDelight & 1 View (`evidence/sql.txt` dòng 885–1235)**:

| Bảng / View | Khóa chính | Cột chính |
|---|---|---|
| `event` | `id TEXT` | `title`, `location`, `notes`, `is_all_day`, `start_utc`, `end_utc`, `is_lunar`, `lunar_day`, `lunar_month`, `lunar_leap`, `repeat_rule` (`'NONE'`), `reminder_min`, `category_id`, `system_event_id`, `updated_at`, `deleted`, `member_id`, `all_day_date`, `repeat_days`, `repeat_until_days`, `excluded_occurrences`, `series_id`, `original_occurrence` |
| `event_category` | `id TEXT` | `name`, `color_argb`, `sort_order`, `is_builtin`, `updated_at`, `deleted` |
| `event_meta` | `event_id TEXT` | `repeat_nth`, `reminders`, `anniversary` (`0`), `updated_at`, `deleted` |
| `event_nudge` | `event_id TEXT` | `days INTEGER NOT NULL` |
| `event_month_day` | `event_id TEXT` | `day INTEGER NOT NULL` |
| `event_countdown` | `event_id TEXT` | *(chỉ có `event_id`)* |
| `event_auto_reminders` | `event_id TEXT` | `reminders TEXT NOT NULL` |
| `event_reminder_alarm` | `event_id TEXT` | *(chỉ có `event_id`)* |
| `event_checklist_item` | `id TEXT` | `event_id`, `text`, `sort_order`, `done_for`, `updated_at`, `deleted` |
| `checklist_item_meta` | `item_id TEXT` | `offset_days`, `assignee`, `prayer_id`, `updated_at`, `deleted` |
| `todo` | `id TEXT` | `title`, `notes`, `is_all_day`, `due_utc`, `all_day_date`, `is_lunar`, `lunar_day`, `lunar_month`, `lunar_leap`, `repeat_rule`, `repeat_days`, `repeat_until_days`, `reminder_min`, `category_id`, `done_for`, `updated_at`, `deleted`, `excluded_occurrences` |
| `plan_template` | `id TEXT` | `name`, `items` (`'[]'`), `hidden`, `sort_order`, `updated_at`, `deleted` |
| `plan_template_event` | `template_id TEXT` | `event TEXT NOT NULL` |
| `acquaintance` | `id TEXT` | `name`, `birth_date`, `birth_time`, `gender` (`'UNKNOWN'`), `sort_order`, `updated_at`, `deleted` |
| `item_people` | `owner_key TEXT` | `people` (`'[]'`), `updated_at`, `deleted` |
| `event_meta_full` *(View)* | — | Gộp `event_meta` + `nudge_days`, `month_day`, `countdown` (0/1), `auto_reminders`, `reminder_alarm` (0/1) |

- **JSON `plan_templates.json`** (**11 mẫu**: Giỗ, Sinh nhật, Tết Nguyên đán, Cưới hỏi, Khai trương, Động thổ, Dựng cột – cất nóc, Nhập trạch, Đầy tháng, Thôi nôi, Kỷ niệm):
  - Schema: `slug`, `nameVi`, `nameEn`, `dayPickTasks` (có ở 5 mẫu `cuoi-hoi`, `khai-truong`, `dong-tho`, `cat-noc`, `nhap-trach`), `event { repeat?, reminders: int[], category, nudgeDays? }`, `tasks[] { textVi, textEn, daysBefore }`.
- **Codecs & Enums**: `EventMetaCodec.kt`, `TodoCodec.kt`, `PlanCodec.kt`, `PeopleCodec.kt`, `CustomCountdowns.kt`, `UpcomingEvents.kt`, `UpcomingCountdowns.kt`; Enums `RepeatRule` (`NONE, DAILY, WEEKLY, MONTHLY, YEARLY, LUNAR_YEARLY`), `AlarmChannel` (`NOTIFICATION, ALARM`), `gender` (`UNKNOWN`).

## Open Questions

- **Định dạng payload `EventShareCodec`** *(binary arm64 đã strip symbol)*: Cần dịch ngược để biết thuật toán nén/mã hóa (JSON + zlib/deflate + base64url) và danh sách trường bị `sanitize` trong link `https://lunaya.vanvolabs.com/e#...`.
- **Decision D2 (LOCKED — Phase 13) — Quy tắc lặp `LUNAR_YEARLY` cho ngày 30 và tháng nhuận**:
  - Ngày `30` Âm lịch trong tháng thiếu (29 ngày) tự động rơi vào ngày `29` của tháng Âm đó (khớp truyền thống Giao thừa / ngày giỗ cuối tháng).
  - Sự kiện `LUNAR_YEARLY` mặc định lặp vào tháng chính không nhuận (`lunar_leap = 0`). Khi bật `lunar_leap = 1` (*Bao gồm / ưu tiên tháng nhuận*), sự kiện rơi vào tháng nhuận tương ứng nếu năm đó có tháng nhuận đó, và lùi về tháng chính cùng số trong các năm không nhuận.
- **Trần 64 pending notifications của iOS**: `ReminderPlanner` lập lịch cuốn chiếu tối đa `64` thông báo gần nhất theo `triggerEpochMillis` tăng dần (đã cài đặt ở Phase 12).
