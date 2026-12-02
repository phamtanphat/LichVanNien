# Cụm 8: Văn Khấn, Văn Hóa, Danh Ngôn & Tạo Thiệp

> **Phạm vi & Phương pháp**: Phân tích tĩnh từ `sql.txt`, `utf16-full.txt`, `objc-shared-classes.txt`, `strings-vi-strings.tsv`, và các tệp tài nguyên `quotes.json`, `holiday_quotes.json`, `card_art_catalog.json` trong `Payload/Lunaya.app/compose-resources/.../files/`. Tách bạch rõ **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 8 phục vụ các nội dung văn hóa truyền thống, trích dẫn hàng ngày và studio thiết kế thiệp chia sẻ:
1. **Văn khấn (`VanKhanDestination`, `VanKhanEditDestination`)**: Cung cấp thư viện bài văn khấn mẫu phân nhóm theo dịp lễ (`DipKhan`, `NhomKhanMau`, `BaiKhanMau`) và cho phép người dùng tạo, chỉnh sửa, sắp xếp (`sort_order`) các bài văn khấn cá nhân lưu trong SQLite (`prayer`) và đồng bộ đám mây.
2. **Văn tế (`VanTeDestination`)**: Thư viện bài văn tế cổ truyền, hỗ trợ đọc văn bản thành tiếng (TTS qua `Speaker_ios.kt`), có chú thích (`vante_chu_thich`) và liên kết chéo sang Tử vi năm (`vante_mo_tu_vi`: *"Tìm sao hạn và cách giải? Mở Tử vi năm →"*).
3. **Lời Phật dạy / Kinh Pháp Cú (`LoiPhatDayDestination`)**: Hiển thị các câu Kinh Pháp Cú (`CauPhapCu`) và hỗ trợ xuất/chia sẻ thẻ ảnh (`DhammapadaSharePreview`, `DhammapadaVerseCard`).
4. **Danh ngôn (`QuotesDestination`)**: Kho danh ngôn & ca dao tục ngữ (350 câu trong `quotes.json`), hỗ trợ tìm kiếm toàn văn (`QuoteSearchIndex`), lọc theo chủ đề (`QuoteTopic`), đánh dấu yêu thích (`QuoteFavorites`) và chia sẻ dạng thư pháp (`CalligraphySheet`).
5. **Lời chúc (`LoiChucDestination`)**: Kho lời chúc phân theo dịp (`GreetingOccasion`), đối tượng (`GreetingAudience`) và giọng điệu (`GreetingTone`), đồng thời tích hợp tính năng AI gợi ý lời chúc trong màn tạo thiệp (`card_ai_greetings`: *"Gợi lời chúc"*, `card_ai_tone_of`: *"giọng %1$s"*).
6. **Kiến thức (`KienThucDestination`)**: Chuyên mục kiến thức lịch pháp, phong tục, tiết khí (`KnowledgeScreen.kt`).
7. **Studio Thiệp & Đếm ngược (`CardHubDestination`, `CardMakerDestination`, `CountdownCardDestination`)**:
   - Tạo thiệp chúc mừng (`CardKind`) hoặc thẻ đếm ngược sự kiện (`CountdownCardSubject`).
   - Chọn mẫu thiết kế (`CardTemplate`: *Bong bóng, Chữ to, Mai đào, Thư pháp, Lịch bàn, Vẽ tay, Truyện tranh, Thú cute...*), nhóm đối tượng (*Ông bà, Trang trọng, Vui nhộn, Ngày lễ, Trẻ em, Công sở, Teen*), bảng màu (`CardPalettes`), hoặc dùng ảnh cá nhân (`CardPhotoStore`, cắt ảnh `CardPhotoCrop`).
   - Tải và áp dụng **8 phong cách tranh nghệ thuật** cho 39 ngày lễ (`card_art_catalog.json`), sau đó render thành bitmap và chia sẻ qua iOS Share Sheet (`IosShareSheet`).

---

## 2. Kiến trúc kỹ thuật

### 2.1. Packages & Thành phần chính
**Quan sát** từ `app-logic.md`, `objc-shared-classes.txt` và `utf16-full.txt`:

| Phân hệ | UI Package / Screens | Domain / Data / Platform |
|---|---|---|
| Văn khấn & Văn tế | `ui.vankhan` (`VanKhanScreen.kt`, `PrayerEditScreen.kt`), `ui.vante` (`VanTeScreen.kt`) | `PrayerRepository`, `PrayerSyncService`, `PrayerBackupAdapter`, `RemotePrayerStore`, `KhanMauKt`, `DipKhan`, `VanTe`, `Speaker_iosKt` |
| Phật dạy & Danh ngôn | `ui.phatday` (`LoiPhatDayScreen.kt`, `DhammapadaShareSheet.kt`), `ui.quotes` (`QuotesScreen.kt`, `CalligraphySheet.kt`) | `PhapCuTablesKt`, `Quote`, `QuoteSearchIndex`, `QuoteFavorites`, `QuoteTopicsKt`, `StaticContentRepository` |
| Lời chúc & Kiến thức | `ui.loichuc` (`GreetingsScreen.kt`), `ui.kienthuc` (`KnowledgeScreen.kt`) | `Greetings`, `GreetingTone`, `GreetingOccasion`, `GreetingAudience`, `GreetingBatch` |
| Thiệp & Render ảnh | `ui.card` (`CardHubScreen.kt`, `CardMakerScreen.kt`, `CountdownCardScreen.kt`, `CardTemplates.kt`, `CardPalettes.kt`, `CardLookPicker`) | `domain.art`: `CardArtStore`, `CardArtSource`, `CardPhotoStore`, `CardTemplateUsage`, `BakedDrawKt`, `SoftwareBitmap_iosKt`, `IosShareSheet` |

### 2.2. Pipeline tạo & chia sẻ thiệp (`CardMaker` → `IosShareSheet`)

```mermaid
flowchart LR
    U["Người dùng chọn mẫu / lời chúc / ảnh"] --> CM["CardMakerScreen / CountdownCardScreen"]
    CM -->|"Tranh ngày lễ"| CAS["CardArtStore (card_art_catalog.json)"]
    CAS -->|"Tải on-demand"| CDN["art.vanvolabs.com/v1/"]
    CM -->|"Ảnh cá nhân"| CPS["CardPhotoStore + CardPhotoCrop"]
    CM -->|"Render offscreen"| BD["BakedDrawNode + SoftwareBitmap_iosKt"]
    BD --> SS["IosShareSheet.shareImage (UIActivityViewController)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Bảng SQLDelight: `prayer`
**Quan sát** từ `sql.txt`:

```sql
CREATE TABLE prayer (
  id TEXT NOT NULL PRIMARY KEY,
  title TEXT NOT NULL,
  body TEXT NOT NULL,
  occasion TEXT NOT NULL DEFAULT '',
  sort_order INTEGER NOT NULL DEFAULT 0,
  updated_at INTEGER NOT NULL,
  deleted INTEGER NOT NULL DEFAULT 0
);
```
- Hỗ trợ soft-delete (`deleted`), sắp xếp thủ công (`sort_order`), đồng bộ 2 chiều lên Firestore (`PrayerSyncService` + `RemotePrayerStore`) và sao lưu vào `.lunayabackup` (`PrayerBackupAdapter`).

### 3.2. Tài nguyên JSON tĩnh (`composeResources/.../files/`)

1. **`quotes.json`** (Quan sát):
   - Mảng **350 phần tử**. Schema:
     ```json
     {
       "id": 2041860498,
       "text": "Uốn cây từ thuở còn non. Dạy con từ thuở con còn ngây thơ.",
       "author": "Tục ngữ Việt Nam",
       "source": "app-cu",
       "topic": "cuoc-song"
     }
     ```
   - Phân bố nguồn (`source`): `wikiquote-cadao` (202), `wikiquote` (76), `wikisource-thovan` (57), `hcm-toan-tap` (9), `app-cu` (6).
   - Phân bố chủ đề (`topic`): `ca-dao` (202), `cuoc-song` (82), `hoc-tap` (13), `tien-bac` (10), `lao-dong` (9), `dao-duc` (7), `gia-dinh` (7), `tinh-yeu` (5), `suc-khoe` (5), `thoi-gian` (4), `can-dam` (3), `thanh-cong` (1), `tinh-ban` (1), `que-huong` (1).

2. **`holiday_quotes.json`** (Quan sát):
   - Object `{ "quotes": [...], "holidays": { "<holidayId>": [quoteId, ...] } }`.
   - Gồm **15 câu** trích dẫn gắn với **49 mã ngày lễ**, mỗi câu có thêm trường `citation` (ví dụ trích *Kho tàng tục ngữ người Việt*, NXB Văn hoá).

3. **`card_art_catalog.json`** (Quan sát):
   - Schema: `{ "version": 1, "baseUrl": "https://art.vanvolabs.com/v1/", "items": [ { "style": string, "holiday": string, "portrait": { "file": "<sha256>.webp", "sha256": string, "bytes": int }, "band": { "file": "<sha256>.webp", "sha256": string, "bytes": int } } ] }`.
   - Tổng cộng **312 mục** = **8 phong cách** (`dongho`, `lacquer`, `papercut`, `art_deco`, `stained_glass`, `mosaic`, `modern`, `embroidery`) × **39 ngày lễ** (`reunification`, `labour`, `double_fifth`, `mothers_day`, `fathers_day`, `vu_lan`, `national_day`, `vn_womens_day`, `kitchen_gods`, `lantern_festival`, `womens_day`, `hung_kings`, `childrens_day`, `mid_autumn`, `teachers_day`...).
   - Tổng dung lượng tải về đầy đủ (cả `portrait` và `band`): **66.92 MB**.
   - Ảnh thumbnail xem trước được đóng gói sẵn trong IPA: `files/card-art-thumbs/` (8 thư mục phong cách) và `files/card-thumbs/` (61 ảnh mẫu).

### 3.3. DTOs & Trạng thái quan sát được
- `CardSubject(title=...)`, `CountdownCardSubject(title=...)`, `CardOccasion(memorial=...)`
- `CardLookState`, `CardContent`, `CardGroup`, `CardKind`, `CardRatio`, `CardTemplateUsage`
- `BaiKhanMau`, `NhomKhanMau`, `PhanKhan`, `VanTe`, `CauPhapCu`

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

1. **Nạp dữ liệu tĩnh qua `StaticContentRepository`** — **Quan sát** (`utf16-full.txt` dòng 60083–60102):
   - Các coroutine chuyên biệt: `$quotesCOROUTINE$12`, `$holidayQuotesCOROUTINE$13`, `$browsableQuotesCOROUTINE$14`, `$vanTeCOROUTINE$15`, `$prayerTemplatesCOROUTINE$17`, `$quoteOfDayCOROUTINE$25`, `$holidayQuoteOfDayCOROUTINE$26`.
   - **Suy luận**: Vì `vanTe` và `prayerTemplates` (`KhanMau`) không có file `.json` rời trong `files/`, dữ liệu mẫu văn khấn và văn tế được biên dịch trực tiếp hoặc giải mã từ cấu trúc Kotlin nội bộ, tương tự `PhapCuTablesKt` (Kinh Pháp Cú).

2. **Quản lý bộ nhớ đệm tranh thiệp (`CardArtStore`)** — **Quan sát** (`utf16-full.txt` dòng 59715–59730):
   - Hỗ trợ kiểm tra file đã cache (`cached`, `cachedFile`, `presentFiles`), tải file (`download`, `fetchFile`) và dọn dẹp file không còn trong catalog (`deleteUnlisted`).
   - Mỗi mục tranh có 2 biến thể bố cục: `portrait` (khổ dọc) và `band` (dải ngang).

3. **Render thiệp & chia sẻ ảnh (`BakedDraw` + `SoftwareBitmap_iosKt`)** — **Quan sát**:
   - Sử dụng `BakedDrawNode` / `BakedDrawElement` để kết xuất (bake) cây Compose thành bitmap phần mềm (`SoftwareBitmap_iosKt`) trước khi chuyển sang `IosShareSheet.shareImage` xuất ra `UIActivityViewController` của iOS.
   - **Chưa rõ**: Độ phân giải pixel đầu ra của từng `CardRatio` khi xuất ảnh.

4. **AI gợi ý lời chúc & TTS** — **Quan sát**:
   - Màn tạo thiệp có nút `card_ai_open` (*"Gợi ý lời chúc"*), chọn giọng điệu (`card_ai_tone_of`) và tạo lại (`card_ai_again`). **Suy luận**: gọi qua `AiClient` tới proxy `lunaya-ai-proxy.unfreezehq.workers.dev` tương tự Cụm 4.
   - Văn tế dùng `Speaker_iosKt` (`AVSpeechSynthesizer` trên iOS) để đọc to bài tế; có thông báo lỗi nếu máy thiếu giọng đọc tiếng Việt (`vante_thieu_giong`).

---

## 5. Tích hợp ngoài / nền tảng

- **CDN tranh thiệp**: `https://art.vanvolabs.com/v1/` (dùng chung gốc URL với `deck_catalog.json` ở Cụm 7).
- **iOS Speech (`Speaker_ios.kt`)**: Đọc văn bản văn tế bằng bộ tổng hợp giọng nói iOS.
- **iOS Share Sheet (`ShareSheet_ios.kt` / `IosShareSheet`)**: Chia sẻ ảnh thiệp, ảnh thư pháp danh ngôn, ảnh Kinh Pháp Cú và thẻ đếm ngược.
- **Firebase Firestore (`RemotePrayerStore_ios.kt`)**: Đồng bộ bảng `prayer` (các bài văn khấn cá nhân).

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Cơ chế chọn danh ngôn trong ngày (`quoteOfDay` / `holidayQuoteOfDay`)**: Kiểm tra hàm băm theo `julian_day` để xem danh ngôn có lặp lại theo chu kỳ cố định hay ngẫu nhiên có seed.
2. **Prompt AI cho lời chúc (`card_ai_greetings`)**: Dịch ngược payload gửi từ `CardMakerScreen` sang `AiClient` để biết các tham số (dịp, đối tượng, giọng điệu) và giới hạn quota.
3. **Độ phân giải & giới hạn cắt ảnh (`CardPhotoCrop`)**: Kiểm tra kích thước tối đa khi lưu ảnh cá nhân vào `CardPhotoStore`.
