# Đặc Tả Luồng Nghiệp Vụ, Trạng Thái, API/IPC & Phân Rã Task — Lunaya Lịch Việt (`v1.0.16`)

Tài liệu này tổng hợp kết quả phân tích tĩnh từ [app-logic.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/app-logic.md) và 12 báo cáo cụm trong `docs/clusters/` theo 3 bước:
1. **Extract Workflow**: Màn hình/Entry, luồng dữ liệu, điểm rẽ nhánh, trạng thái và điểm gọi API/IPC.
2. **Normalize to Spec**: Chuẩn hóa thành đặc tả nghiệp vụ (`Input → Điều kiện → Bước xử lý → Output → Edge cases`).
3. **Break Down Tasks**: Phân rã task chi tiết phục vụ mô phỏng lại, viết tài liệu/dịch ngược sâu, hoặc chuyển đổi đa nền tảng.

---

## Phần 1: Extract Workflow — Luồng Dữ Liệu, Điểm Rẽ Nhánh, Trạng Thái & API/IPC

### 1.1. Tổng quan Entry Points & Điều hướng
- **4 Entry từ iOS Host (`iosApp`)**:
  1. `AppDelegate` / `SceneDelegate` → Khởi tạo `MainViewController` (Compose), đăng ký `BGTask` (`app.lunaya.lichviet.refresh`), xử lý Universal Link / URL Scheme (`lunaya://...`, `https://lunaya.vanvolabs.com/e#...`), Document Open (`.ics`, `.lunayabackup`), và 3 Home Quick Actions (`CONVERT`, `NEW_EVENT`, `RESET_THEME`).
  2. **12 Main AppIntents** (`AddTodoIntent`, `TodayPlanIntent`, `NgayAmIntent`, `GioHoangDaoIntent`, `GioHoangDaoNgayIntent`, `TietKhiIntent`, `NgayLeIntent`, `DaysUntilIntent`, `DanhNgonIntent`, `OpenQuickNoteIntent`, `WriteMemoryIntent`, `MoLichIntent`) → chạy ngầm qua `SiriBridge`/`PlanIntentBridge` hoặc mở app với `LaunchAction`.
  3. **3 Widget AppIntents + Extension (`LunayaWidget.appex`)** (`ChuyenThangIntent`, `MoLichIntent`, `OpenQuickNoteIntent`) → đọc snapshot từ App Group `group.app.lunaya.lichviet`.
  4. **WatchConnectivity (`WatchBridgeImpl` + `WatchCommandQueue`)** → nhận `WatchTodoCommand` từ Apple Watch và áp dụng vào `TodoRepository`.
- **61 Màn hình Compose** (chi tiết tại [app-logic.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/app-logic.md#L139-L226)):
  - **4 Top Tabs (`TopDestination`)**: `Today`, `Month`, `Events`, `Settings`.
  - **57 Sub-destinations (`*Destination`)** + Overlay/Gate (`OnboardingScreen`, `EncryptionScreens`, `FamilyRelationsScreen`).

### 1.2. Sơ đồ Luồng Dữ Liệu & Điểm Rẽ Nhánh Chính

```mermaid
flowchart LR
    EXT["OS Triggers (DeepLink / QuickAction / .ics / .lunayabackup / Siri / Watch)"] --> GATE["StartGate (Onboarding / LaunchIntentLedger)"]
    GATE -->|"First launch"| ONB["OnboardingScreen"]
    GATE -->|"Ready + Pending Intent"| NAV["NavHost (TabForRoute + *Destination)"]
    NAV --> UI["Compose UI (61 Screens)"]
    UI --> UC["Domain UseCases & Engines (Lunar, Recurring, ChonNgay, Kinship, TuVi, Theme)"]
    UC --> DB["SQLDelight (lunaya.db, ~28 tables) + DataStore (NoBackup)"]
    UC -->|"Need AI / Sync / Assets"| NET["Network Layer (Ktor / Firebase / AppCheck)"]
    DB -->|"WidgetPayloadPublisher"| AG["App Group: group.app.lunaya.lichviet (widget-data.json, watch-data.json, resolved-theme.json)"]
    AG --> WG["LunayaWidget.appex + WatchBridge"]
```

### 1.3. Tổng hợp Các Máy Trạng Thái (State Machines) & Điểm Rẽ Nhánh Quan Trọng

| Thành phần | Các trạng thái (`Sealed` / `Enum`) | Điểm rẽ nhánh chính |
|---|---|---|
| **Khởi động (`StartGate`)** | `OPEN_NOW`, `WAIT_FOR_TODAY`, `WAIT_FOR_TOOL`, `JUMP_TO_TAB`, `APP_ENTRY` | Đã hoàn thành onboarding chưa? Có pending `LaunchAction` không? Có xung đột hồ sơ cloud không (`ProfileConflictDialog`)? |
| **Đổi ngày (`ConvertResult`)** | `Ok`, `Invalid`, `OutOfRange`, `NoSuchLeapMonth`, `DayTooLarge` | Năm có nằm trong `1900..2199`? Tháng âm có phải tháng nhuận hợp lệ? Ngày có vượt số ngày thực của tháng âm (29/30)? |
| **AI (`AiResult`)** | `Ok`, `QuotaExceeded`, `Refused`, `Unavailable` | User đã cấp `aiConsent` chưa? Có mạng & AppCheck hợp lệ? `X-Quota-Used < X-Quota-Limit`? Dữ liệu `StoryAnalysis` có đổi `signature` so với cache DataStore? |
| **Đồng bộ Cloud (`CloudSyncResult`)** | `Synced`, `SignedOut`, `Failed` + `AccountDeletionGuard` (`account-switch-pending`, `account-deletion-requested`) | Đã đăng nhập Firebase chưa? Có bật E2EE & có `KEK`/`DEK` trong Keychain/KeyDoc chưa? Xung đột `updated_at` (LWW) hoặc đổi tài khoản? |
| **Đồng bộ Lịch (`SyncResult` & `ImportResult`)** | `Written`, `Skipped`, `NoWritableCalendar` · `Installed`, `Invalid`, `Failed` | Quyền `EventKit` đã cấp? Dung lượng `.ics` ≤ `2 MiB`? Số bước lặp ≤ `200000`? |
| **Sao lưu (`BackupFileOpened` / `BackupRead`)** | `Ok`, `WrongPassword`, `Damaged`, `NewerVersion`, `TooLarge` | Magic `LUNAYABK` hợp lệ? Mật khẩu giải mã đúng? Phiên bản schema có mới hơn app? Chế độ nhập **Gộp** hay **Thay toàn bộ**? |
| **Tải tài nguyên (`DownloadState`)** | `NotDownloaded`, `Downloading`, `Downloaded`, `Failed` | Đã có mạng & bộ nhớ trống (`FreeStorage_ios`)? Khớp SHA-256 asset? |
| **Ủng hộ (`DonateState`)** | `Loading`, `Ready`, `Unavailable`, `Unreachable` | StoreKit trả về sản phẩm `donate.coffee` / `donate.lunch` / `donate.generous` hợp lệ? |

### 1.4. Danh Mục Điểm Gọi API & IPC

#### A. Network Endpoints
| Endpoint | Mục đích | Cơ chế xác thực / Ghi chú |
|---|---|---|
| `https://lunaya-ai-proxy.unfreezehq.workers.dev` | Proxy AI (`expand`, `link2`, `analyze2`, `greeting`, `checklist`, `eventDraft`, `/report`) | `Authorization: Bearer <REDACTED>` (`LunayaAiToken`) + header `X-Firebase-AppCheck` |
| `https://vanvolabs.com/lunaya/config` | Remote Config (`minBuild`, `recommendedBuild`, `REQUIRED`/`SUGGESTED`) & chỉ mục tài nguyên | HTTPS GET (`AppRemoteConfig`, `KiemBanMoi`) |
| `https://art.vanvolabs.com/v1/` (+ `/bg/`) | Tải on-demand bộ bài Tarot/Bài Tây, tranh thiệp (312 bộ), hình nền lễ/ngày | Đường dẫn định danh theo **SHA-256 `.webp`** |
| `https://lunaya.vanvolabs.com/e#<payload>` | Chia sẻ sự kiện dạng web link | Encode/decode phía client (`EventShareCodec`) |
| `https://calendars.icloud.com/holidays/{vn_vi,cn_zh,tw_zh,jp_ja,kr_ko,sg_en,us_en}.ics` | Gợi ý đăng ký lịch ngày lễ iCloud | Tải qua Ktor, giới hạn 2 MiB, parse bởi QuickJS |
| Firebase Auth & Firestore (`GoogleService-Info.plist`) | Đăng nhập Google/Apple, đồng bộ 16 loại thực thể E2EE, kiểm tra AppAttest/DeviceCheck | `LunayaAppCheckProviderFactory`, gRPC (`FirebaseFirestoreInternal`) |

#### B. iOS IPC & Native Bridges (13 Swift Bridges + App Group)
- **App Group Container (`group.app.lunaya.lichviet`)**: Trao đổi file JSON giữa Main App ↔ `LunayaWidget.appex`: `widget-data.json` (`WidgetPayload`), `watch-data.json` (`WatchPayload`), `resolved-theme.json`.
- **13 Swift Bridges (`iosApp` ↔ `Shared`)**:
  - *Auth & Cloud*: `AuthBridgeImpl`, `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl`, `AppCheckSourceImpl`.
  - *Security & Storage*: `CryptoBridgeImpl` (CryptoKit AES-GCM/HKDF-SHA256 + PBKDF2), `KeychainBridgeImpl`, `KeyDocBridgeImpl` (iCloud/KeyDoc + Face ID `LAContext`).
  - *System & Extensions*: `AlarmKitBridgeImpl`, `WidgetKitBridgeImpl`, `WatchBridgeImpl` (+ `WatchCommandQueue`), `PrepActivityBridgeImpl` (ActivityKit), `DonateBridgeImpl` (StoreKit).
- **Embedded JS IPC (`Zipline 1.28.0` / `QuickJS`)**: Kotlin gọi `import-calendar.js` (`ICAL.js 2.2.1` + `timezones.json` 597 `VTIMEZONE`) để phân tích `.ics` thành danh sách `ImportedOccurrence`.

---

## Phần 2: Normalize to Spec — Đặc Tả Nghiệp Vụ Chuẩn Hóa

### Spec 01: Khởi động & Định tuyến Deep Link (`StartGate` + `LaunchActionBridge`)
- **Input**: Trạng thái `onboardingDone` (DataStore), `LaunchUrl` (`lunaya://...` hoặc `https://lunaya.vanvolabs.com/e#...`), `ShortcutItem` (`CONVERT`/`NEW_EVENT`/`RESET_THEME`), hoặc file mở từ OS (`.ics` / `.lunayabackup`).
- **Điều kiện**: Chạy tuần tự các bước trong `StartGate` trước khi mở khóa UI chính; nếu có `account-switch-pending` thì chặn đồng bộ để hiển thị `ProfileConflictDialog`.
- **Bước xử lý**:
  1. Đo mốc `StartupTrace` (`APP_ENTRY`) và xác định `PerfTier` của thiết bị.
  2. Nếu chưa onboarding → điều hướng `OnboardingScreen`.
  3. Nếu có pending `LaunchAction` → ghi nhận vào `LaunchIntentLedger` → ánh xạ sang `*Destination` tương ứng qua `TabForRoute`.
  4. Kích hoạt `ForegroundSyncGate` (nếu đã đăng nhập & không vướng `AccountDeletionGuard`).
- **Output**: Trạng thái màn hình đích sẵn sàng tương tác.
- **Edge cases**: Deep link sự kiện chia sẻ khi chưa cấu hình app vẫn giữ trong `LaunchIntentLedger` để mở `EventImportDestination` sau khi qua `StartGate`.

### Spec 02: Chuyển đổi & Tra cứu Lịch Vạn Niên (`core.lunar`)
- **Input**: Ngày Dương lịch `(y, m, d)` hoặc Ngày Âm lịch `(lunarY, lunarM, lunarD, isLeap)` tại múi giờ `Asia/Ho_Chi_Minh` (`UTC+7`).
- **Điều kiện**: Năm hợp lệ trong khoảng **`1900 <= year <= 2199`**.
- **Bước xử lý**:
  1. Kiểm tra biên năm → nếu ngoài `[1900, 2199]` trả `ConvertResult.OutOfRange`.
  2. Nếu đổi Âm → Dương: kiểm tra `isLeap` có khớp tháng nhuận thực tế của năm âm không (`NoSuchLeapMonth`), kiểm tra ngày có vượt số ngày thực của tháng âm 29/30 (`DayTooLarge`).
  3. Tính Julian Day Number, Can Chi (Năm/Tháng/Ngày/Giờ), Tiết khí (`SolarTermMoment`), Pha trăng (`MoonPhase`).
  4. Tra cứu Giờ Hoàng Đạo (khởi Thanh Long theo Chi ngày), Ngày Hoàng/Hắc Đạo (theo Chi tháng), Lục Nhâm (6 cung), Nhị Thập Bát Tú (`nhi_thap_bat_tu.json`), Sao tốt/xấu (`sao_tot.json`, `sao_xau.json`), Ngày lễ (`holidays.json`).
- **Output**: `LunarDate` + `LunarAlmanac` + danh sách `GoodHourSlot` + `HolidayOnDate`.
- **Edge cases**: Múi giờ lịch sử `"Asia/Saigon"` được chuẩn hóa tương đương `"Asia/Ho_Chi_Minh"`; ngày 30 tháng thiếu bị từ chối thay vì tự tràn sang mùng 1.

### Spec 03: Sự Kiện Lặp Âm/Dương, Kế Hoạch & Nhắc Nhở (`ui.events`, `ui.plan`, `ui.alarm`)
- **Input**: Đối tượng `Event` (title, `start_utc`, `is_lunar`, `lunar_day/month/leap`, `repeat_rule`, `repeat_days`, `repeat_until_days`, `excluded_occurrences`), `ChecklistItems`, `AutoReminders`, hoặc chọn từ 11 `plan_templates.json`.
- **Điều kiện**: Nếu `is_lunar = 1`, ngày gốc giữ theo Âm lịch để tính lại ngày Dương mỗi chu kỳ.
- **Bước xử lý**:
  1. **Mở rộng chuỗi lặp (`EventOccurrences`)**: Sinh các occurrence trong cửa sổ hiển thị; loại bỏ các ngày nằm trong `excluded_occurrences`.
  2. **Sửa/Xóa chuỗi (`RecurringEditService`)**:
     - `THIS`: thêm ngày đó vào `excluded_occurrences` của series gốc và tạo `event` mới với `series_id` + `original_occurrence`.
     - `FOLLOWING`: cắt `repeat_until_days` của series cũ trước ngày chọn, tạo series mới từ ngày chọn.
     - `ALL`: cập nhật trực tiếp series gốc.
  3. **Áp mẫu kế hoạch (`PlanTemplate`)**: Sinh các `todo`/checklist theo `daysBefore`; với 5 mẫu phong thủy (Cưới hỏi, Khai trương, Động thổ, Cất nóc, Nhập trạch) tự gắn `dayPickTasks`.
  4. **Lập lịch nhắc (`ReminderPlanner`)**: Phân loại kênh `NOTIFICATION` vs `ALARM` (`AlarmKitBridgeImpl` kêu cả khi im lặng) và cập nhật `PrepActivityService` (Live Activity).
- **Output**: Dữ liệu lưu SQLDelight (`event*`, `todo`) kèm `updated_at` phục vụ đồng bộ LWW; cập nhật thông báo/báo thức OS & `widget-data.json`.
- **Edge cases**: Sự kiện giỗ/lễ vào tháng nhuận hoặc ngày 30 tháng thiếu âm lịch cần quy tắc fallback (chưa rõ hàm tính chính xác, cần dịch ngược `EventOccurrences`).

### Spec 04: Nhập & Đồng Bộ Lịch Ngoài (`.ics` & EventKit)
- **Input**: URL đăng ký lịch `.ics`, file `.ics` cục bộ, hoặc danh sách Apple Calendar (`EventKit`).
- **Điều kiện**: File tải về `<= 2 MiB`; số bước mở rộng quy tắc lặp JS `steps <= 200000`.
- **Bước xử lý**:
  1. Tải `.ics` qua Ktor (nếu từ URL) và kiểm tra kích thước.
  2. Truyền nội dung `.ics` + `timezones.json` (597 `VTIMEZONE`) vào `QuickJS` chạy `import-calendar.js` (`ICAL.js`).
  3. Bỏ qua các trường biến động (`dtstamp`, `last-modified`, `created`, `sequence`) để tránh đánh dấu thay đổi giả khi re-sync.
  4. Lưu vào `calendar_source`, `calendar_cache_window`, `imported_occurrence`; ghi nhận trạng thái nguồn vào `SuggestedSourceHealth`.
  5. Đồng bộ hai chiều sang Apple Calendar qua `SystemCalendar_ios` (`Written` / `Skipped` / `NoWritableCalendar`).
- **Output**: `ImportResult` / `SyncResult` và danh sách sự kiện nhập hiển thị trên lịch.
- **Edge cases**: Vượt `2 MiB` trả lỗi `calendar_source_too_large`; vượt `200000` bước lặp bị ngắt an toàn trong JS.

### Spec 05: Ghi Chú, Sổ Ghi Nhanh & Trợ Lý AI (`domain.ai`, `day_note`)
- **Input**: Nội dung text/rich-note (`day_note`), câu chuyện Memory (`StoredStory`), hoặc prompt tạo sự kiện tự nhiên (`EventDraftAi`).
- **Điều kiện**: Đã bật `aiConsent`; thiết bị có mạng; `AppCheck` hợp lệ; chưa vượt hạn mức `X-Quota-Used < X-Quota-Limit`.
- **Bước xử lý**:
  1. Với `day_note`: lưu tách `content` (plain text) và `format` (JSON `fmt` v1) để tìm kiếm và render độc lập.
  2. Với `StoryAnalysis`: tính `signature` của dữ liệu đầu vào; nếu khớp cache trong `memory-analysis.preferences_pb` thì trả kết quả cache ngay, không gọi API.
  3. Nếu cần gọi AI: gửi HTTP POST tới `lunaya-ai-proxy.unfreezehq.workers.dev` kèm `Bearer <REDACTED>` và `X-Firebase-AppCheck`.
  4. Đọc header `X-Quota-Used`, `X-Quota-Limit` và ánh xạ phản hồi sang `AiResult` (`Ok`, `QuotaExceeded`, `Refused`, `Unavailable`).
- **Output**: Bản nháp sự kiện, checklist gợi ý, lời chúc, hoặc phân tích câu chuyện.
- **Edge cases**: Khi offline hoặc hết quota, app giữ nguyên luồng tạo/ghi chú thủ công không chặn người dùng.

### Spec 06: Gia Phả, Suy Luận Xưng Hô & Nhắc Giỗ (`ui.family`)
- **Input**: Đồ thị thành viên (`family_member`), quan hệ (`PARENT`, `PARTNER`), gốc bản thân (`family_self`), vùng miền (`NORTH` / `CENTRAL` / `SOUTH`).
- **Điều kiện**: Không cho phép tạo chu trình tổ tiên; không nối cạnh chéo giữa hai `family_tree` khác nhau.
- **Bước xử lý**:
  1. `FamilyKinshipResolver` tìm đường đi ngắn nhất trên đồ thị từ `family_self` tới thành viên đích (`AncestorPath`), xác định nhánh nội/ngoại (`PATERNAL`/`MATERNAL`), quan hệ hôn nhân (`FamilyAffinity`), và ánh xạ ra 1 trong 17 `FamilyKinshipKind` theo vùng miền.
  2. `BulkReminders`: quét thành viên trong khoảng năm `1900–2199` để tạo/cập nhật nhắc sinh nhật (Dương lịch) cho người còn sống và nhắc ngày giỗ (Âm lịch) cho người đã mất; tự xóa nhắc sinh nhật nếu đánh dấu đã mất.
  3. `LayoutFamilyGraph`: tính tọa độ cây; khi xuất ảnh lớn hơn ngưỡng `FamilyPngTooLarge`, tự chuyển sang xuất PDF A4 nhiều trang.
- **Output**: Sơ đồ cây gia phả, danh xưng tự động, hàng loạt sự kiện nhắc giỗ/sinh nhật, file JSON/PNG/PDF.
- **Edge cases**: Thành viên chưa gắn `family_self` không thể suy luận xưng hô tương đối.

### Spec 07: Phong Thủy Chọn Ngày & Xem Tuổi (`ui.chonngay`, `ui.lamnha`, `ui.compass`, `ui.loban`)
- **Input**: Loại công việc (12 việc trong `chon_ngay.json`), năm sinh gia chủ / nhóm người, hướng nhà (độ), kích thước đo (`mm`/`cm`/`m`).
- **Điều kiện**: Quét mặc định **60 ngày** tới cho Chọn ngày; mặc định giới tính Nam cho Bát Trạch nếu chưa thiết lập giới tính.
- **Bước xử lý**:
  1. `ChonNgay`: Đánh giá 5 nhóm điều kiện (`sao_app` theo tháng âm, `than_sat` theo Nguyệt Kiến tiết khí, `truc`, `chi`, `can`); lọc ngày hợp tuổi qua `NgayHopTuoiUseCase`.
  2. `LamNha`: Tính Kim Lâu (`tuổi mụ % 9 ∈ {1, 3, 6, 8}`), Hoang Ốc (vòng 6 cung từ 10 tuổi), Tam Tai (chu kỳ 12 năm); nếu phạm thì tự quét tìm năm gần nhất không phạm.
  3. `GeomancyScreen`: Tính 8 vành la bàn (24 sơn 15°/sơn, Thiên/Nhân bàn ±7.5°, Thấu địa 60 long 6°/long từ Nhâm 337.5°, Bát Trạch Du niên).
  4. `LoBan`: Ánh xạ kích thước theo 3 thước `52.2 cm` (Thông thủy), `42.9 cm` (Dương trạch), `38.8 cm` (Âm phần) và gợi ý khoảng cung tốt.
- **Output**: Danh sách ngày tốt kèm điểm/lý do, đánh giá tuổi làm nhà, mặt la bàn & thước Lỗ Ban trực quan.

### Spec 08: Tử Vi, Huyền Học, Thiệp & Theme Engine (`ui.laso`, `ui.tarot`, `ui.card`, `core.theme`)
- **Input**: Ngày giờ sinh + giới tính (`TuViChart`), kiểu trải bài (`kieu_trai` 1/3 cho Tarot, 101/103 cho Bài Tây), cấu trúc theme JSON (`slots.v2.json`, `theme-rules.json`).
- **Điều kiện**: `ThemeValidator` kiểm tra độ tương phản (`Contrast`), giới hạn (`Limits`), kẹp giá trị (`Clamp`) và màu `OkLab` trước khi áp dụng theme; tài nguyên ảnh từ xa phải khớp SHA-256.
- **Bước xử lý**:
  1. `TuViChart`: Xác định Cục (`2..6`), Nạp Âm, an 12 cung, 14 chính tinh, Tứ Hóa, vòng Tràng Sinh/Bác Sỹ/Thái Tuế và đại/tiểu vận.
  2. `Tarot` & `BaiTay`: Lưu kết quả vào cùng bảng `tarot_draw` với khóa `<julian_day>:<kieu_trai>:<vi_tri>` (ghi đè nếu rút lại cùng ngày/kiểu); tải bộ bài từ `art.vanvolabs.com/v1/` khi chọn bộ mở rộng.
  3. `ThemeResolver` + `BakedDraw`: Kết hợp `slots.v2.json` + theme hiện tại (hoặc `OccasionTheme` tự đổi theo ngày lễ) → render giao diện/thiệp ra `SoftwareBitmap_ios` để chia sẻ.
- **Output**: Lá số Tử Vi, kết quả trải bài, ảnh thiệp PNG/JPEG, giao diện tờ lịch tùy biến.

### Spec 09: Mã Hóa E2EE, Đồng Bộ Cloud & Sao Lưu (`domain.crypto`, `domain.sync`, `domain.backup`)
- **Input**: Phiên đăng nhập Firebase, dữ liệu 16 thực thể cục bộ, mật khẩu sao lưu (≥ 8 ký tự).
- **Điều kiện**:
  - `CryptoSelfTest` phải vượt qua test vector RFC 5869 (`hkdf-1`, `hkdf-3`) & NIST (`gcm-13`, `gcm-14`) trên thiết bị.
  - Xem/đặt lại mã khôi phục bắt buộc xác thực Face ID/Touch ID (`LAContext`).
- **Bước xử lý**:
  1. **E2EE**: Dẫn xuất `KEK` từ hạt giống 16-byte của mã khôi phục **Crockford Base32** bằng `HKDF-SHA256(ikm=seed[16], salt="lunaya/dek/v1/"+uid, info="lunaya/kek/v1", len=32)` để bọc/mở `KeyDoc` tại `users/{uid}/keys/dek` (AAD `"lunaya/keys/dek|v1|"+uid+"|"+kid`); mã hóa bản ghi tại `users/{uid}/{collection}/{pathId}` bằng `AES-GCM` (`nonce[12] || cipher || tag[16]`, tiền tố `|e1|`, AAD `uid+"/"+collection+"|e1|"+pathId`).
  2. **Cloud Sync (`DocSyncService`)**: Đồng bộ 2 chiều lên Firestore (có CAS write cho các collection quan trọng) theo chiến lược **Last-Write-Wins (`updated_at`)** và xóa mềm (`deleted = 1`), lưu con trỏ tại `sync_state`. Nếu đổi tài khoản có dữ liệu cũ → hiện `ProfileConflictDialog` / `AccountSwitchDialog`.
  3. **Backup (`BackupService`)**: Xuất/nhập file `.lunayabackup` (header 29B: `"LUNAYABK"` + `0x01` + BE32 `iterations` mặc định `600.000` `[1..5.000.000]` + `salt[16]`, bọc `StoredZip` bằng `AES-GCM` với AAD = `header[0..28]`, trần `16 MiB`), trả về `BackupFileOpened` (`Ok`, `WrongPassword`, `Damaged`, `NewerVersion`, `TooLarge`).
- **Output**: Dữ liệu đồng bộ an toàn trên Firestore; file `.lunayabackup` di động.

### Spec 10: Xuất Bản Hệ Sinh Thái Apple (`data.shared`, `LunayaWidget.appex`)
- **Input**: Thay đổi từ DB (`event`, `todo`, `alarm`, `holiday`), thay đổi theme, hoặc lệnh từ Apple Watch (`WatchTodoCommand`).
- **Điều kiện**: Đã cấu hình App Group `group.app.lunaya.lichviet`; Watch khả dụng qua `WatchConnectivity`.
- **Bước xử lý**:
  1. `WidgetPayloadPublisher` tổng hợp lịch hôm nay, lưới tháng, pha trăng, việc hôm nay, đếm ngược, báo thức → ghi `widget-data.json` & `resolved-theme.json` vào App Group → gọi `WidgetKitBridgeImpl` reload timeline.
  2. `WatchBridgeImpl` đẩy `watch-data.json` (`WatchPayload`) sang Watch và nhận `WatchTodoCommand(id, ..., seq)` xếp vào `WatchCommandQueue` để `WatchTodoApply` cập nhật lại SQLite.
  3. `PrepActivityService` đẩy cập nhật trạng thái chuẩn bị sự kiện lên `PrepLiveActivity`.
- **Output**: 7 Widget + 2 ControlWidget + Live Activity + Apple Watch luôn đồng bộ dữ liệu ngoại tuyến.

---

## Phần 3: Break Down Tasks — Lộ Trình Phân Rã Công Việc

Tùy theo mục tiêu sử dụng kết quả phân tích này (**A. Mô phỏng/Tái tạo ứng dụng**, **B. Hoàn thiện tài liệu/Dịch ngược sâu**, hoặc **C. Chuyển đổi sang nền tảng khác như Android/Web/Flutter**), công việc được chia thành các task nhỏ độc lập:

### Nhóm A: Tái Tạo / Mô Phỏng Lại Hệ Thống (Re-implementation Roadmap)

| Phase | ID | Task nhỏ | Đầu vào tham chiếu | Định nghĩa hoàn thành (DoD) |
|---|---|---|---|---|
| **P0 — Nền tảng & Dữ liệu** | `A1.1` | Dựng SQLite/SQLDelight schema (~28 bảng + view `event_meta_full`) & migration | `02`, `05`, `10`, `12` | Pass query CRUD & migration test trên dữ liệu mẫu |
| | `A1.2` | Cài đặt `core.lunar` (`LunarMath`, `SolarTermMoment`, `MoonPhase`, `1900–2199`) | `01-lich-van-nien.md` | 100% khớp kết quả chuyển đổi & 24 tiết khí với bảng chuẩn |
| | `A1.3` | Tích hợp bộ JSON tĩnh (`holidays`, `sao_tot/xau`, `nhi_thap_bat_tu`, `chon_ngay`, `quotes`, `numerology`) | `01`, `06`, `07`, `08` | Nạp và parse toàn bộ JSON offline < 100ms |
| **P1 — Nghiệp vụ cốt lõi** | `A2.1` | Engine Sự kiện lặp Âm/Dương (`EventOccurrences`, `RecurringEditService` This/Following/All) | `02-su-kien-ke-hoach.md` | Xử lý đúng lặp âm, trừ ngày `excluded_occurrences`, tách series |
| | `A2.2` | Engine Kế hoạch & Nhắc nhở (`PlanTemplates`, `ReminderPlanner`, `Alarm`/`Notification`) | `02-su-kien-ke-hoach.md` | Tạo checklist từ 11 mẫu & lập lịch nhắc chính xác |
| | `A2.3` | Engine Nhập `.ics` (tái sử dụng `import-calendar.js` + `ICAL.js` + `timezones.json`) | `03-dong-bo-lich-ngoai.md` | Parse được `.ics` có `RRULE` & `VTIMEZONE` với ngưỡng 2 MiB / 200k steps |
| **P2 — Tính năng chuyên sâu** | `A3.1` | Module Gia phả (`family_*` graph, chống chu trình, `FamilyKinshipResolver` 3 miền, `BulkReminders`) | `05-gia-pha.md` | Suy luận đúng 17 loại quan hệ & sinh nhắc giỗ tự động |
| | `A3.2` | Module Phong thủy & Tử Vi (`ChonNgay`, `LamNha`, `LoBan`, `BatTrach`, `TuViChart`, `Tarot`/`ThanSoHoc`) | `06`, `07` | Trả kết quả đúng luật Kim Lâu/Hoang Ốc/Tam Tai, 3 thước Lỗ Ban, 12 cung Tử Vi |
| | `A3.3` | Theme DSL Engine (`slots.v2.json`, `theme-rules.json`, `ThemeValidator`, `OccasionTheme`) | `09-theme-engine.md` | Render được ít nhất 49 theme JSON sẵn có & kiểm định tương phản |
| **P3 — Cloud, AI & Bảo mật** | `A4.1` | Lớp E2EE (`HKDF-SHA256` + `AES-GCM` + `PBKDF2` Crockford Base32) & file `.lunayabackup` | `10-tai-khoan-e2ee-sync-backup.md` | Pass test vector RFC 5869/NIST & xuất/nhập backup có mật khẩu |
| | `A4.2` | Sync Engine Firestore (LWW `updated_at`, soft-delete, `ProfileConflict` & `AccountDeletionGuard`) | `10-tai-khoan-e2ee-sync-backup.md` | Đồng bộ 2 chiều không mất dữ liệu khi xung đột tài khoản |
| | `A4.3` | Tích hợp AI Client (quota tracking, `StoryAnalysis` cache theo `signature`, fallback offline) | `04-ghi-chu-memory-ai.md` | Xử lý đủ 4 nhánh `Ok/QuotaExceeded/Refused/Unavailable` |

### Nhóm B: Dịch Ngược Sâu & Hoàn Thiện Tài Liệu (Cho các "Câu hỏi mở" cần Ghidra/Hopper)

| ID | Task dịch ngược mục tiêu | Trạng thái / Lý do |
|---|---|---|
| `B1` | Dịch ngược `EventOccurrences` & `NgayHopTuoiUseCase` | Còn mở — xác nhận quy tắc fallback ngày giỗ vào tháng nhuận / ngày 30 thiếu và trọng số chấm điểm hợp tuổi |
| `B2` | Dịch ngược `LamNha` & `BatTrach` | Còn mở — xác nhận mốc chuyển năm tính tuổi (Mùng 1 Tết Âm lịch hay Tiết Lập Xuân) |
| `B3` | Disassemble `EncryptionService`, `BackupService` & `FirestoreBridgeImpl` | **Đã hoàn tất** (`600.000` vòng PBKDF2, trần `16 MiB`, 29B header, `users/{uid}/keys/dek` & `users/{uid}/{collection}/{pathId}`) |
| `B4` | Dịch ngược `TuViChart` & `FamilyAge` | **Một phần hoàn tất** (đã xác nhận `hưởng thọ >= 60`, trần `120` tuổi; còn bảng an phụ tinh `TuViChart`) |

### Nhóm C: Chuyển Đổi Sang Nền Tảng Khác (Porting Guide: Android / Web / Flutter)

1. **Tái sử dụng trực tiếp (Port 0%)**:
   - Toàn bộ 19 file JSON nghiệp vụ (`chon_ngay.json`, `holidays.json`, `sao_tot/xau.json`, `nhi_thap_bat_tu.json`, `numerology_*.json`, `plan_templates.json`, `quotes.json`...).
   - Toàn bộ 49 theme JSON (`spec/builtin/*.json`), `slots.v2.json`, `theme-rules.json`.
   - Bộ engine `.ics` (`import-calendar.js` + `ical.es5.min.cjs` + `timezones.json`) chạy trực tiếp trên Web/Node/V8 hoặc QuickJS Android.
   - Schema SQLite (~28 bảng trong `evidence/sql.txt`).
2. **Thay thế lớp Platform Bridge (13 Native Bridges trên iOS → Tương đương đích)**:
   - *Android*: `AlarmKit` → `AlarmManager` (`setAlarmClock`); `WidgetKit` → `Jetpack Glance` (đã có sẵn trong `licenses.json` chứng tỏ app gốc cũng hỗ trợ Android); `EventKit` → `CalendarContract`; `Keychain + FaceID` → `Android Keystore + BiometricPrompt`; `StoreKit` → `Google Play Billing`.
   - *Web / Desktop*: `SQLite` → `SQLocal` / `OPFS WASM SQLite` hoặc `IndexedDB`; `CryptoKit` → `Web Crypto API` (`SubtleCrypto` hỗ trợ sẵn `AES-GCM`, `HKDF`, `PBKDF2`); `QuickJS` → chạy native `ICAL.js` trên JS runtime trình duyệt.
