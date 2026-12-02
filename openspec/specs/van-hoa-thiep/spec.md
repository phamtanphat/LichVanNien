# Văn Khấn, Văn Hóa, Danh Ngôn & Studio Tạo Thiệp (`van-hoa-thiep`)

## Context & Entry

Phân hệ Văn Khấn, Văn Hóa & Tạo Thiệp (`app.lunaya.lichviet` v1.0.16) cung cấp kho nội dung truyền thống (văn khấn, văn tế, Kinh Pháp Cú, danh ngôn, lời chúc, kiến thức lịch pháp) và studio thiết kế/xuất ảnh thiệp chúc mừng & thẻ đếm ngược.

### Routes (`app.lunaya.calendar.ui.nav.*`) & UI Screens
- `VanKhanDestination` → `ui.vankhan/VanKhanScreen.kt`: Thư viện văn khấn mẫu theo dịp lễ (`DipKhan.kt`, `KhanMau.kt`) và danh sách bài khấn cá nhân.
- `VanKhanEditDestination` → `ui.vankhan/PrayerEditScreen.kt`: Tạo, chỉnh sửa, sắp xếp (`sort_order`) và xóa bài văn khấn cá nhân.
- `VanTeDestination` → `ui.vante/VanTeScreen.kt`: Thư viện văn tế cổ truyền, có chú thích (`vante_chu_thich`), đọc thành tiếng (TTS) và liên kết chéo sang Tử vi năm (`vante_mo_tu_vi`).
- `LoiPhatDayDestination` → `ui.phatday/LoiPhatDayScreen.kt`, `DhammapadaShareSheet.kt`: Kinh Pháp Cú (`PhapCuTables.kt`, `CauPhapCu`) và xuất thẻ ảnh (`DhammapadaSharePreview`, `DhammapadaVerseCard`).
- `QuotesDestination` → `ui.quotes/QuotesScreen.kt`, `CalligraphySheet.kt`: Kho 350 danh ngôn/ca dao tục ngữ (`QuoteSearchIndex`, `QuoteFavorites`, `QuoteTopics.kt`, `QuoteText.kt`), chia sẻ ảnh thư pháp.
- `LoiChucDestination` → `ui.loichuc/GreetingsScreen.kt`: Kho lời chúc phân loại theo dịp, đối tượng và giọng điệu (`Greetings`, `GreetingBatch`).
- `KienThucDestination` → `ui.kienthuc/KnowledgeScreen.kt`: Chuyên mục kiến thức lịch pháp, phong tục, tiết khí.
- `CardHubDestination` → `ui.card/CardHubScreen.kt`: Trung tâm tạo thiệp chúc mừng / bưu thiếp.
- `CardMakerDestination` → `ui.card/CardMakerScreen.kt` (`GreetingCard.kt`, `CardTemplates.kt`, `CardPalettes.kt`, `CardLookPicker`, `CardBackArt.kt`): Studio thiết kế thiệp (mẫu, ảnh cá nhân, font, màu, tranh ngày lễ, AI gợi ý lời chúc).
- `CountdownCardDestination` → `ui.card/CountdownCardScreen.kt`: Tạo và xuất ảnh thẻ đếm ngược sự kiện (`CountdownCardSubject`).

### Tích hợp nền tảng, Bridges & Endpoints
- **CDN Tranh thiệp**: `https://art.vanvolabs.com/v1/` (dùng chung gốc URL với Cụm 7) — tải tranh 8 phong cách × 39 ngày lễ qua `CardArtStore` (`domain.art`).
- **AI Proxy**: `https://lunaya-ai-proxy.unfreezehq.workers.dev` (suy luận dùng chung `AiClient` với Cụm 4) cho tính năng gợi ý lời chúc (`card_ai_open`, `card_ai_greetings`, `card_ai_tone_of`, `card_ai_again`).
- **Firebase Firestore**: `RemotePrayerStore_ios.kt` / `PrayerSyncService` thông qua Swift bridge `FirestoreBridgeImpl` để đồng bộ bảng `prayer` hai chiều; sao lưu cục bộ qua `PrayerBackupAdapter` (`.lunayabackup`).
- **iOS Speech (TTS)**: `Speaker_ios.kt` (`Speaker_iosKt`, `AVSpeechSynthesizer`) đọc bài văn tế.
- **iOS Share Sheet**: `ShareSheet_ios.kt` (`IosShareSheet.shareImage` → `UIActivityViewController`) chia sẻ ảnh thiệp, thư pháp, Kinh Pháp Cú, thẻ đếm ngược.
- **Deep Link**: `lunaya://tool/quotes` mở nhanh kho danh ngôn.

## Workflow & Rules

### 1. Nạp dữ liệu tĩnh (`StaticContentRepository`)
- Sử dụng các coroutine chuyên biệt: `$quotesCOROUTINE$12`, `$holidayQuotesCOROUTINE$13`, `$browsableQuotesCOROUTINE$14`, `$vanTeCOROUTINE$15`, `$prayerTemplatesCOROUTINE$17`, `$quoteOfDayCOROUTINE$25`, `$holidayQuoteOfDayCOROUTINE$26`.
- Dữ liệu mẫu văn khấn (`KhanMau.kt`), văn tế (`VanTe`) và Kinh Pháp Cú (`PhapCuTables.kt`) được cung cấp qua `StaticContentRepository` / cấu trúc Kotlin nội bộ hoặc tệp `van_khan.json`, `van_te.json`.

### 2. Quản lý văn khấn cá nhân (`PrayerRepository`, `PrayerSyncService`)
- Lưu cục bộ trong SQLDelight bảng `prayer` với `sort_order` do người dùng sắp xếp và cờ soft-delete `deleted` (`0`/`1`) để đồng bộ xóa lên Firestore.
- Ghi nhận `updated_at` (epoch) làm mốc giải quyết đồng bộ hai chiều.

### 3. Đọc văn tế TTS (`Speaker_ios.kt`)
- Kiểm tra khả năng tổng hợp giọng nói tiếng Việt trên thiết bị iOS; nếu thiếu gói giọng nói tiếng Việt, hiển thị thông báo lỗi `vante_thieu_giong`.

### 4. Pipeline tạo, cache tranh & xuất ảnh thiệp (`CardMakerScreen` → `IosShareSheet`)
- **Quản lý cache tranh (`CardArtStore`, `CardArt.kt`)**: Kiểm tra file đã tải (`cached`, `cachedFile`, `presentFiles`), tải on-demand (`download`, `fetchFile`) theo hai biến thể bố cục `portrait` (khổ dọc) và `band` (dải ngang), và dọn rác các file không còn trong catalog (`deleteUnlisted`).
- **Ảnh cá nhân**: Chọn và cắt ảnh qua `CardPhotoCrop.kt` trước khi lưu vào `CardPhotoStore`.
- **Render offscreen**: Cây Compose được kết xuất qua `BakedDraw.kt` (`BakedDrawNode`, `BakedDrawElement`) thành bitmap phần mềm qua `SoftwareBitmap_ios.kt` (`SoftwareBitmap_iosKt`), sau đó chuyển sang `IosShareSheet.shareImage`.

## Data & State

### SQLDelight: Bảng `prayer`
```sql
CREATE TABLE prayer (
  id         TEXT    NOT NULL PRIMARY KEY,
  title      TEXT    NOT NULL,
  body       TEXT    NOT NULL,
  occasion   TEXT    NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted    INTEGER NOT NULL DEFAULT 0
);
```

### Tài nguyên JSON & Cấu trúc dữ liệu (`composeResources/.../files/`)
- **`van_khan.json`**: **8 danh mục** nghi lễ; mỗi danh mục có cấu trúc `{ id, ten, tenEn, bai: [...] }` chứa các bài văn khấn mẫu (`BaiKhanMau`, `NhomKhanMau`, `PhanKhan`).
- **`van_te.json`**: **3 mẫu** văn tế cổ truyền; mỗi mẫu có cấu trúc `{ id, title, body, notes }`.
- **`quotes.json`**: Mảng **350 phần tử** `{ id, text, author, source, topic }`.
  - Nguồn (`source`): `wikiquote-cadao` (202), `wikiquote` (76), `wikisource-thovan` (57), `hcm-toan-tap` (9), `app-cu` (6).
  - Chủ đề (`topic`): `ca-dao` (202), `cuoc-song` (82), `hoc-tap` (13), `tien-bac` (10), `lao-dong` (9), `dao-duc` (7), `gia-dinh` (7), `tinh-yeu` (5), `suc-khoe` (5), `thoi-gian` (4), `can-dam` (3), `thanh-cong` (1), `tinh-ban` (1), `que-huong` (1).
- **`holiday_quotes.json`**: `{ quotes: [...], holidays: { "<holidayId>": [quoteId, ...] } }` — **15 câu** trích dẫn kèm `citation` gắn với **49 mã ngày lễ**.
- **`card_art_catalog.json`**: `{ version: 1, baseUrl: "https://art.vanvolabs.com/v1/", items: [ { style, holiday, portrait: {file, sha256, bytes}, band: {file, sha256, bytes} } ] }`.
  - Tổng **312 mục** = **8 phong cách** (`dongho`, `lacquer`, `papercut`, `art_deco`, `stained_glass`, `mosaic`, `modern`, `embroidery`) × **39 ngày lễ** (`reunification`, `labour`, `double_fifth`, `mothers_day`, `fathers_day`, `vu_lan`, `national_day`, `vn_womens_day`, `kitchen_gods`, `lantern_festival`, `womens_day`, `hung_kings`, `childrens_day`, `mid_autumn`, `teachers_day`...); tổng dung lượng tải đầy đủ **66.92 MB**.
  - Thumbnail đóng gói sẵn: `files/card-art-thumbs/` (8 thư mục phong cách), `files/card-thumbs/` (61 ảnh mẫu).

### State Enums & DTOs
- **Lời chúc**: `GreetingOccasion`, `GreetingAudience`, `GreetingTone`.
- **Thiệp**: `CardKind`, `CardRatio`, `CardGroup`, `CardLookState`, `CardContent`, `CardTemplateUsage`, `CardSubject(title)`, `CountdownCardSubject(title)`, `CardOccasion(memorial)`.

## Open Questions

1. **Hàm chọn danh ngôn trong ngày (`quoteOfDay`, `holidayQuoteOfDay`)** *(cần dịch ngược)*: Chưa rõ cơ chế băm theo `julian_day` là xoay vòng deterministic theo modulo hay chọn ngẫu nhiên có seed.
2. **Payload AI gợi ý lời chúc (`card_ai_greetings`)** *(cần dịch ngược)*: Chưa xác định cấu trúc JSON request gửi từ `CardMakerScreen` qua `AiClient` tới `lunaya-ai-proxy.unfreezehq.workers.dev` (các trường dịp, đối tượng, giọng điệu) và cơ chế đếm quota.
3. **Độ phân giải xuất ảnh & giới hạn `CardPhotoCrop`** *(cần dịch ngược)*: Chưa rõ kích thước pixel đầu ra của từng `CardRatio` trong `BakedDraw` / `SoftwareBitmap_iosKt` và giới hạn dung lượng/kích thước ảnh cá nhân lưu trong `CardPhotoStore`.
