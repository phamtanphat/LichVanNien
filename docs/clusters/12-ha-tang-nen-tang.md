# Cụm 12: Hạ Tầng Nền Tảng, Cấu Hình, Điều Hướng & Hiệu Năng

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `sql.txt`, `utf16-full.txt`, `objc-shared-classes.txt`, `symbols-by-package.md`, `Info.plist` và `strings-vi-strings.tsv` của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498). Không chạy app; mọi nhận định được phân tách rõ giữa **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

- **Quan sát**:
  - **Khởi động & Cổng kiểm tra (`StartGate`)**: Kiểm soát luồng vào ứng dụng từ lúc mở app (`StartupTrace` ghi nhận mốc `OPEN_NOW`, `WAIT_FOR_TODAY`, `WAIT_FOR_TOOL`, `JUMP_TO_TAB`, `APP_ENTRY`), xử lý onboarding lần đầu, kiểm tra E2EE / xung đột hồ sơ / tài khoản chờ xoá trước khi mở giao diện chính.
  - **Định tuyến Deep Link & Quick Actions**: Hỗ trợ mở thẳng ngày (`lunaya://day/`), sự kiện (`lunaya://event/`), kế hoạch (`lunaya://plan`), nhập lịch/chia sẻ (`lunaya://import`, `https://lunaya.vanvolabs.com/e#...`), đồng bộ lịch (`lunaya://calendar-sync`), theme (`lunaya://theme`), và các công cụ (`lunaya://tool/alarm-clock`, `lunaya://tool/quotes`, `memory-new`) cùng 3 Home Screen Quick Actions (`CONVERT`, `NEW_EVENT`, `RESET_THEME`).
  - **Cấu hình từ xa & Kiểm tra bản mới (`KiemBanMoi`)**: Đọc `AppRemoteConfig` từ `https://vanvolabs.com/lunaya/config` để quyết định cập nhật bắt buộc (`REQUIRED` — `force_update_title`) hoặc gợi ý (`SUGGESTED` — `soft_update_title`), đồng thời có nút kiểm tra thủ công trong Cài đặt (*"Kiểm bản mới"* / `settings_update_check`).
  - **Hiệu năng thích ứng (`PerfTier` / `PerfMode`)**: Phân tầng hiệu năng thiết bị (`devicePerfTier`, `effectivePerfTier` trên iOS) và hỗ trợ chế độ đo hiệu năng chuyên biệt (`-lunayaPerfMode`, thư mục `/lunaya-perf`).
  - **Điều hướng thích ứng & Công cụ hay dùng**: Cho phép chọn kiểu thanh điều hướng (`NavStyleChooser`: Gọn `nav_bar_compact`, Đầy đủ `nav_bar_full`, tự làm mờ khi không dùng `navIdleDim`, `SystemGlassNavBar` trên iOS, `SideRail` / `RailNavBar` cho màn hình rộng iPad) và theo dõi tần suất sử dụng công cụ (`ToolUsage` / `FrequentTools`).
  - **Bản địa hoá (`vi` / `en`)**: Mặc định tiếng Việt, hỗ trợ chuyển ngôn ngữ qua cài đặt hệ thống iOS (`AppleLanguages`, `AppLanguageSettings_ios.kt`).

---

## 2. Kiến trúc kỹ thuật

### 2.1. Dependency Injection & Khởi tạo (**Quan sát** từ `objc-shared-classes.txt`, `utf16-full.txt`)
- **Koin DI (`app.lunaya.calendar.di`)**: `AppModule.kt` (`SharedAppModuleKt`) và `PerfModeModule.kt` (`SharedPerfModeModuleKt`) cung cấp toàn bộ repository, usecase, sync service và bridge cho Compose (`koinInject`).
- **Database Driver (`data.db`)**: `DatabaseDriverFactory` / `IosDatabaseDriverFactory` (`DatabaseDriver_ios.kt`) sử dụng SQLDelight `2.3.2` + `libsqlite3` (`lunaya.db`), bật `PRAGMA foreign_keys`, `PRAGMA journal_mode`, `PRAGMA synchronous`, `PRAGMA user_version`.
- **DataStore Preferences (`data.settings`)**: `DataStoreFactory_ios.kt` quản lý tệp preferences trong vùng `Documents` / `Application Support/NoBackup` (`realNoBackupPath`).
- **Root Composable (`LunayaApp.kt`)**: Gắn `StartGate`, `EncryptionOverlayHost`, `ProfileConflictDialog`, `AccountSwitchDialog`, và `NavHost` (Navigation Compose `2.9.2`).

```mermaid
flowchart TD
    IOS["SceneDelegate / AppDelegate"] -->|"URL / QuickAction / File"| LAB["LaunchActionBridge & LaunchIntentLedger"]
    IOS --> MVC["MainViewController.kt"]
    MVC --> LA["LunayaApp.kt (Koin AppModule)"]
    LA --> SG["StartGate (StartGateStep) + StartupTrace"]
    SG --> NAV["NavHost (TopDestination + 57 Destinations)"]
    NAV --> BAR["FloatingNavBar / SystemGlassNavBar / SideRail"]
    LA --> RC["RemoteConfig (vanvolabs.com/lunaya/config) -> KiemBanMoi"]
    LA --> PT["PerfTier / PerfMode"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Tiến hoá Schema & Migrations SQLDelight (**Quan sát** từ `sql.txt`)
`sql.txt` cho thấy lịch sử nâng cấp schema ít nhất tới **version 36** (`_v27`, `_v28`, `_v36`), sử dụng chiến lược `ALTER TABLE ... ADD COLUMN` cho cột đơn giản và `CREATE TABLE *_vN` → `INSERT INTO ... SELECT` → `ALTER TABLE ... RENAME TO` khi thay đổi ràng buộc/cột phức tạp:
- **Migration 11, 13, 20, 21, 27** (ghi chú trực tiếp trong `sql.txt` dòng 995–1010):
  - `11`: thêm `event.member_id`
  - `13`: thêm `event.all_day_date`
  - `20`: thêm `event.repeat_days` (bitmask thứ lặp)
  - `21`: thêm `event.repeat_until_days`
  - `27`: thêm `excluded_occurrences`, `series_id`, `original_occurrence` trên `event`; đồng thời dựng lại `day_note_v27` (`sql.txt` dòng 1545–1565)
- **Migration 28**: dựng lại `event_v28` (`sql.txt` dòng 1569–1631)
- **Migration 36**: dựng lại `todo_v36` (`sql.txt` dòng 1720–1759)
- **Các migration bảng khác**: `day_note_moi` → `day_note`, thêm cột `updated_at`/`deleted` cho `event_category`, thêm `start_civil_date`/`end_civil_date`/`alarm_json` cho `imported_occurrence`, thêm các cột gia phả (`birth_name`, `home_name`, `gender`, `sort_order`, `location`, `tree_id`, `deceased`, `birth_time`, `death_time`).

### 3.2. Khoá DataStore `AppSettings` (**Quan sát** từ `utf16-full.txt` dòng 89802–89866)
`AppSettings` / `PortableSettings` lưu các khoá chính:
- **Giao diện & Điều hướng**: `themeId`, `useDarkMode`, `navIdleDim`, `fullBarIdleDim`, `lastTab`, `autoOccasionTheme`, `themeBeforeOccasion`, `occasionThemeApplied`, `themeChoiceCompleted`, `iconStylesBeforeSeason`, `styleBackgroundMigrated`, `backgroundSeed`, `backgroundCounts`, `backgroundCatalogEtag`, `backgroundCatalogCheckedAt`.
- **Thông báo & Lịch**: `notificationEnabled`, `notifyHolidays`, `notifyLunar1st15th`, `notifyMorningQuote`, `dailyNotifyHour`, `dailyNotifyMinute`, `calendarSyncEnabled`, `syncedCalendarId`.
- **Hồ sơ & Gia phả**: `birthDay`, `birthMonth`, `birthYear`, `birthIsMale`, `birthGender`, `profileUpdatedAt`, `familyReferenceId`, `familyRegion`, `familySort`, `nhomSoTuoi`.
- **Nội dung & Hệ thống**: `locale`, `tarotDeck`, `playingDeck`, `cellularDownload`, `shareSecret`, `toolUsage`.

### 3.3. `AppRemoteConfig` (**Quan sát** từ `utf16-full.txt` dòng 95434–95444)
- `AppRemoteConfig(minBuild=, recommendedBuild=, notice=, storeLink=, encryption=)` với các mức `SUGGESTED` (`khuyenNghi`), `REQUIRED` (`thongBao`), `store`.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### 4.1. Routing Deep Link & Launch Actions (**Quan sát** từ `Info.plist`, `utf16-full.txt` dòng 86165–86185, 90555, 90612, 95375)
- **URL Scheme `lunaya://`**:
  - `lunaya://day/`, `lunaya://event/`, `lunaya://plan`
  - `lunaya://import`, `lunaya://import/` (kèm tham số `?le=1`)
  - `lunaya://calendar-sync`, `lunaya://theme`
  - `lunaya://tool/`, `lunaya://tool/quotes`, `lunaya://tool/alarm-clock`, `memory-new`
- **Universal / Web Share Link**: `https://lunaya.vanvolabs.com/e` (chuyển tiếp sang luồng import sự kiện).
- **Quick Actions (`UIApplicationShortcutItems`)**:
  - `app.lunaya.calendar.action.CONVERT`
  - `app.lunaya.calendar.action.NEW_EVENT`
  - `app.lunaya.calendar.action.RESET_THEME`
- **Launch Actions khác**: `IMPORT_EVENT`, `OPEN_BACKUP`, `OPEN_DAY`, `OPEN_EVENT`, `OPEN_PLAN`, `OPEN_TOOL`, `IMPORT_THEME`.

### 4.2. Kiểm tra hiệu năng & Khởi động (`StartupTrace`, `PerfTier`, `Online`) (**Quan sát** từ `utf16-full.txt` dòng 95247–95455)
- **Mốc `StartupTrace`**: `OPEN_NOW`, `WAIT_FOR_TODAY`, `WAIT_FOR_TOOL`, `JUMP_TO_TAB`, `APP_ENTRY` (`app-entry`), theo dõi `startup` và `day_swipe`.
- **Chế độ `PerfMode`**: kích hoạt bằng launch argument `-lunayaPerfMode`; có guard *"PerfMode: kho thật đã mở, không bật chế độ đo"* để tránh ghi đè dữ liệu thật của người dùng.
- **Trạng thái mạng (`Online.kt`)**: `rememberOnline`, `rememberUnmetered`, `rememberSettled`, phân loại tín hiệu `STRONG` / `WEAK`.

---

## 5. Tích hợp ngoài / nền tảng

- **Remote Config & Policy**: `https://vanvolabs.com/lunaya/config` và `https://vanvolabs.com/lunaya/privacy-policy`.
- **AI Proxy** (cấu hình trong `Info.plist`): `LunayaAiUrl` = `https://lunaya-ai-proxy.unfreezehq.workers.dev`, `LunayaAiToken` = `<REDACTED>`.
- **iOS Platform Bridges**: `AppUpdate.ios.kt` (kiểm tra `CFBundleShortVersionString` / `CFBundleVersion`), `AppLanguageSettings_ios.kt` (`AppleLanguages`), `AppFiles_ios.kt`, `FreeStorage_ios.kt`, `PerfMode_ios.kt`, `PerfTier.ios.kt`, `StartupTrace_ios.kt`, `StatusBarTapProbe` (cuộn đầu trang khi chạm status bar).
- **16 Alternate App Icons**: khai báo trong `Info.plist` (`CFBundleAlternateIcons` = 16).

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Chưa rõ** danh sách đầy đủ các hằng số trong enum `StartGateStep` và `PerfTier` (ví dụ `LOW`/`MEDIUM`/`HIGH` hay ngưỡng thiết bị iOS cụ thể trong `devicePerfTier`).
2. **Chưa rõ** công thức xếp hạng `FrequentTools` từ `toolUsage` (đếm số lần mở thuần tuý hay có suy giảm theo thời gian).
3. **Đề xuất**: Kiểm tra chi tiết `Settings.kt` và `StartGate.kt` trong binary nếu cần lập sơ đồ chuyển trạng thái chính xác của màn hình khởi động khi kết hợp deep link + E2EE locked.
