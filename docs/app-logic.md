# Bản Đồ Kiến Trúc & Nghiệp Vụ — Lunaya Lịch Việt (`app.lunaya.lichviet`)

- **Artifact phân tích**: `/Users/phatdroid94/Desktop/lich-van-nien/references/artifacts/app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa`
- **SHA-256 (IPA)**: `562b0493bf161378f597721084cc1eba2c2c20e6b84fda53eb96e8c210ff6172` (72.01 MB)
- **Phiên bản**: `1.0.16` (Build `498`), Minimum iOS `18.0`, SDK `iphoneos27.2`, kiến trúc `arm64`
- **Bundle ID**: `app.lunaya.lichviet` (Main App) · `app.lunaya.lichviet.widget` (WidgetKit Extension)
- **Ngôn ngữ hỗ trợ**: Tiếng Việt (`vi` — mặc định), Tiếng Anh (`en`)

### Bằng chứng REA (Evidence Ledger)
| Thao tác REA | Đối tượng | Evidence ID / Nhận diện |
|---|---|---|
| `rea inspect-artifact` | `app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa` | `ev_096a170d1793d0eb4bc5f62bebc83fe4109f3fdbe06eb7391a4426a11442c63c` (Manifest `agm_8ae6308bf3ca06649ca94454775dd4f353f56c1bb6b8d809790e9d8a50d16c52`, 1.532 nodes / 1.554 occurrences) |
| `rea extract-artifact` | `app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa` | `ev_7a70fe9d38679d584c834cd61256d50247f00addadef86ce893ffa5e480ac69e` (1.425 tệp giải nén) |
| `rea inspect-plist` | `Payload/Lunaya.app/Info.plist` | `ev_afe668bac1571c5efd1aa9a35a4c471fc14bf3145ddce94a53a8d59db99c4469` |
| `rea inspect-plist` | `Payload/Lunaya.app/PlugIns/LunayaWidget.appex/Info.plist` | `ev_acf921c13ceca732113f25fdcf97df4a1097292b573298ccd9fdae2a3cba33b5` |
| `rea inspect-macho` | `Payload/Lunaya.app/Lunaya` (90.03 MB, arm64) | `ev_144d109d90726a4b360570efb050b6000300a4c3da9ceee8c4955f59c58c4a49` (UUID `7FC543FC-DF22-34FF-AA6E-B4C8DC413AA8`, entry offset `210032`) |
| `rea inspect-macho` | `Payload/Lunaya.app/PlugIns/LunayaWidget.appex/LunayaWidget` (0.56 MB, arm64) | `ev_c812a4575f3cb17406d9ebe063cf34c6a351afde2d57a8e69062da6c967215f6` (UUID `2154AA50-A630-3DFC-8C95-9917E57F93E1`, entry offset `377228`) |
| `rea inspect-native-dispatch-metadata` | `LunayaWidget` | `ev_30bb7ae1b5cccc3c3abc1a87bf13e57e9cde5ab2510f1f2dccd8b7164851242a` |

> **Phạm vi & Giới hạn phân tích tĩnh**: Phân tích dựa trên cấu trúc gói IPA, plist, header/sections Mach-O, metadata AppIntents, tài nguyên Compose, chuỗi UTF-16LE (Kotlin/Native RTTI & Compose source-info) và tên lớp ObjC/Swift (`Shared*`, `_TtC6iosApp*`, `LunayaWidget`). Các binary đã bị strip bảng symbol local (`nm`), do đó tên file `.kt`, tên lớp và cấu trúc gói phản ánh quan sát tĩnh từ metadata biên dịch và chưa bao gồm quan sát hành vi runtime hay dịch ngược chi tiết thân hàm.

---

## 1. Cấu Trúc Thư Mục, Entry Points & Kiến Trúc Tổng Thể

### 1.1. Cấu trúc gói IPA (`Payload/Lunaya.app`)

```text
Payload/Lunaya.app/
├── Lunaya                                  # Binary chính arm64 (90.03 MB): Swift shell (iosApp) + Kotlin/Native static framework (Shared)
├── Info.plist                              # Cấu hình app, URL schemes, Quick Actions, Document Types, AI proxy URL, 16 alternate app icons
├── GoogleService-Info.plist                # Cấu hình Firebase
├── PrivacyInfo.xcprivacy                   # Apple Privacy Manifest
├── Assets.car                              # Compiled Asset Catalog (AppIcons, LaunchLogo, UI assets)
├── en.lproj/ · vi.lproj/                   # Bản địa hóa native (InfoPlist.strings, Localizable.strings)
├── Metadata.appintents/
│   ├── extract.actionsdata                 # 12 AppIntents (Siri Shortcuts / Spotlight / Quick Note / Plan)
│   └── version.json
├── Frameworks/                             # Dynamic frameworks phục vụ Firebase Firestore/gRPC
│   ├── FirebaseFirestoreInternal.framework
│   ├── absl.framework
│   ├── grpc.framework
│   ├── grpcpp.framework
│   └── openssl_grpc.framework
├── PlugIns/
│   └── LunayaWidget.appex/                 # WidgetKit + Live Activity + iOS 18 ControlWidget Extension
│       ├── LunayaWidget                    # Binary arm64 (0.56 MB, SwiftUI thuần)
│       ├── Info.plist
│       ├── Assets.car
│       ├── Metadata.appintents/            # 3 Widget AppIntents (ChuyenThangIntent, MoLichIntent, OpenQuickNoteIntent)
│       └── en.lproj/ · vi.lproj/
├── compose-resources/composeResources/lunaya.shared.generated.resources/   # 1.278 tài nguyên Compose Multiplatform
│   ├── drawable/                           # 151 hình vẽ/card art (.webp, .png)
│   ├── font/                               # 16 font chữ (BeVietnamPro, Bitter, Charm, DancingScript...)
│   ├── values/ · values-en/                # Chuỗi bản địa hóa biên dịch (.cvr: strings.commonMain, family.commonMain)
│   └── files/
│       ├── *.json (19 tệp)                 # Dữ liệu nghiệp vụ offline: chon_ngay, sao_tot, sao_xau, nhi_thap_bat_tu, holidays,
│       │                                   #   holiday_quotes, holiday_styles, quotes, numerology_meanings, numerology_readings,
│       │                                   #   plan_templates, background_catalog, card_art_catalog, deck_catalog, licenses
│       ├── calendar/                       # import-calendar.js, ical.es5.min.cjs, timezones.json, vendor.json (chạy trong QuickJS/Zipline)
│       ├── spec/                           # slots.json, slots.v2.json, theme-rules.json, builtin-index.json + 49 theme JSON (spec/builtin/)
│       ├── backgrounds/                    # 87 hình nền lễ/ngày + 17 daily thumbs + 7 style thumbs
│       ├── tarot/ (78) · baitay/classic/ (52) · card-backs/ (12) · deck-thumbs/ (19)
│       ├── card-art-thumbs/ (8 phong cách × 39 = 312) · card-thumbs/ (61)
│       ├── zodiac/ (264) · truc/ (12) · holiday-icons/ (68) · notif-icons/ (15) · empty-art/ (18)
│       └── licenses/                       # 9 văn bản giấy phép mã nguồn mở
└── *.bundle                                # Resource bundles của Firebase, GoogleSignIn, AppAuth, gRPC, abseil, leveldb, nanopb
```

### 1.2. Các tệp / điểm khởi chạy (Entry Points)

1. **Native iOS Host (`iosApp` — Swift)**
   - `AppDelegate` (`_TtC6iosApp11AppDelegate`) & `SceneDelegate` (`_TtC6iosApp13SceneDelegate`): Khởi chạy vòng đời iOS, tiếp nhận URL scheme (`lunaya://`, Google OAuth callback), Document open (`.ics`, `.lunayabackup`), Home Screen Quick Actions (`CONVERT`, `NEW_EVENT`, `RESET_THEME`), Background Fetch (`app.lunaya.lichviet.refresh`) và khởi tạo Firebase AppCheck (`LunayaAppCheckProviderFactory`).
   - **13 Native Bridges** (Swift implement các interface `Shared*Bridge` do Kotlin/Native export):
     - `AuthBridgeImpl`, `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl`, `AppCheckSourceImpl`
     - `CryptoBridgeImpl`, `KeychainBridgeImpl`, `KeyDocBridgeImpl`
     - `AlarmKitBridgeImpl`, `WidgetKitBridgeImpl`, `WatchBridgeImpl` (+ `WatchCommandQueue`), `PrepActivityBridgeImpl` (Live Activity), `DonateBridgeImpl` (StoreKit)
   - `StatusBarTapProbe`: Lắng nghe sự kiện chạm thanh trạng thái để cuộn lên đầu trang trong Compose UI.

2. **Kotlin Multiplatform / Compose Entry Point (`app.lunaya.calendar`)**
   - `MainViewController.kt` (`SharedMainViewControllerKt`): Tạo `UIViewController` bọc Compose Multiplatform UI cho `SceneDelegate`.
   - `LunayaApp.kt`: Root Composable, thiết lập `LunayaTheme`, `StartGate` (kiểm tra onboarding / trạng thái khởi động), `NavHost` và luồng điều hướng toàn ứng dụng.
   - `AppModule.kt` (`app.lunaya.calendar.di`) & `PerfModeModule.kt`: Khai báo Dependency Injection (Koin).
   - Các Bridge Entry Point từ hệ điều hành iOS vào Kotlin:
     - `LaunchActionBridge.kt` / `LaunchUrl.kt` / `LaunchIntentLedger.kt` (Deep links, Quick Actions, Document import)
     - `BackgroundRefreshBridge.kt` (BGTask refresh widget/nhắc lịch)
     - `SiriBridge.kt` & `PlanIntentBridge.kt` (Xử lý 12 AppIntents của Siri/Shortcuts)
     - `WatchCommandBridge.kt` & `WatchTodoApply.kt` (Đồng bộ lệnh từ Apple Watch qua WatchConnectivity)

3. **WidgetKit & Live Activity Extension (`PlugIns/LunayaWidget.appex`)**
   - `LunayaWidgetBundle`: Đăng ký toàn bộ Home Screen / Lock Screen Widgets, `PrepLiveActivity` và iOS 18 `ControlWidget`s; đọc snapshot dữ liệu chia sẻ từ App Group (`group.app.lunaya...`) qua `widget-data.json`.

4. **Embedded JavaScript Engine (QuickJS / Zipline)**
   - `composeResources/.../files/calendar/import-calendar.js` + `ical.es5.min.cjs`: Phân tích cú pháp file lịch `.ics` (iCalendar) và timezone chạy trong sandbox QuickJS nhúng.

### 1.3. Kiến trúc tổng thể & Thư viện chính

Ứng dụng được xây dựng theo kiến trúc **Kotlin Multiplatform (KMP) + Compose Multiplatform (CMP)** theo mô hình phân tầng **Clean Architecture** (`core` → `domain` → `data` → `platform` → `ui`), với lớp vỏ mỏng bằng Swift trên iOS để giao tiếp với các framework đặc thù của Apple (WidgetKit, ActivityKit, AlarmKit, EventKit, StoreKit, WatchConnectivity, LocalAuthentication, AppIntents, Firebase iOS SDK).

```mermaid
flowchart TD
    subgraph iOS["iOS Native Shell (Swift - iosApp & LunayaWidget.appex)"]
        AD["AppDelegate / SceneDelegate"]
        BR["13 Native Bridges (Auth, Firestore, Crypto, AlarmKit, WidgetKit, Watch, LiveActivity, StoreKit)"]
        AI["AppIntents (12 Main + 3 Widget)"]
        WG["LunayaWidgetBundle (Widgets + LiveActivity + ControlWidgets)"]
    end

    subgraph KMP["Kotlin Multiplatform Shared Module (app.lunaya.calendar)"]
        UI["UI Layer — Compose Multiplatform (45 packages, 242 .kt files, Navigation Compose)"]
        DOM["Domain Layer (model, usecase, ai, art, auth, backup, crypto, note, plan, share, sync)"]
        CORE["Core Layer (core.lunar — thuật toán Âm lịch, core.theme — Theme DSL/Spec Engine)"]
        DATA["Data Layer (SQLDelight DB ~28 tables, DataStore, Repositories, Remote Firestore Stores)"]
        PLAT["Platform Layer (*_ios.kt expect/actual, EventKit, Notifications, ShareSheet)"]
        JS["QuickJS / Zipline (import-calendar.js + ICAL.js)"]
    end

    subgraph EXT["External & OS Services"]
        FB["Firebase (Auth, Firestore E2EE, AppCheck)"]
        AIO["AI Proxy (lunaya-ai-proxy.unfreezehq.workers.dev)"]
        CDN["Config & Share Web (vanvolabs.com/lunaya, iCloud .ics)"]
        OS["Apple OS (EventKit, AlarmKit, Keychain, Face ID, WatchConnectivity, App Group)"]
    end

    AD --> UI
    AI --> DOM
    UI --> DOM
    DOM --> CORE
    DOM --> DATA
    DOM --> PLAT
    DATA --> JS
    PLAT --> BR
    BR --> FB
    BR --> OS
    DOM --> AIO
    DATA --> CDN
    DATA -. "widget-data.json (App Group)" .-> WG
```

#### Các framework & thư viện chính (xác nhận từ `licenses.json` & Mach-O dependencies)
| Nhóm | Thư viện / Framework | Phiên bản / Ghi chú |
|---|---|---|
| **Ngôn ngữ & UI** | Kotlin (`2.4.20`), Compose Multiplatform (`1.12.2`), Material 3 (`1.9.0`), Haze Glass (`2.0.0-beta02`), SwiftUI | Toàn bộ UI chính viết bằng Compose (Skiko/Metal); Widget & Live Activity viết bằng SwiftUI |
| **Điều hướng & Vòng đời** | Navigation Compose (`2.9.2`), Lifecycle ViewModel (`2.11.0`), SavedState (`1.3.6`) | Type-safe routes (`@Serializable` `*Destination`) |
| **DI & Bất đồng bộ** | Koin (`4.2.2`), `kotlinx.coroutines` (`1.11.0`), `kotlinx.datetime` (`0.8.0`), `kotlinx.serialization` (`1.11.0`) | Quản lý DI tập trung tại `AppModule.kt` |
| **Lưu trữ cục bộ** | SQLDelight (`2.3.2`) + `libsqlite3`, AndroidX DataStore Preferences (`1.2.1`), Okio (`3.18.2`) | ~28 bảng SQLite nghiệp vụ + key-value settings |
| **Mạng & Cloud** | Ktor Client (`3.6.0`), `firebase-kotlin-sdk` (`2.6.0`), `firebase-ios-sdk` (`11.15.0`: Auth, Firestore, AppCheck), gRPC (`1.69.1`), GoogleSignIn (`8.0.0`), AppAuth (`1.7.6`) | Đồng bộ đám mây có mã hóa đầu cuối (E2EE) qua Firestore; gọi AI proxy qua Ktor |
| **JS nhúng** | Cash App Zipline (`1.28.0`), QuickJS, ICAL.js (`2.2.1`) | Phân tích file lịch `.ics` & múi giờ đa nền tảng |
| **Apple Frameworks nổi bật** | `WidgetKit`, `ActivityKit`, `AppIntents`, `AlarmKit`, `EventKit`, `StoreKit`, `WatchConnectivity`, `LocalAuthentication`, `CryptoKit`, `CoreLocation`, `CoreSpotlight`, `BackgroundTasks`, `PhotosUI`, `UserNotifications` | Hỗ trợ iOS 18+ Control Widgets, AlarmKit (báo thức vượt chế độ im lặng), Live Activities, Face ID |

---

## 2. Danh Sách Toàn Bộ Màn Hình, Route & Điểm Điều Hướng

### 2.1. Điều hướng cấp cao (Top-Level Tabs — `TopDestination`)
| Route Class (`app.lunaya.calendar.ui.nav.*`) | Màn hình chính | Mô tả |
|---|---|---|
| `TopDestination.Today` | `TodayScreen.kt` (`TodayPane.kt`) | Tờ lịch ngày (Âm/Dương, Can Chi, giờ tốt, danh ngôn, hình nền, việc hôm nay) |
| `TopDestination.Month` | `MonthScreen.kt` (`MonthPane.kt`) | Lịch tháng kèm bảng sự kiện trong ngày (`DayEventsPanel.kt`) |
| `TopDestination.Events` | `EventsScreen.kt` (`EventsPane.kt`) | Quản lý sự kiện, kế hoạch (Plan/Todo), đếm ngược |
| `TopDestination.Settings` | `SettingsScreen.kt` (`SettingsPane.kt`) | Cài đặt tài khoản, giao diện, đồng bộ, sao lưu, tiện ích |

### 2.2. Toàn bộ các màn hình con (57 Destinations trong `app.lunaya.calendar.ui.nav.*`)

| Cụm | Route Destination | File UI chính | Chức năng |
|---|---|---|---|
| **Lịch cốt lõi** | `DayDetailDestination` | `ui.detail/DayDetailScreen.kt` | Chi tiết ngày (Nhị Thập Bát Tú, Trực, Sao tốt/xấu, hướng xuất hành, tiết khí) |
| | `WeekDestination` | `ui.week/WeekScreen.kt`, `WeekPane.kt` | Xem lịch theo tuần |
| | `YearDestination` | `ui.year/YearScreen.kt` | Tổng quan lịch năm |
| | `ConvertDestination` | `ui.convert/ConvertScreen.kt` | Đổi ngày Âm ↔ Dương & khoảng cách ngày |
| | `HoursDestination` | `ui.hours/HoursScreen.kt` | Tra cứu Giờ Hoàng Đạo / Hắc Đạo |
| | `HolidaysDestination` | `ui.holidays/HolidaysScreen.kt` | Danh sách ngày lễ Âm/Dương, đếm ngược, ghim lễ |
| | `SearchDestination` | `ui.search/SearchScreen.kt` | Tìm kiếm toàn cục (sự kiện, ngày lễ, ghi chú, công cụ, nhảy đến ngày) |
| | `ToolsDestination` | `ui.tools/ToolsScreen.kt` | Trung tâm tiện ích & sắp xếp thứ tự công cụ hay dùng |
| **Sự kiện, Kế hoạch & Ghi chú** | `EventViewDestination` | `ui.events/EventViewScreen.kt` | Xem chi tiết sự kiện, checklist, chia sẻ sự kiện |
| | `EventEditDestination` | `ui.events/EventEditScreen.kt` | Tạo/sửa sự kiện (lặp âm/dương, AI tạo nháp, nhắc nhở, người liên quan) |
| | `EventImportDestination` | `ui.events/EventImportScreen.kt` | Nhập sự kiện từ `.ics` / URL / link chia sẻ |
| | `CalendarSourcesDestination` | `ui.events/CalendarSourcesScreen.kt` | Quản lý nguồn lịch ngoài (EventKit & iCalendar subscriptions) |
| | `ImportedEventsDestination` | `ui.events/ImportedEventsScreen.kt` | Danh sách sự kiện đã nhập từ lịch ngoài |
| | `PastEventsDestination` | `ui.events/PastEventsScreen.kt` | Lịch sử sự kiện đã qua |
| | `NotesDestination` | `ui.notes/NotesScreen.kt` | Sổ ghi chú theo ngày (Rich text) |
| | `NoteEditDestination` | `ui.notes/NoteEditScreen.kt` | Trình soạn thảo Rich Note (`ui.notes.editor/*`) |
| | `MemoryListDestination` | `ui.memory/MemoryScreens.kt` | Sổ ghi nhanh / Ký ức / Câu chuyện có phân tích AI |
| | `MemoryEditDestination` | `ui.memory/MemoryScreens.kt` | Tạo/sửa mục ghi nhanh (Quick Note / Memory) |
| | `AlarmClockDestination` | `ui.alarm/AlarmClockScreen.kt` | Đồng hồ báo thức (tích hợp AlarmKit) |
| | `AlarmEditDestination` | `ui.alarm/AlarmEditScreen.kt` | Tạo/sửa báo thức theo lịch |
| **Gia phả** | `FamilyDestination` | `ui.family/FamilyScreen.kt` | Cây gia phả trực quan, quản lý thành viên, xưng hô, nhắc giỗ/sinh nhật |
| *(Sub-screen)* | *(Nội bộ `ui.family`)* | `ui.family/FamilyRelationsScreen.kt` | Màn hình quan hệ họ hàng / sơ đồ liên kết |
| **Xem ngày, Phong thủy & Tử vi** | `ChonNgayDestination` | `ui.chonngay/ChonNgayScreen.kt` | Chọn ngày tốt theo việc (cưới hỏi, khai trương, xuất hành...) |
| | `CompassDestination` | `ui.compass/CompassScreen.kt` | La bàn phong thủy (cảm biến hướng, Bát Trạch) |
| | `GeomancyDestination` | `ui.compass/GeomancyScreen.kt` | Xem hướng nhà / Sơn hướng / Bát Trạch chi tiết |
| | `LamNhaDestination` | `ui.lamnha/LamNhaScreen.kt` | Xem tuổi làm nhà (Kim Lâu, Hoang Ốc, Tam Tai) |
| | `LoBanDestination` | `ui.loban/LoBanScreen.kt` | Thước Lỗ Ban (52.2 / 42.9 / 38.8 cm) |
| | `CayDestination` | `ui.cay/FengShuiPlantScreen.kt` | Gợi ý cây phong thủy theo mệnh |
| | `XemTuoiDestination` | `ui.xemtuoi/XemTuoiScreen.kt` | Xem tuổi hợp (cặp đôi, làm ăn, nhóm `XemNhom.kt`) |
| | `LaSoDestination` | `ui.laso/LaSoScreen.kt` | Lập & xem Lá số Tử Vi (`BanCo.kt`) |
| | `HoroscopeDestination` | `ui.horoscope/HoroscopeScreen.kt` | Tử vi 12 con giáp / Cửu Diệu / Vận hạn |
| | `ZodiacDestination` | `ui.horoscope/ZodiacScreen.kt` | 12 Cung Hoàng Đạo |
| **Huyền học & Bói toán** | `TarotDestination` | `ui.tarot/TarotScreen.kt` | Trải bài Tarot (chọn bộ bài, tải deck) |
| | `TarotCardDestination` | `ui.tarot/TarotCardScreen.kt` | Chi tiết lá bài Tarot |
| | `TarotHistoryDestination` | `ui.tarot/TarotHistoryScreen.kt` | Lịch sử trải bài Tarot |
| | `BaiTayDestination` | `ui.baitay/BaiTayScreen.kt` | Bói Bài Tây (52 lá) |
| | `BaiTayHistoryDestination` | `ui.baitay/BaiTayScreen.kt` | Lịch sử bói Bài Tây |
| | `GieoQueDestination` | `ui.gieoque/GieoQueScreen.kt` | Gieo quẻ Kinh Dịch (tung đồng xu `DongXu.kt`, vẽ quẻ `TrigramArt.kt`) |
| | `ThanSoHocDestination` | `ui.thansohoc/ThanSoHocScreen.kt` | Thần Số Học (Pythagoras / chỉ số đường đời) |
| | `TuongTayDestination` | `ui.tuongtay/TuongTayScreen.kt` | Xem chỉ tay / Tướng tay (`BanTayVe.kt`) |
| | `GiaiMongDestination` | `ui.giaimong/DreamDictionaryScreen.kt` | Từ điển giải mã giấc mơ |
| **Văn khấn, Văn hóa & Thiệp** | `VanKhanDestination` | `ui.vankhan/VanKhanScreen.kt` | Thư viện bài Văn Khấn theo dịp lễ |
| | `VanKhanEditDestination` | `ui.vankhan/PrayerEditScreen.kt` | Tạo/chỉnh sửa bài văn khấn cá nhân |
| | `VanTeDestination` | `ui.vante/VanTeScreen.kt` | Văn Tế cổ truyền |
| | `LoiPhatDayDestination` | `ui.phatday/LoiPhatDayScreen.kt` | Kinh Pháp Cú / Lời Phật Dạy + chia sẻ ảnh |
| | `QuotesDestination` | `ui.quotes/QuotesScreen.kt` | Kho danh ngôn, thư pháp (`CalligraphySheet.kt`), yêu thích |
| | `LoiChucDestination` | `ui.loichuc/GreetingsScreen.kt` | Kho lời chúc theo dịp & giọng điệu |
| | `KienThucDestination` | `ui.kienthuc/KnowledgeScreen.kt` | Kiến thức lịch pháp, phong tục, tiết khí |
| | `CardHubDestination` | `ui.card/CardHubScreen.kt` | Trung tâm tạo thiệp chúc mừng / bưu thiếp |
| | `CardMakerDestination` | `ui.card/CardMakerScreen.kt` | Trình thiết kế thiệp (mẫu, ảnh cá nhân, font, màu) |
| | `CountdownCardDestination` | `ui.card/CountdownCardScreen.kt` | Tạo ảnh thẻ đếm ngược sự kiện để chia sẻ |
| **Giao diện (Theme Engine)** | `ThemeGalleryDestination` | `ui.theme/ThemeGalleryScreen.kt` | Kho 49+ giao diện có sẵn & giao diện người dùng cài đặt |
| | `ThemeCustomizeDestination` | `ui.theme/ThemeCustomizeScreen.kt` | Tùy biến giao diện hiện tại (nền, màu, typography) |
| | `ThemeEditorDestination` | `ui.theme.editor/ThemeEditorScreen.kt` | Trình biên tập bố cục lưới & slot của tờ lịch (Theme Studio) |
| | `DailyBackgroundGalleryDestination` | `ui.settings/DailyBackgroundGallery.kt` | Bộ sưu tập hình nền theo ngày (local + tải từ xa) |
| **Cài đặt, Sao lưu & Hệ thống** | `SettingsSectionDestination` | `ui.settings/SettingsScreen.kt` | Các mục cài đặt con (Hồ sơ cá nhân `HoSoSection`, Tài khoản, Đồng bộ, Mã hóa E2EE, Tải nội dung, Ủng hộ/Donate, Icon ứng dụng, Icon con giáp, Kiểu thanh điều hướng) |
| | `BackupDestination` | `ui.settings/BackupScreen.kt` | Sao lưu & khôi phục dữ liệu file `.lunayabackup` (có mật khẩu) |
| | `LicensesDestination` | `ui.licenses/LicensesScreen.kt` | Danh sách giấy phép mã nguồn mở |
| *(Overlay / Gate)* | *(StartGate / Overlay)* | `ui.onboarding/OnboardingScreen.kt` · `ui.settings/EncryptionScreens.kt` | Màn hình giới thiệu lần đầu; Overlay thiết lập/nhập Mã khôi phục E2EE (`RecoveryCodeScreen`, `CodeEntryScreen`) |

### 2.3. Deep Links, Quick Actions, AppIntents & Widgets
- **Deep Links (`lunaya://`)**: `lunaya://day/`, `lunaya://event/`, `lunaya://plan`, `lunaya://import`, `lunaya://import/`, `lunaya://calendar-sync`, `lunaya://theme`, `lunaya://tool/`, `lunaya://tool/alarm-clock`, `lunaya://tool/memory-new`, `lunaya://tool/quotes`.
- **Launch Actions (`app.lunaya.calendar.action`)**: `CONVERT`, `NEW_EVENT`, `RESET_THEME`, `OPEN_DAY`, `OPEN_EVENT`, `OPEN_PLAN`, `OPEN_TOOL`, `OPEN_BACKUP`, `IMPORT_EVENT`, `IMPORT_THEME`.
- **AppIntents (12 Main + 3 Widget)**: `AddTodoIntent`, `TodayPlanIntent`, `NgayAmIntent`, `GioHoangDaoIntent`, `GioHoangDaoNgayIntent`, `TietKhiIntent`, `NgayLeIntent`, `DaysUntilIntent`, `DanhNgonIntent`, `OpenQuickNoteIntent`, `WriteMemoryIntent`, `MoLichIntent`, `ChuyenThangIntent`.
- **Widgets, Live Activities & Controls (`LunayaWidgetBundle`)**: `LunayaWidget`, `LunayaMonthWidget`, `LunayaMoonWidget`, `LunayaPlanWidget`, `LunayaPlanLockWidget`, `LunayaCountdownWidget`, `LunayaClockWidget`, `ToolWidgetOf<SpecHolidays|SpecGoodDay>`, `PrepLiveActivity`, `OpenCalendarControl`, `DreamNoteControl`.

---

## 3. Phân Cụm Nghiệp Vụ Cốt Lõi (Loại Trừ Mã Thư Viện/Vendor)

Toàn bộ mã nguồn nghiệp vụ cốt lõi (~242 file Compose `.kt` + ~286 file logic `*Kt` + 13 Swift Bridges + Widget Extension + `import-calendar.js`) được chia thành **12 cụm chức năng độc lập**:

### Cụm 1: Lõi Lịch Vạn Niên, Thiên Văn & Tra Cứu Ngày (`core.lunar`, `ui.today`, `ui.month`, `ui.week`, `ui.year`, `ui.detail`, `ui.convert`, `ui.hours`, `ui.holidays`, `ui.search`)
- **Nghiệp vụ**: Tính toán chuyển đổi Âm–Dương lịch, Can Chi (năm/tháng/ngày/giờ), Tiết khí, Pha trăng, Giờ Hoàng Đạo, Nhị Thập Bát Tú, Thập Nhị Trực, Sao tốt/Sao xấu, Ngày lễ trong năm, Tìm kiếm toàn cục.
- **File xử lý cốt lõi**:
  - `LunarMath.kt`, `LunarCalendar`, `LunarAlmanac`, `LunarNaming.kt`, `LunarMansions.kt`, `LunarNewYearDays.kt`, `ThangAm.kt`, `MoonPhase.kt`, `SolarTermMoment.kt`, `SexagenaryYears.kt`, `NapAm.kt`, `NextGoodHour.kt`, `NextMidnight.kt`, `GioChap.kt`, `IsoDate.kt`, `DateDistance.kt`
  - `ConvertLogic.kt`, `DateConverter`, `BuildMonthGrid.kt`, `HolidayOnDate.kt`, `HolidayMeanings.kt`, `YearHolidays.kt`, `GlobalSearch.kt`, `StaticContentRepository`
  - UI: `TodayScreen.kt`, `TodayPane.kt`, `LayoutRenderer.kt`, `MonthScreen.kt`, `WeekScreen.kt`, `YearScreen.kt`, `DayDetailScreen.kt`, `ConvertScreen.kt`, `HoursScreen.kt`, `HolidaysScreen.kt`, `SearchScreen.kt`
- **Dữ liệu tĩnh liên quan**: `holidays.json`, `nhi_thap_bat_tu.json`, `sao_tot.json`, `sao_xau.json`.

### Cụm 2: Quản Lý Sự Kiện, Kế Hoạch (Todo/Plan), Nhắc Nhở & Báo Thức (`ui.events`, `ui.plan`, `ui.alarm`, `domain.plan`, `domain.share`)
- **Nghiệp vụ**: CRUD sự kiện theo lịch Dương & Âm, quy tắc lặp nâng cao (`RepeatRule`, `NthWeekday`, chỉnh sửa chuỗi lặp `RecurringEditService`), checklist chuẩn bị theo mẫu (`PlanTemplate`), đếm ngược tùy chỉnh, nhắc nhở đa tầng, báo thức vượt im lặng (AlarmKit), chia sẻ sự kiện qua link `lunaya.vanvolabs.com/e#...` và Live Activity chuẩn bị sự kiện (`PrepActivity`).
- **File xử lý cốt lõi**:
  - `EventRepository`, `EventCategoryRepository`, `ChecklistRepository.kt`, `TodoRepository`, `PlanTemplateRepository`, `AcquaintanceRepository`, `ItemPeopleRepository`
  - `EventOccurrences.kt`, `EventMetaCodec.kt`, `EventDraftDate.kt`, `RecurringEditService`, `RecurringEdits.kt`, `RepeatDays.kt`, `OccurrenceKeys.kt`, `CustomCountdowns.kt`, `UpcomingEvents.kt`, `UpcomingCountdowns.kt`, `PastEventsList.kt`, `SuKienDaQua.kt`
  - `Todo.kt`, `TodoCodec.kt`, `PlanCodec.kt`, `PlanIntents.kt`, `PeopleCodec.kt`, `TaskMilestoneService`, `MocViec.kt`, `ViecHienHanh.kt`
  - `ReminderPlanner.kt`, `ReminderService`, `DoiNhac.kt`, `NotificationScheduler`, `NotificationBatch.kt`, `Notifications_ios.kt`, `AlarmSchedule.kt`, `AlarmPlatform_ios.kt`, `AlarmKitBridgeImpl` (Swift), `PrepActivityService`, `PrepActivityBridgeImpl` (Swift)
- **Bảng SQLDelight**: `event`, `event_category`, `event_meta`, `event_month_day`, `event_countdown`, `event_auto_reminders`, `event_nudge`, `event_reminder_alarm`, `event_checklist_item`, `checklist_item_meta`, `todo`, `plan_template`, `plan_template_event`, `acquaintance`, `item_people`.

### Cụm 3: Đồng Bộ Lịch Ngoài & Nhập iCalendar / QuickJS (`ui.events`, `files/calendar/*`)
- **Nghiệp vụ**: Đồng bộ 2 chiều / đọc lịch từ Apple Calendar (EventKit), đăng ký & tải file `.ics` (kèm danh sách ngày lễ iCloud gợi ý cho VN/US/JP/KR/CN/TW/SG), phân tích file `.ics` và múi giờ bằng QuickJS/Zipline, theo dõi sức khỏe nguồn lịch.
- **File xử lý cốt lõi**:
  - `CalendarImportService`, `CalendarSyncService`, `CalendarSyncPlanner`, `CalendarSourceRepository`, `ReadImportedCalendar.kt`, `DownloadCalendar`, `SuggestedSourceHealth.kt`
  - `ExternalCalendars_ios.kt`, `SystemCalendar_ios.kt`, `SystemCalendarView.kt`, `QuickEvents_ios.kt`
  - Embedded JS: `composeResources/.../files/calendar/import-calendar.js`, `ical.es5.min.cjs`, `timezones.json`, `vendor.json`
- **Bảng SQLDelight**: `calendar_source`, `calendar_cache_window`, `imported_occurrence`.

### Cụm 4: Ghi Chú Theo Ngày, Sổ Ghi Nhanh (Memory) & Trợ Lý AI (`domain.ai`, `domain.note`, `ui.notes`, `ui.memory`)
- **Nghiệp vụ**: Ghi chú định dạng phong phú (Rich Note) gắn theo ngày, sổ ghi nhanh ký ức/giấc mơ có gợi ý từ khóa, tích hợp AI Proxy (`https://lunaya-ai-proxy.unfreezehq.workers.dev`) để tạo nháp sự kiện tự động (`EventDraftAi`) và phân tích câu chuyện/ký ức (`StoryAnalysis`, `MemoryAnalyses.kt`) có quản lý hạn mức (quota) & từ chối nội dung.
- **File xử lý cốt lõi**:
  - `AiClient`, `AiConfig`, `AiPrefs`, `AiResult`, `EventDraftAi`, `StoryAnalysis`, `MemoryAnalyses.kt`, `MemoryNotes.kt`, `QuickNoteSuggester.kt`, `QuickNoteWords.kt`
  - `DayNoteRepository.kt`, `NoteCodec.kt`, `NoteFormat.kt`, `NoteMergePlan.kt`, `RichNote.kt`, `EditorDoc.kt`
  - UI: `NotesScreen.kt`, `NoteEditScreen.kt`, `ui.notes.editor/*`, `MemoryScreens.kt`, `ui.common/AiUi.kt`
- **Bảng SQLDelight**: `day_note`.

### Cụm 5: Gia Phả & Quan Hệ Họ Hàng (`ui.family`)
- **Nghiệp vụ**: Xây dựng đa cây gia phả, quản lý thành viên & trường tùy biến, thuật toán bố cục sơ đồ cây (`LayoutFamilyGraph.kt`, `FamilyGraphLayout`), suy luận cách gọi/xưng hô theo vùng miền (`FamilyKinship.kt`, `FamilyKinshipResolver`, `FamilyRegion`), tạo hàng loạt nhắc nhở giỗ/sinh nhật (`BulkReminders.kt`), xuất ảnh cây gia phả cỡ lớn dạng tile & import/export file gia phả.
- **File xử lý cốt lõi**:
  - `FamilyRepository`, `FamilyActions`, `Family.kt`, `FamilyKinship.kt`, `FamilyKinshipResolver`, `LayoutFamilyGraph.kt`, `FamilyTreeRows.kt`, `FamilyCodec.kt`, `FamilyImport.kt`, `FamilyExportPlan.kt`, `FamilyDebugExport.kt`, `FamilyHoSo.kt`, `FamilyMoc.kt`, `FamilyStats.kt`, `FamilyCopy.kt`, `BulkReminders.kt`, `SelfBirthdayCandidate.kt`, `SolarAge.kt`, `SinhNhat.kt`
  - UI: `FamilyScreen.kt`, `FamilyRelationsScreen.kt`, `FamilyBrowser.kt`, `FamilyMemberEditor.kt`, `FamilyBulkReminders.kt`, `FamilyExportButton.kt`
- **Bảng SQLDelight**: `family_tree`, `family_member`, `family_member_field`, `family_relation`, `family_self`.

### Cụm 6: Phong Thủy, Chọn Ngày, Xem Tuổi & Kiến Trúc (`ui.chonngay`, `ui.compass`, `ui.lamnha`, `ui.loban`, `ui.cay`, `ui.xemtuoi`)
- **Nghiệp vụ**: Chấm điểm & lọc ngày tốt theo từng mục đích (`chon_ngay.json`), chọn ngày hợp tuổi (`NgayHopTuoiUseCase`), so tuổi cặp đôi & nhóm (`SoTuoi.kt`, `NhomSoTuoi.kt`), xem tuổi làm nhà (Kim Lâu/Hoang Ốc/Tam Tai), la bàn phong thủy tích hợp cảm biến từ kế (`HeadingSupport_ios.kt`), Bát Trạch/Sơn hướng/Thấu địa, Thước Lỗ Ban, gợi ý cây phong thủy theo Ngũ hành.
- **File xử lý cốt lõi**:
  - `ChonNgay`, `NgayHopTuoiUseCase`, `SoTuoi.kt`, `NhomSoTuoi.kt`, `LamNha.kt`, `LoBan.kt`, `FengShuiPlants`, `MauVaSo.kt`, `MauTheoMenh`
  - `Compass.kt`, `CompassRules`, `CompassDrawing.kt`, `BatTrach.kt`, `BatQuai.kt`, `SonHuong.kt`, `ThauDia.kt`, `HeadingSupport_ios.kt`
  - UI: `ChonNgayScreen.kt`, `CompassScreen.kt`, `GeomancyScreen.kt`, `LamNhaScreen.kt`, `LoBanScreen.kt`, `FengShuiPlantScreen.kt`, `XemTuoiScreen.kt`, `XemNhom.kt`

### Cụm 7: Tử Vi, Chiêm Tinh & Huyền Học (`ui.laso`, `ui.horoscope`, `ui.tarot`, `ui.baitay`, `ui.gieoque`, `ui.thansohoc`, `ui.tuongtay`, `ui.giaimong`)
- **Nghiệp vụ**: An sao & lập Lá số Tử Vi + đại vận/tiểu vận (`TuViChart`, `TuViPeriods`, `TuViSao`), Cửu Diệu (`CuuDieu.kt`), 12 Cung Hoàng Đạo (`CungHoangDao.kt`, `CungHoangDaoLuan.kt`), trải bài Tarot (78 lá, lưu lịch sử SQLite, hỗ trợ tải thêm bộ bài từ xa), bói Bài Tây 52 lá, gieo quẻ Kinh Dịch, Thần Số Học, xem Tướng Tay, Giải Mộng.
- **File xử lý cốt lõi**:
  - `TuViChart`, `TuViPeriods`, `TuViSao`, `CuuDieu.kt`, `CungHoangDao.kt`, `CungHoangDaoLuan.kt`, `ChartBirthDate.kt`, `NgaySinhXem.kt`, `HoSoCuaToi.kt`
  - `Tarot`, `TarotHistoryRepository`, `DeckCatalog.kt`, `DeckStore`, `DeckDownloads.kt`, `BaiTay`, `PlayingCardDeck.kt`
  - `GieoQue` (`Quai`, `DongXu.kt`), `ThanSoHoc`, `NumerologyMeanings.kt`, `TuongTay`, `TuongTayTables.kt`, `GiaiMong`, `GiaiMongTables.kt`
- **Bảng SQLDelight**: `tarot_draw`.
- **Dữ liệu tĩnh liên quan**: `numerology_meanings.json`, `numerology_readings.json`, `deck_catalog.json`, `tarot/*` (78), `baitay/classic/*` (52).

### Cụm 8: Văn Khấn, Văn Hóa, Danh Ngôn & Tạo Thiệp (`ui.vankhan`, `ui.vante`, `ui.phatday`, `ui.quotes`, `ui.loichuc`, `ui.kienthuc`, `ui.card`, `domain.art`)
- **Nghiệp vụ**: Kho văn khấn mẫu & tùy chỉnh cá nhân (đồng bộ được), văn tế, Kinh Pháp Cú (Lời Phật Dạy), danh ngôn + chỉ mục tìm kiếm + chia sẻ thư pháp, lời chúc theo dịp/tông giọng, kiến thức văn hóa, studio tạo thiệp chúc mừng & thẻ đếm ngược (cắt ảnh, đổi nền, 8 phong cách nghệ thuật: Đông Hồ, Sơn mài, Art Deco, Cắt giấy, Kính màu, Thêu, Mosaic, Hiện đại).
- **File xử lý cốt lõi**:
  - `PrayerRepository`, `KhanMau.kt`, `DipKhan.kt`, `VanTe`, `PhapCuTables.kt`, `QuoteSearchIndex`, `QuoteFavorites`, `QuoteText.kt`, `QuoteTopics.kt`, `Greetings`, `Speaker_ios.kt` (đọc văn bản TTS)
  - `GreetingCard.kt`, `CardArt.kt`, `CardArtStore`, `CardPhotoStore`, `CardPhotoCrop.kt`, `CardTemplates.kt`, `CardPalettes.kt`, `CardBackArt.kt`, `BakedDraw.kt`, `SoftwareBitmap_ios.kt`, `ShareSheet_ios.kt`
- **Bảng SQLDelight**: `prayer`.
- **Dữ liệu tĩnh liên quan**: `quotes.json`, `holiday_quotes.json`, `card_art_catalog.json`, `card-art-thumbs/*`.

### Cụm 9: Hệ Thống Giao Diện Động (Theme DSL Engine), Hình Nền & Tải Tài Nguyên (`core.theme`, `ui.theme`, `ui.theme.editor`)
- **Nghiệp vụ**: Kiến trúc Theme hướng dữ liệu (`slots.v2.json`, `theme-rules.json`, 49 theme JSON có sẵn), bộ kiểm định & giải mã Theme (`ThemeValidator`, `ThemeResolver`, `OkLab.kt`), trình kéo-thả chỉnh sửa bố cục lưới tờ lịch (`GridEditor.kt`, `GridLayout.kt`, `GridMigration.kt`), tự động đổi giao diện theo dịp lễ (`OccasionTheme.kt`), quản lý hình nền hàng ngày & tải gói tài nguyên từ xa (`DownloadGate`, `ToolArtDownloads`, `ThemeDownload_ios.kt`), đổi 16 biểu tượng ứng dụng thay thế (`AppIconAlt_ios.kt`) và bộ icon con giáp.
- **File xử lý cốt lõi**:
  - `ThemeDto.kt`, `ThemeRules`, `ThemeValidator.kt`, `ThemeResolver`, `ThemeMapping.kt`, `ThemeRepository.kt`, `InstalledThemeStore`, `ResolvedThemeStore`, `ThemeArchive`, `ThemeCustomization.kt`, `ThemeDownload.kt`, `ThemeDownload_ios.kt`, `OccasionTheme.kt`, `OsDefaultTheme.kt`, `OkLab.kt`, `PaperTexture.kt`, `TornPaper.kt`, `DecorFrame.kt`, `DecorGlyph.kt`
  - `GridEditor.kt`, `GridLayout.kt`, `GridMigration.kt`, `ThemeEditorHost.kt`, `ThemeEditorScreen.kt`
  - `BackgroundCatalog.kt`, `DailyBackground.kt`, `HolidayBackground.kt`, `RemoteBackgrounds.kt`, `StoreBackgrounds`, `UserBackground.kt`, `ZodiacIconStyles.kt`, `ZodiacRaster.kt`, `AppIconAlt_ios.kt`

### Cụm 10: Tài Khoản, Mã Hóa Đầu Cuối (E2EE), Đồng Bộ Đám Mây & Sao Lưu (`domain.auth`, `domain.crypto`, `domain.sync`, `domain.backup`, `data.remote`, `ui.settings`)
- **Nghiệp vụ**: Đăng nhập Google / Apple qua Firebase Auth + AppCheck, mã hóa đầu cuối dữ liệu người dùng (KEK `lunaya/kek/v1`, mã khôi phục bảo vệ bằng Face ID, Keychain, KeyDoc), đồng bộ hai chiều nhiều thực thể lên Firestore (`DocSyncService` + 10 `*SyncService`), giải quyết xung đột hồ sơ (`ProfileConflict.kt`, `MergePlan.kt`), bảo vệ xóa tài khoản (`AccountDeletionGuard.kt`), sao lưu/khôi phục file `.lunayabackup` có mã hóa mật khẩu (`BackupService` + 12 `*BackupAdapter`/`*BackupTable`).
- **File xử lý cốt lõi**:
  - **Auth & Remote**: `AuthService`, `AuthPort_ios.kt`, `GoogleSignIn_ios.kt`, `AppleSignIn_ios.kt`, `AppCheckTokens`, `RemoteAccountStore_ios.kt`, `RemoteConfig_ios.kt`, `RemoteDocStore_ios.kt`, `RemoteKeyStore_ios.kt`, `RemoteProfileStore_ios.kt`, `Remote{Acquaintance,Category,Checklist,Event,Family,Note,Prayer,Todo}Store_ios.kt`
  - **Crypto & E2EE**: `EncryptionService.kt`, `EncryptionActions.kt`, `EncryptionFlagsStore`, `CryptoSession`, `Envelope.kt`, `BridgeKeyStore.kt`, `DeviceKeyStore`, `KeyDoc`, `CryptoSelfTest.kt`, `PlatformCrypto_ios.kt`, `SecureBlobs_ios.kt`, `ShareSecretStore`
  - **Sync & Backup**: `DocSyncService`, `SyncDocuments.kt`, `SyncStateRepository`, `ForegroundSyncGate.kt`, `LocalSyncedStore`, `MergePlan.kt`, `PlanDocSync`, `{Acquaintance,Category,Checklist,Event,Family,Note,Prayer,Profile,Todo}SyncService`, `BackupService`, `BackupTables.kt`, `StoredZip.kt`
  - **Swift Bridges**: `AuthBridgeImpl`, `GoogleSignInBridgeImpl`, `AppleSignInBridgeImpl`, `FirestoreBridgeImpl`, `AppCheckSourceImpl`, `LunayaAppCheckProviderFactory`, `CryptoBridgeImpl`, `KeychainBridgeImpl`, `KeyDocBridgeImpl`
- **Bảng SQLDelight**: `sync_state`.

### Cụm 11: Hệ Sinh Thái Apple (WidgetKit, Live Activity, Apple Watch, Siri AppIntents, StoreKit) (`data.shared`, `watch`, `LunayaWidget.appex`)
- **Nghiệp vụ**: Xuất bản snapshot dữ liệu lịch/kế hoạch/đếm ngược/báo thức sang App Group (`WidgetPayloadPublisher` → `widget-data.json`) để 7 Widget + 2 ControlWidget hiển thị; đẩy Live Activity chuẩn bị sự kiện (`PrepActivityService`); đồng bộ dữ liệu ngày & nhận lệnh Todo từ Apple Watch (`WatchBridgeImpl`, `WatchCommandQueue`, `WatchDayCalculator`, `WatchTodoApply.kt`); phục vụ 12 Siri AppIntents (`SiriBridge.kt`, `PlanIntentBridge.kt`); ủng hộ nhà phát triển qua StoreKit (`DonateStore`, `DonateBridgeImpl`).
- **File xử lý cốt lõi**:
  - Kotlin: `WidgetPayloadPublisher`, `WidgetPayloadStore.kt`, `WidgetHost`, `WidgetRefresh_ios.kt`, `SharedContainer_ios.kt`, `WatchLogic.kt`, `WatchPayload.kt`, `WatchDayCalculator`, `WatchCommandBridge.kt`, `WatchTodoApply.kt`, `WatchSender_ios.kt`, `SiriBridge.kt`, `PlanIntentBridge.kt`, `BackgroundRefreshBridge.kt`, `Donate.kt`, `Donate_ios.kt`
  - Swift (`iosApp`): `WidgetKitBridgeImpl`, `WatchBridgeImpl`, `WatchCommandQueue`, `PrepActivityBridgeImpl`, `DonateBridgeImpl`
  - Swift (`LunayaWidget.appex`): `LunayaWidgetBundle`, `LunayaWidget`, `LunayaMonthWidget`, `LunayaMoonWidget`, `LunayaPlanWidget`, `LunayaPlanLockWidget`, `LunayaCountdownWidget`, `LunayaClockWidget`, `ToolWidgetOf`, `PrepLiveActivity`, `OpenCalendarControl`, `DreamNoteControl`, `ChuyenThangIntent`

### Cụm 12: Hạ Tầng Nền Tảng, Cấu Hình, Hiệu Năng & Thành Phần Dùng Chung (`di`, `data.settings`, `data.db`, `perf`, `platform`, `ui.common`, `ui.nav`, `ui.onboarding`, `ui.tools`)
- **Nghiệp vụ**: Khởi tạo Koin DI, database driver SQLDelight & migration, DataStore cài đặt (`SettingsRepository`, `PortableSettings`), theo dõi hiệu năng khởi động & mức thiết bị (`PerfTier.kt`, `PerfMode_ios.kt`, `StartupTrace_ios.kt`), kiểm tra bản mới (`KiemBanMoi.kt`), thống kê công cụ hay dùng (`ToolUsage.kt`, `FrequentTools.kt`), hệ thống điều hướng thích ứng (FloatingNavBar / SystemGlassNavBar / SideRail cho iPad) và thư viện 60+ component UI dùng chung (`ui.common/*`).
- **File xử lý cốt lõi**:
  - `AppModule.kt`, `StartGate.kt`, `DatabaseDriver_ios.kt`, `IosDatabaseDriverFactory`, `DataStoreFactory_ios.kt`, `SettingsRepository`, `Settings.kt`, `LocalAccountRepository`, `LicenseRepository`
  - `PerfTier.kt`, `PerfTrace_ios.kt`, `StartupTrace_ios.kt`, `LaunchActionBridge.kt`, `LaunchUrl.kt`, `DateJumpState.kt`, `StartTabJump.kt`, `TabForRoute.kt`, `Destinations.kt`
  - `ToolUsage.kt`, `FrequentTools.kt`, `ToolShortcuts`, `KiemBanMoi.kt`, `AppFiles_ios.kt`, `AppLanguageSettings_ios.kt`, `FreeStorage_ios.kt`

---

## 4. Checklist Các Cụm Chức Năng Đã Phân Tích Chuyên Sâu (Static)

> Tất cả 12 cụm đã được phân tích tĩnh (schema SQLDelight, dữ liệu JSON/JS, metadata Kotlin/Native, ObjC/Swift bridges, chuỗi bản địa hóa). Các điểm cần dịch ngược thân hàm arm64 được ghi rõ ở mục *Câu hỏi mở* trong từng báo cáo.

- [x] **Cụm 1 — Lõi Lịch Vạn Niên & Thiên Văn** → [01-lich-van-nien.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/01-lich-van-nien.md)
- [x] **Cụm 2 — Sự Kiện, Kế Hoạch & Báo Thức** → [02-su-kien-ke-hoach.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/02-su-kien-ke-hoach.md)
- [x] **Cụm 3 — Đồng Bộ Lịch Ngoài & QuickJS** → [03-dong-bo-lich-ngoai.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/03-dong-bo-lich-ngoai.md)
- [x] **Cụm 4 — Ghi Chú, Memory & Tích Hợp AI** → [04-ghi-chu-memory-ai.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/04-ghi-chu-memory-ai.md)
- [x] **Cụm 5 — Gia Phả** → [05-gia-pha.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/05-gia-pha.md)
- [x] **Cụm 6 — Phong Thủy, Chọn Ngày & Xem Tuổi** → [06-phong-thuy-chon-ngay.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/06-phong-thuy-chon-ngay.md)
- [x] **Cụm 7 — Tử Vi & Huyền Học** → [07-tu-vi-huyen-hoc.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/07-tu-vi-huyen-hoc.md)
- [x] **Cụm 8 — Văn Khấn, Văn Hóa & Tạo Thiệp** → [08-van-hoa-thiep.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/08-van-hoa-thiep.md)
- [x] **Cụm 9 — Theme DSL Engine & Tài Nguyên Từ Xa** → [09-theme-engine.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/09-theme-engine.md)
- [x] **Cụm 10 — Tài Khoản, E2EE, Cloud Sync & Backup** → [10-tai-khoan-e2ee-sync-backup.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/10-tai-khoan-e2ee-sync-backup.md)
- [x] **Cụm 11 — Hệ Sinh Thái Apple (Widget, Live Activity, Watch, Siri, StoreKit)** → [11-he-sinh-thai-apple.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/11-he-sinh-thai-apple.md)
- [x] **Cụm 12 — Hạ Tầng, Điều Hướng & Hiệu Năng** → [12-ha-tang-nen-tang.md](file:///Users/phatdroid94/Desktop/lich-van-nien/docs/clusters/12-ha-tang-nen-tang.md)
