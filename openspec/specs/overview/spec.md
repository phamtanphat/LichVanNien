# Overview — Lunaya Lịch Việt (`app.lunaya.lichviet` v1.0.16)

- **Artifact nguồn**: `/Users/phatdroid94/Desktop/lich-van-nien/references/artifacts/app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa` (`SHA-256: 562b0493bf161378f597721084cc1eba2c2c20e6b84fda53eb96e8c210ff6172`, 72.01 MB)
- **Kiến trúc**: **Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)** (`Kotlin 2.4.20`, `Compose 1.12.2`, `arm64`, Minimum iOS `18.0`) bọc bởi lớp vỏ mỏng **Swift (`iosApp`)** và extension **SwiftUI (`LunayaWidget.appex`)**.
- **Độ phủ kiểm tra chéo (REA + Metadata tĩnh)**: 31/31 bảng SQLite, 57/57 `*Destination` + 4 `TopDestination`, 19/19 tệp JSON nghiệp vụ cấp cao, 13 Swift Bridges, 15 AppIntents, 11 Deep Links (`lunaya://`), và 49 Theme JSON (`spec/builtin/*.json`).

## Context & Entry

- **Native iOS Shell (`iosApp`)**:
  - `AppDelegate` (`_TtC6iosApp11AppDelegate`) & `SceneDelegate` (`_TtC6iosApp13SceneDelegate`): Khởi chạy `MainViewController.kt`, xử lý URL schemes (`lunaya://`, `https://lunaya.vanvolabs.com/e#...`, Google OAuth), Document Open (`.ics`, `.lunayabackup`), 3 Quick Actions (`CONVERT`, `NEW_EVENT`, `RESET_THEME`), và `BGTask` (`app.lunaya.lichviet.refresh`).
  - **13 Native Bridges** (`Shared*Bridge` ↔ `iosApp`): `AuthBridgeImpl`, `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl`, `AppCheckSourceImpl`, `CryptoBridgeImpl`, `KeychainBridgeImpl`, `KeyDocBridgeImpl`, `AlarmKitBridgeImpl`, `WidgetKitBridgeImpl`, `WatchBridgeImpl` (+ `WatchCommandQueue`), `PrepActivityBridgeImpl`, `DonateBridgeImpl`.
- **Widget & Live Activity (`LunayaWidget.appex`)**: `LunayaWidgetBundle` (7 Widget + `ToolWidgetOf` + 2 iOS 18 `ControlWidget` + `PrepLiveActivity` + 3 Widget AppIntents) giao tiếp qua App Group `group.app.lunaya.lichviet`.
- **Embedded JS (`Zipline 1.28.0` / `QuickJS`)**: `import-calendar.js` + `ical.es5.min.cjs` + `timezones.json` (597 `VTIMEZONE`).
- **Network Endpoints**:
  - AI Proxy: `https://lunaya-ai-proxy.unfreezehq.workers.dev` (`Bearer <REDACTED>` + `X-Firebase-AppCheck`)
  - Remote Config & Update: `https://vanvolabs.com/lunaya/config`
  - Assets CDN: `https://art.vanvolabs.com/v1/` (Tarot/Bài Tây, tranh thiệp, hình nền)
  - Cloud Auth & Sync: Firebase Auth, Firestore (gRPC), AppCheck (`AppAttest`/`DeviceCheck`)
  - Holiday iCloud ICS: `https://calendars.icloud.com/holidays/{vn_vi,cn_zh,tw_zh,jp_ja,kr_ko,sg_en,us_en}.ics`
- **Bản đồ 12 cụm đặc tả (`openspec/specs/`)**:
  1. [lich-van-nien](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/lich-van-nien/spec.md) — Lõi lịch Âm–Dương (`1900–2199`), Thiên văn, Sao/Tú, Giờ Hoàng Đạo, Ngày lễ, Tìm kiếm
  2. [su-kien-ke-hoach](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/su-kien-ke-hoach/spec.md) — Sự kiện lặp Âm/Dương, Todo/Plan (`plan_templates.json`), Nhắc nhở, AlarmKit, Live Activity
  3. [dong-bo-lich-ngoai](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/dong-bo-lich-ngoai/spec.md) — Nhập `.ics` (QuickJS/ICAL.js) & Đồng bộ EventKit
  4. [ghi-chu-memory-ai](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/ghi-chu-memory-ai/spec.md) — Ghi chú ngày (`day_note`), Sổ ghi nhanh (`StoryAnalysis`) & AI Proxy
  5. [gia-pha](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/gia-pha/spec.md) — Cây gia phả, `FamilyKinshipResolver` (3 miền), Nhắc giỗ hàng loạt, Xuất PNG/PDF/JSON
  6. [phong-thuy-chon-ngay](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/phong-thuy-chon-ngay/spec.md) — Chọn ngày tốt (`chon_ngay.json`), Làm nhà, La bàn Bát Trạch, Lỗ Ban, Cây phong thủy
  7. [tu-vi-huyen-hoc](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/tu-vi-huyen-hoc/spec.md) — Lá số Tử Vi, 12 Cung Hoàng Đạo, Tarot, Bài Tây, Kinh Dịch, Thần Số Học, Tướng Tay, Giải Mộng
  8. [van-hoa-thiep](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/van-hoa-thiep/spec.md) — Văn khấn, Văn tế, Lời Phật dạy, 350 Danh ngôn, Lời chúc, Studio Thiệp (`BakedDraw`)
  9. [theme-engine](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/theme-engine/spec.md) — Theme DSL (`slots.v2.json`, `theme-rules.json`), 49 theme, `GridEditor`, `OccasionTheme`, 16 App Icons
  10. [tai-khoan-e2ee-sync-backup](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/tai-khoan-e2ee-sync-backup/spec.md) — Firebase Auth, E2EE (`HKDF-SHA256` + `AES-GCM` + `PBKDF2` Crockford Base32 + Face ID), Firestore Sync, `.lunayabackup`
  11. [he-sinh-thai-apple](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/he-sinh-thai-apple/spec.md) — App Group, 7+ Widgets, 2 ControlWidgets, Live Activity, Watch, 15 AppIntents, StoreKit Donate
  12. [ha-tang-nen-tang](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/ha-tang-nen-tang/spec.md) — Koin DI, SQLDelight `v36`, DataStore `NoBackup`, `StartGate`, `PerfTier`, Remote Config, Điều hướng & i18n

## Workflow & Rules

```mermaid
flowchart TD
    IN["iOS Entry: AppLaunch / DeepLink / QuickAction / Siri / Watch / File"] --> GATE["StartGate (PerfTier, Onboarding, LaunchIntentLedger)"]
    GATE -->|"First Run"| ONB["OnboardingScreen"]
    GATE -->|"Ready"| NAV["NavHost (4 Top Tabs + 57 Destinations)"]
    NAV --> CORE["Domain Engines (Lunar / Recurring / ChonNgay / Kinship / TuVi / Theme)"]
    CORE -->|"Local Read/Write"| DB["SQLDelight lunaya.db (31 tables) + DataStore"]
    CORE -->|"Parse .ics"| QJS["QuickJS / Zipline (import-calendar.js)"]
    CORE -->|"AI / Assets / Sync"| NET["Ktor / Firebase Auth & Firestore (E2EE AES-GCM) / AppCheck"]
    DB -->|"Publish Snapshot"| AG["App Group (widget-data.json, watch-data.json, resolved-theme.json)"]
    AG --> EXT["LunayaWidget.appex + WatchConnectivity + AlarmKit + PrepLiveActivity"]
```

1. **Luồng khởi động & định tuyến**: `AppDelegate`/`SceneDelegate` ghi nhận intent vào `LaunchIntentLedger` → `StartGate` kiểm tra onboarding, xung đột tài khoản (`AccountDeletionGuard`, `ProfileConflictDialog`), rồi điều hướng qua `TabForRoute` tới đích.
2. **Luồng dữ liệu cốt lõi (Offline-First)**: Mọi nghiệp vụ lịch, sự kiện, gia phả, ghi chú, văn khấn, lịch sử tarot đều đọc/ghi trực tiếp vào `lunaya.db` (SQLite) và DataStore `NoBackup`; chỉ gọi mạng khi người dùng kích hoạt AI, tải bộ bài/tranh/nền on-demand, nhập `.ics` URL hoặc đồng bộ cloud.
3. **Luồng bảo mật & đồng bộ E2EE**: Trước khi đẩy dữ liệu lên Firestore, `EncryptionService` dẫn xuất `DEK` từ `KEK` (`lunaya/kek/v1`) và mã hóa các bản ghi với prefix `|e1|`, đồng bộ theo cơ chế LWW (`updated_at`, xóa mềm `deleted = 1`).
4. **Luồng xuất bản hệ sinh thái Apple**: Sau mỗi thay đổi DB hoặc giao diện, `WidgetPayloadPublisher` xuất bản JSON snapshot sang App Group và kích hoạt `WidgetKitBridgeImpl` / `WatchBridgeImpl` / `PrepActivityBridgeImpl` cập nhật tức thì mà không cần extension chạy lại toàn bộ logic Kotlin.

## Data & State

- **Cơ sở dữ liệu cục bộ (`lunaya.db` — SQLDelight `2.3.2`, schema `v36`)**: 31 bảng chia thành 6 nhóm:
  - *Sự kiện & Kế hoạch (15)*: `event`, `event_category`, `event_meta`, `event_month_day`, `event_countdown`, `event_auto_reminders`, `event_nudge`, `event_reminder_alarm`, `event_checklist_item`, `checklist_item_meta`, `todo`, `plan_template`, `plan_template_event`, `acquaintance`, `item_people`.
  - *Lịch ngoài (3)*: `calendar_source`, `calendar_cache_window`, `imported_occurrence`.
  - *Gia phả (5)*: `family_tree`, `family_member`, `family_member_field`, `family_relation`, `family_self`.
  - *Nội dung người dùng & Huyền học (3)*: `day_note`, `prayer`, `tarot_draw`.
  - *Đồng bộ & Migration lịch sử (5)*: `sync_state` + 4 bảng nâng cấp (`day_note_moi`, `day_note_v27`, `event_v28`, `todo_v36`).
- **Tài nguyên tĩnh đóng gói (`compose-resources`)**: 19 tệp JSON nghiệp vụ, 49 theme JSON (`spec/builtin/*.json`), 4 tệp đặc tả/luật (`slots.json`, `slots.v2.json`, `theme-rules.json`, `builtin-index.json`), `import-calendar.js` + `ical.es5.min.cjs`, ~1.100+ hình ảnh/icon `.webp`/`.png`, 16 font `.ttf`, và chuỗi `.cvr` (`vi`/`en`).
- **Lưu trữ hệ thống & chia sẻ**: DataStore (`AppSettings`, `memory-analysis.preferences_pb`), iOS Keychain + KeyDoc (`KEK`/mã khôi phục), và App Group `group.app.lunaya.lichviet` (`widget-data.json`, `watch-data.json`, `resolved-theme.json`).

## Open Questions

- Đã xác thực qua mã máy `arm64` (`xcrun objdump`) toàn bộ đường dẫn Firestore (`users/{uid}/keys/dek` và `users/{uid}/{collection}/{pathId}`), tham số `HKDF-SHA256` / `AES-GCM` (`12B nonce + 16B tag`, AAD), định dạng 29-byte header `.lunayabackup` (`PBKDF2-HMAC-SHA256` mặc định `600.000` vòng, miền `1..5.000.000`, trần `16 MiB`), schema `fmt` v1 của `day_note.format`, `PrepActivityAttributes.ContentState`, ngưỡng tuổi `hưởng thọ >= 60`, hằng số JDN Hồ Ngọc Đức, `StartGateStep` và ngưỡng `PerfTier >= 3,5 GiB`.
- Các điểm phụ còn lại (chỉ cần đọc sâu thêm nếu bắt buộc khớp 100% điểm số chi tiết với bản gốc):
  1. Quy tắc fallback sự kiện lặp âm lịch vào tháng nhuận / ngày 30 tháng thiếu (`EventOccurrences`) và trọng số chấm điểm `NgayHopTuoiUseCase`.
  2. Mốc chuyển năm tính tuổi phong thủy (Mùng 1 Tết hay Lập Xuân) trong `LamNha` / `BatTrach` và bảng an phụ tinh chi tiết trong `TuViChart`.
  3. Các cấu hình chỉ nằm phía server: Firestore Security Rules và system prompt / hạn mức `X-Quota-Limit` trên Cloudflare Worker AI Proxy.
