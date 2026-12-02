# Hạ Tầng Nền Tảng, Cấu Hình, Điều Hướng & Hiệu Năng

## Context & Entry

- **Phạm vi**: Hạ tầng khởi động, Dependency Injection, lưu trữ cục bộ, cấu hình từ xa, điều hướng đa màn hình, bản địa hoá và tối ưu hiệu năng của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498) thuộc các package `di`, `data.db`, `data.settings`, `perf`, `platform`, `ui.nav`, `ui.onboarding`, `ui.settings`, `ui.licenses`, `ui.tools`, `ui.common`.
- **Entry Points & Routes (`ui.nav.*`)**:
  - **iOS Native Host**: `AppDelegate` (`_TtC6iosApp11AppDelegate`) & `SceneDelegate` (`_TtC6iosApp13SceneDelegate`) chuyển tiếp URL, Quick Actions và tệp mở vào `LaunchActionBridge.kt` / `LaunchIntentLedger.kt`, nhúng Compose qua `MainViewController.kt` (`SharedMainViewControllerKt`).
  - **Root & Gate**: `LunayaApp.kt` gắn `StartGate` (`StartGate.kt`), `EncryptionOverlayHost`, `ProfileConflictDialog`, `AccountSwitchDialog` và `NavHost` (Navigation Compose `2.9.2`, 4 tab cấp cao + 57 destinations trong `Destinations.kt`).
  - **Onboarding**: `ui.onboarding/OnboardingScreen.kt` (luồng giới thiệu lần đầu trong `StartGate`).
  - **Settings & Licenses**:
    - `TopDestination.Settings` (`ui.settings/SettingsScreen.kt`, `SettingsPane.kt`) — cùng 3 tab khác trong `TopDestination`: `Today`, `Month`, `Events`.
    - `SettingsSectionDestination` (`ui.settings/SettingsScreen.kt`): các mục con gồm Hồ sơ cá nhân (`HoSoSection`), Tài khoản, Đồng bộ, Mã hóa E2EE, Tải nội dung, Ủng hộ/Donate, Icon ứng dụng, Icon con giáp, Kiểu thanh điều hướng.
    - `LicensesDestination` (`ui.licenses/LicensesScreen.kt`): hiển thị danh sách giấy phép mã nguồn mở từ `licenses.json` (366 entries) và 9 tệp văn bản trong `composeResources/.../files/licenses/`.
- **Tệp Kotlin & Thành phần cốt lõi**:
  - **DI & Storage**: `AppModule.kt` (`SharedAppModuleKt`), `PerfModeModule.kt` (`SharedPerfModeModuleKt`) (Koin `4.2.2`), `DatabaseDriver_ios.kt` (`IosDatabaseDriverFactory`, SQLDelight `2.3.2` + `libsqlite3` cho `lunaya.db`), `DataStoreFactory_ios.kt` (`Documents` / `Application Support/NoBackup` qua `realNoBackupPath`), `SettingsRepository`, `Settings.kt`, `LocalAccountRepository`, `LicenseRepository`.
  - **Navigation & Launch**: `LaunchActionBridge.kt`, `LaunchUrl.kt`, `LaunchIntentLedger.kt`, `DateJumpState.kt`, `StartTabJump.kt`, `TabForRoute.kt`, `Destinations.kt`, `FloatingNavBar`, `SystemGlassNavBar`, `SideRail` / `RailNavBar`, `NavStyleChooser`, `StatusBarTapProbe` (Swift).
  - **Perf, Config & Platform**: `PerfTier.kt`, `PerfTier.ios.kt`, `PerfMode_ios.kt`, `PerfTrace_ios.kt`, `StartupTrace_ios.kt`, `KiemBanMoi.kt`, `AppUpdate.ios.kt`, `AppLanguageSettings_ios.kt`, `AppFiles_ios.kt`, `FreeStorage_ios.kt`, `AppIconAlt_ios.kt`, `ToolUsage.kt`, `FrequentTools.kt`, `ToolShortcuts`, `Online.kt`.
- **Endpoints & Cấu hình ngoài (`Info.plist`)**:
  - Remote Config & Policy: `https://vanvolabs.com/lunaya/config`, `https://vanvolabs.com/lunaya/privacy-policy`.
  - AI Proxy (`Info.plist`): `LunayaAiUrl` = `https://lunaya-ai-proxy.unfreezehq.workers.dev`, `LunayaAiToken` = `<REDACTED>`.
  - Alternate App Icons: 16 icon thay thế khai báo qua `CFBundleAlternateIcons` (`AppIconAlt_ios.kt`).

## Workflow & Rules

- **Cổng khởi động (`StartGate`) & `StartupTrace`**:
  - `StartGate` kiểm soát luồng vào app: xử lý onboarding lần đầu (`OnboardingScreen.kt`), kiểm tra E2EE locked / xung đột hồ sơ (`ProfileConflictDialog`) / tài khoản chờ xoá (`AccountSwitchDialog`) trước khi mở `NavHost`.
  - **`StartGateStep` (4 trạng thái quan sát được trong UTF-16LE)**: `OPEN_NOW`, `WAIT_FOR_TODAY`, `WAIT_FOR_TOOL`, `JUMP_TO_TAB`.
  - **`StartupPhase` / `StartupMarks` (5 mốc đo khởi động)**: `APP_ENTRY` (`app-entry`), `FIRST_COMPOSITION` (`first-composition`), `SETTINGS_LOADED` (`settings-loaded`), `THEME_RESOLVED` (`theme-resolved`), `CONTENT_SHOWN`. Theo dõi thêm chỉ số `startup` và `day_swipe`.
- **Định tuyến Deep Link, Universal Link & Quick Actions**:
  - URL Scheme `lunaya://`: `lunaya://day/`, `lunaya://event/`, `lunaya://plan`, `lunaya://import`, `lunaya://import/` (hỗ trợ `?le=1`), `lunaya://calendar-sync`, `lunaya://theme`, `lunaya://tool/`, `lunaya://tool/quotes`, `lunaya://tool/alarm-clock`, `memory-new`.
  - Universal / Web Share Link: `https://lunaya.vanvolabs.com/e` (chuyển tiếp sang luồng import sự kiện).
  - Home Screen Quick Actions (`UIApplicationShortcutItems`): `app.lunaya.calendar.action.CONVERT`, `app.lunaya.calendar.action.NEW_EVENT`, `app.lunaya.calendar.action.RESET_THEME`.
  - Launch Actions nội bộ: `IMPORT_EVENT`, `OPEN_BACKUP`, `OPEN_DAY`, `OPEN_EVENT`, `OPEN_PLAN`, `OPEN_TOOL`, `IMPORT_THEME`.
- **Cấu hình từ xa & Kiểm tra bản mới (`KiemBanMoi`)**:
  - Đọc `AppRemoteConfig` từ `https://vanvolabs.com/lunaya/config`, đối chiếu `CFBundleShortVersionString` / `CFBundleVersion` (`AppUpdate.ios.kt`).
  - Áp dụng 2 mức cập nhật: `REQUIRED` (`thongBao` / `force_update_title`) bắt buộc cập nhật và `SUGGESTED` (`khuyenNghi` / `soft_update_title`) gợi ý cập nhật; hỗ trợ kiểm tra thủ công trong Cài đặt (*"Kiểm bản mới"* / `settings_update_check`).
- **Hiệu năng thích ứng (`PerfTier` / `PerfMode`), Điều hướng & Bản địa hoá**:
  - **Ngưỡng phân tầng `PerfTier` trên iOS (đã xác thực tại `PerfTier.ios.kt` @ `0x1029fe4b4..0x1029fe564`)**: gọi `NSProcessInfo.processInfo.physicalMemory` và so sánh với ngưỡng **`3,5 GiB` (`0xe0000000 = 3.758.096.384` bytes, lệnh `cmp x21, #0xdfffffff; csel gt`)**: máy có RAM `>= 3,5 GiB` (dòng 4 GB+) nhận tầng đầy đủ (`slot 0`), máy `< 3,5 GiB` nhận tầng rút gọn (`slot 1`). Chế độ đo hiệu năng `-lunayaPerfMode` (thư mục `/lunaya-perf`) có guard *"PerfMode: kho thật đã mở, không bật chế độ đo"* để bảo vệ dữ liệu thật.
  - Thanh điều hướng thích ứng: Gọn (`nav_bar_compact`), Đầy đủ (`nav_bar_full`), tự làm mờ khi rảnh (`navIdleDim`), `SystemGlassNavBar` trên iOS, `SideRail` / `RailNavBar` trên màn hình rộng iPad; thống kê công cụ hay dùng qua `ToolUsage` / `FrequentTools`.
  - Ngôn ngữ: mặc định `vi`, hỗ trợ `en` qua `AppleLanguages` (`AppLanguageSettings_ios.kt`).

## Data & State

- **SQLDelight Schema & Migrations (`lunaya.db`, version ≥ 36)**:
  - Bật `PRAGMA foreign_keys`, `PRAGMA journal_mode`, `PRAGMA synchronous`, `PRAGMA user_version`.
  - Chiến lược nâng cấp: `ALTER TABLE ... ADD COLUMN` cho cột đơn; `CREATE TABLE *_vN` → `INSERT INTO ... SELECT` → `ALTER TABLE ... RENAME TO` cho thay đổi phức tạp (`_v27`, `_v28`, `_v36`).
  - Các mốc migration đã quan sát: `11` (`event.member_id`), `13` (`event.all_day_date`), `20` (`event.repeat_days` bitmask), `21` (`event.repeat_until_days`), `27` (`excluded_occurrences`, `series_id`, `original_occurrence` trên `event` và dựng lại `day_note_v27`), `28` (dựng lại `event_v28`), `36` (dựng lại `todo_v36`), cùng nâng cấp `day_note_moi` → `day_note`, `event_category` (`updated_at`, `deleted`), `imported_occurrence` (`start_civil_date`, `end_civil_date`, `alarm_json`), và các cột gia phả (`birth_name`, `home_name`, `gender`, `sort_order`, `location`, `tree_id`, `deceased`, `birth_time`, `death_time`).
- **DataStore `AppSettings` / `PortableSettings`**:
  - Giao diện & Điều hướng: `themeId`, `useDarkMode`, `navIdleDim`, `fullBarIdleDim`, `lastTab`, `autoOccasionTheme`, `themeBeforeOccasion`, `occasionThemeApplied`, `themeChoiceCompleted`, `iconStylesBeforeSeason`, `styleBackgroundMigrated`, `backgroundSeed`, `backgroundCounts`, `backgroundCatalogEtag`, `backgroundCatalogCheckedAt`.
  - Thông báo & Lịch: `notificationEnabled`, `notifyHolidays`, `notifyLunar1st15th`, `notifyMorningQuote`, `dailyNotifyHour`, `dailyNotifyMinute`, `calendarSyncEnabled`, `syncedCalendarId`.
  - Hồ sơ & Gia phả: `birthDay`, `birthMonth`, `birthYear`, `birthIsMale`, `birthGender`, `profileUpdatedAt`, `familyReferenceId`, `familyRegion`, `familySort`, `nhomSoTuoi`.
  - Nội dung & Hệ thống: `locale`, `tarotDeck`, `playingDeck`, `cellularDownload`, `shareSecret`, `toolUsage`.
- **`AppRemoteConfig` & `Online` State**:
  - `AppRemoteConfig(minBuild=, recommendedBuild=, notice=, storeLink=, encryption=)` với mức `SUGGESTED` (`khuyenNghi`), `REQUIRED` (`thongBao`), `store`.
  - `Online.kt`: `rememberOnline`, `rememberUnmetered`, `rememberSettled`, phân loại tín hiệu `STRONG` / `WEAK`.
- **Dữ liệu tĩnh Giấy phép (`licenses.json`)**:
  - 366 entries thư viện mã nguồn mở trong `licenses.json` kèm 9 tệp văn bản đầy đủ trong `files/licenses/`.

## Open Questions

- **Công thức xếp hạng `FrequentTools`**: Chưa rõ `toolUsage` tính điểm theo tổng số lần mở thuần tuý hay có hệ số suy giảm theo thời gian.
- **Thứ tự ưu tiên chi tiết trong `StartGate.kt`**: Khi phát sinh đồng thời cả deep link mở sự kiện và trạng thái E2EE locked (`NEEDS_CODE`), cần kiểm tra thêm thứ tự nhả hàng đợi của `LaunchIntentLedger`.
