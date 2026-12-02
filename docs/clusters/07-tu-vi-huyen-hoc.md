# Cụm 7: Tử Vi, Chiêm Tinh & Huyền Học

> **Phạm vi & Phương pháp**: Phân tích tĩnh từ `sql.txt`, `utf16-full.txt`, `symbols-by-package.md`, `objc-shared-classes.txt`, `strings-vi-strings.tsv` và các tệp tài nguyên JSON/ảnh trong `Payload/Lunaya.app/compose-resources/.../files/`. Tách bạch rõ **Quan sát** (trực tiếp từ bằng chứng), **Suy luận** và **Chưa rõ** (cần dịch ngược thân hàm arm64).

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 7 gom 8 công cụ tử vi, chiêm tinh và bói toán/tra cứu dân gian:
1. **Lá số Tử Vi (`LaSoDestination`)**: An sao 12 cung theo ngày giờ sinh (`tool_la_so_hint`: *"An sao 12 cung theo ngày giờ sinh"*), hỗ trợ xem thông tin từng cung (`PalacePanel`, `BanCo.kt`) và đại vận/tiểu vận (`TuViPeriods`).
2. **Tử Vi Năm / Cửu Diệu (`HoroscopeDestination`)**: Xem sao chiếu mệnh, hạn và tam tai theo năm sinh, giới tính (`Nam`/`Nữ`), tuổi mụ và tuổi dương (`horoscope_age`: *"Tuổi mụ %1$d · tuổi dương %2$d"*).
3. **12 Cung Hoàng Đạo (`ZodiacDestination`)**: Xác định cung theo ngày sinh dương lịch kèm luận giải theo sách cổ *Tetrabiblos* của Ptolemy (`zodiac_hint`: *"Cung của bạn theo ngày sinh, kèm luận giải theo Tetrabiblos"*), hỗ trợ đổi ngày sinh và xem cả 12 cung (`zodiac_all`).
4. **Tarot (`TarotDestination`, `TarotCardDestination`, `TarotHistoryDestination`)**: Trải bài 1 lá (`tarot_trai_mot`) hoặc 3 lá (`tarot_trai_ba`: *QUÁ KHỨ / HIỆN TẠI / TƯƠNG LAI*), có lá xuôi và lá ngược (`tarot_nghia_xuoi` / `tarot_nghia_nguoc`), bộ mặc định Rider–Waite 1909 (`tool_tarot_hint`: *"Lá bài của ngày · bộ Rider–Waite 1909"*), cho phép tải thêm 4 bộ bài nghệ thuật khác và lưu lịch sử vào SQLite.
5. **Bói Bài Tây (`PlayingCardsDestination`, `PlayingCardsHistoryDestination`)**: Bói 52 lá bài tây (trải 1 lá hoặc 3 lá), dùng chung bảng `tarot_draw` với dải `kieu_trai` tách biệt (`101 / 103`), hỗ trợ tải thêm 15 bộ bài theo phong cách/dịp lễ.
6. **Gieo Quẻ Kinh Dịch (`GieoQueDestination`)**: Mô phỏng gieo 3 đồng xu × 6 lần để lập quẻ trong 64 quẻ Kinh Dịch (`tool_gieo_que_hint`: *"Ba đồng xu, sáu lần · 64 quẻ Kinh Dịch"*).
7. **Thần Số Học (`ThanSoHocDestination`)**: Tính các chỉ số từ ngày sinh và họ tên (Đường đời, Sứ mệnh/Biểu đạt, Linh hồn, Nhân cách, Số chủ đạo, Năm/Tháng/Ngày cá nhân, Nợ nghiệp, Đỉnh cao, Thử thách, Mũi tên, Số thiếu/lặp, Biểu đồ ngày sinh `BirthChartGrid`).
8. **Tướng Tay (`TuongTayDestination`) & Giải Mộng (`GiaiMongDestination`)**: Tra cứu chỉ tay, gò bàn tay, hình dáng bàn tay kèm sơ đồ vẽ tay (`PalmMap` trong `BanTayVe.kt`) và từ điển điềm mộng tuyển chọn theo Chu Công giải mộng (`tool_giai_mong_hint`).

**Suy luận / Edge cases**:
- Chưa có ngày sinh trong hồ sơ: màn hình Tử vi năm (`horoscope_need_birth`) và Cung hoàng đạo yêu cầu nhập/chọn ngày sinh (`ChartBirthDate.kt`, `HoSoCuaToi.kt`).
- Lịch sử Tarot và Bài Tây chia sẻ bảng `tarot_draw` nhưng **xóa lịch sử độc lập** (`bai_tay_history_clear_confirm`: *"Lịch sử Tarot và lá của hôm nay không bị ảnh hưởng"*).

---

## 2. Kiến trúc kỹ thuật

### 2.1. Packages & Thành phần chính
**Quan sát** từ `symbols-by-package.md` và `objc-shared-classes.txt`:

| Phân hệ | UI Package / Files | Domain / Data Classes |
|---|---|---|
| Lá số Tử Vi | `ui.laso` (`LaSoScreen.kt`, `BanCo.kt`: `PalaceBoard`, `PalaceCell`, `CenterBlock`) | `TuViChart`, `TuViPeriods`, `TuViSao` (`TuViSao.Nhom`), `ChartBirthDate.kt` |
| Tử Vi Năm & Hoàng Đạo | `ui.horoscope` (`HoroscopeScreen.kt`, `ZodiacScreen.kt`) | `CuuDieuKt`, `CungHoangDao`, `CungHoangDaoLuanKt`, `ZodiacIconStylesKt`, `ZodiacRasterKt` |
| Tarot & Bộ bài | `ui.tarot` (`TarotScreen.kt`, `TarotCardScreen.kt`, `TarotHistoryScreen.kt`, `TarotDeckPicker.kt`, `DeckDownloads.kt`, `CardBack.kt`, `NacreParts.kt`) | `Tarot`, `TarotState`, `TarotHistoryRepository`, `DeckCatalog`, `DeckStore`, `TarotDrawQueries` |
| Bói Bài Tây | `ui.baitay` (`BaiTayScreen.kt`, `BaiTayStrings.kt`, `FestivalHutParts.kt`) | `BaiTay`, `PlayingCardDeck`, `LaBai` |
| Gieo Quẻ | `ui.gieoque` (`GieoQueScreen.kt`, `DongXu.kt`, `TrigramArt.kt`, `LacquerParts.kt`) | `Quai` |
| Thần Số Học | `ui.thansohoc` (`ThanSoHocScreen.kt`, `BrocadeBand.kt`) | `ThanSoHoc`, `NumerologyMeaningsKt` |
| Tướng Tay & Giải Mộng | `ui.tuongtay` (`TuongTayScreen.kt`, `BanTayVe.kt`), `ui.giaimong` (`DreamDictionaryScreen.kt`, `PuppetParts.kt`) | `TuongTay`, `MucTuongTay`, `TuongTayTablesKt`, `GiaiMong`, `GiaiMongTablesKt` |

### 2.2. Luồng dữ liệu Tarot / Bài Tây & Tải bộ bài từ xa

```mermaid
flowchart LR
    UI["TarotScreen / BaiTayScreen"] --> TS["TarotState (Seed & Lật bài)"]
    TS --> REPO["TarotHistoryRepository"]
    REPO --> DB[("SQLDelight: tarot_draw")]
    UI --> DP["TarotDeckPicker / rememberUsableDeck"]
    DP --> DS["DeckStore"]
    DS --> CAT["deck_catalog.json (19 decks)"]
    DS -- "Thiếu file / tải nền" --> CDN["art.vanvolabs.com/v1/"]
    DS -- "Mặc định offline" --> BUNDLE["composeResources/files/tarot & baitay/classic"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Bảng SQLDelight: `tarot_draw`
**Quan sát** từ `sql.txt` (dòng 1191–1205, 1284):

```sql
CREATE TABLE tarot_draw (
    -- `<ngày Julius>:<kiểu trải>:<vị trí>` — một lá là một dòng. Khoá gộp ba phần thay vì id
    -- tự tăng: rút lại đúng lá ấy trong cùng ngày là **ghi đè**, không phải thêm dòng mới.
    id         TEXT    NOT NULL PRIMARY KEY,
    julian_day INTEGER NOT NULL,
    -- 1 = tarot một lá · 3 = tarot ba lá · 101 / 103 = bói bài tây.
    -- ⚠️ Dải `1xx` là cách phân biệt HAI BỘ BÀI trong cùng một bảng.
    kieu_trai  INTEGER NOT NULL,
    vi_tri     INTEGER NOT NULL,          -- 0-based; trải ba lá là quá khứ/hiện tại/tương lai
    slug       TEXT    NOT NULL,          -- khớp `LaBai.slug`, ví dụ `major_03_empress`
    reversed   INTEGER NOT NULL DEFAULT 0,
    drawn_at   INTEGER NOT NULL           -- epoch millis, để sắp trong cùng một ngày
);
CREATE INDEX tarot_draw_day_idx ON tarot_draw(julian_day DESC);
```

Các truy vấn quan sát được trong `sql.txt`:
- Lọc lịch sử tách biệt theo dải `WHERE kieu_trai BETWEEN ? AND ?` (ví dụ `1..3` cho Tarot, `101..103` cho Bài Tây).
- Truy vấn theo ngày: `WHERE julian_day = ? ORDER BY kieu_trai, vi_tri`.
- Ghi đè deterministic theo khóa gộp 3 phần: `INSERT OR REPLACE INTO tarot_draw(...)`.

### 3.2. Tài nguyên JSON tĩnh (`composeResources/.../files/`)

1. **`deck_catalog.json`** (Quan sát):
   - Schema: `{ "version": 1, "baseUrl": "https://art.vanvolabs.com/v1/", "decks": [ { "id": string, "files": [ { "name": string, "file": "<sha256>.webp", "sha256": string, "bytes": int } ], "borrowed": [] } ] }`.
   - Số lượng: **19 bộ bài**:
     - **4 bộ Tarot** (mỗi bộ 78 lá): `tarot/lacquer` (4.72 MB), `tarot/flat` (2.03 MB), `tarot/dongho` (5.17 MB), `tarot/silk` (2.29 MB).
     - **15 bộ Bài Tây** (mỗi bộ 53 file — 52 lá + lá phụ/joker, ~0.87–1.24 MB/bộ): `baitay/art_deco`, `children`, `christmas`, `dongho`, `double_fifth`, `flowers`, `halloween`, `hung_kings`, `mid_autumn`, `national`, `teachers`, `tet`, `traditional`, `valentine`, `vu_lan`.
   - Bộ mặc định có sẵn trong gói IPA: `files/tarot/` (78 file `.webp`), `files/baitay/classic/` (52 file `.webp`), `files/card-backs/` (12 file `.webp`), `files/deck-thumbs/` (19 ảnh xem trước), `files/zodiac/` (264 file `.webp`).

2. **`numerology_meanings.json`** (Quan sát):
   - Object khóa là **17 con số**: `1..9, 10, 11, 13, 14, 16, 19, 22, 33` (bao gồm Master Numbers `11, 22, 33` và Karmic Debt `13, 14, 16, 19`).
   - Mỗi mục có `{ "keywords": { "vi": ..., "en": ... }, "text": { "vi": ..., "en": ... } }`.

3. **`numerology_readings.json`** (Quan sát):
   - Object gồm **18 nhóm luận giải** song ngữ (`vi`, `en`): `lifePath`, `rulingNumber`, `expression`, `soulUrge`, `personality`, `birthday`, `personalYear`, `personalMonth`, `personalDay`, `lifeCycle`, `karmicDebt` (`13,14,16,19,intro`), `attitude`, `maturity`, `pinnacle`, `challenge` (`0..9`), `arrow` (`intro`, `123-empty`, `123-full`, `147-full`, `159-full`...), `missingDigit` (`1..9`), `repeatedDigit` (`intro`, `1-2`, `1-3`...).

### 3.3. DTOs nội bộ quan sát trong `utf16-full.txt`
- `TuViChart.Chart(lifePalace=..., bodyPalace=..., phase=..., stars=..., palaceNames=...)`
- `MucTuongTay(slug=..., tuong=..., tuongEn=...)`, `CungTay(slug=..., chuVe=..., chuVeEn=...)`, `VanChinh(slug=...)`
- `DeckProgress(done=...)`, `LaBai(slug=...)`

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

1. **Tử Vi (`TuViChart`, `TuViSao`, `TuViPeriods`)** — **Quan sát** (`utf16-full.txt` dòng 88625–88753):
   - Ràng buộc Cục: `"số cục phải là 2..6, nhận "` (Thủy nhị, Mộc tam, Kim tứ, Thổ ngũ, Hỏa lục).
   - Kiểm tra Nạp Âm: `"nạp âm không hợp lệ: can= ... chi="`.
   - 12 Cung đầy đủ: `Mệnh, Phụ mẫu, Phúc đức, Điền trạch, Quan lộc, Nô bộc, Thiên di, Tật ách, Tài bạch, Tử tức, Thê thiếp, Huynh đệ`.
   - Hệ thống sao đầy đủ: 14 Chính tinh (*Tử vi, Liêm trinh, Thiên đồng, Vũ khúc, Thái dương, Thiên cơ, Thiên phủ, Thái âm, Tham lang, Cự môn, Thiên tướng, Thiên lương, Thất sát, Phá quân*), Tứ Hóa (*Hóa lộc, Hóa quyền, Hóa khoa, Hóa kỵ*), Vòng Tràng Sinh (*Tràng sinh, Mộc dục, Quan đới, Lâm quan, Đế vượng, Bệnh, Tuyệt, Dưỡng...*), Vòng Bác Sỹ (12 sao), Vòng Thái Tuế (12 sao), Lục Cát/Lục Sát (*Văn xương, Văn khúc, Tả phù, Hữu bật, Thiên khôi, Thiên việt, Lộc tồn, Kình dương, Đà la, Địa kiếp, Địa không, Hỏa tinh, Linh tinh*) và hàng loạt phụ tinh (*Thiên hình, Thiên riêu, Hồng loan, Thiên hỷ, Đào hoa, Cô thần, Quả tú, Thiên mã, Thiên thương, Thiên sứ...*).
   - **Chưa rõ**: Công thức an sao chi tiết theo Can Chi giờ/ngày/tháng/năm và cách tính đại vận/tiểu vận trong `TuViPeriods`.

2. **Thần Số Học (`ThanSoHoc`)** — **Quan sát**:
   - Có hàm `stageAges` và `shownValue` (`ThanSoHocScreen.kt:478-482`), cho thấy tính 4 giai đoạn đỉnh cao/thử thách theo tuổi.
   - Ghi nhận rõ quy tắc số bậc thầy trong `numerology_meanings.json["11"]`: *"11 là số bậc thầy: theo truyền thống, phép cộng dừng ở đây, không rút tiếp về 2"*.
   - **Chưa rõ**: Bảng quy đổi chữ cái tiếng Việt có dấu sang số (Pythagoras) và quy tắc giữ/rút gọn `rulingNumber` (chỉ có khóa `2..11, 22` trong `numerology_readings.json`, không có `1`).

3. **Tarot & Bài Tây (`TarotState`, `tarot_draw`)** — **Quan sát**:
   - `TarotState` có các coroutine/flow `laMotLaDaLat`, `capNhatHat`, `hatHienTai`, `hatDaDat`, `giaiLich` — **Suy luận**: sử dụng "hạt" (seed) lưu trạng thái để cố định kết quả lá bài trong ngày hoặc đồng bộ với Widget (`widget_tarot_da_lat`, `widget_baitay_da_lat`).
   - Khóa chính `id = "<julian_day>:<kieu_trai>:<vi_tri>"` đảm bảo rút lại cùng vị trí trong ngày sẽ ghi đè thay vì tạo bản sao.

4. **Tướng Tay (`TuongTayTablesKt`) & Giải Mộng (`GiaiMongTablesKt`)** — **Quan sát**:
   - Dữ liệu tướng tay và giải mộng được **nhúng trực tiếp dưới dạng bảng Kotlin** (`*TablesKt`) trong binary (ví dụ các mục `ban-tay`, `long-tay`, `duong-van`, `xuong-sac` như `tay-buong-qua-goi`, `nguoi-nho-tay-to`, `tay-day-ngay-ngan`...) kèm bản dịch tiếng Anh (`tuongEn`, `chuVeEn`), không dùng file JSON rời.

---

## 5. Tích hợp ngoài / nền tảng

- **CDN tải bộ bài (`DeckStore`)**: Tải ảnh `.webp` theo tên hash SHA-256 từ `https://art.vanvolabs.com/v1/` dựa trên `deck_catalog.json`, kiểm tra tiến độ qua `DeckProgress(done=...)` và khóa đồng thời bằng mutex (`withLock`).
- **WidgetKit**: Widget hiển thị trạng thái đã rút/chưa rút bài hôm nay (`widget_tarot_chua_lat`, `widget_baitay_chua_lat`).
- **Chia sẻ**: `ShareSignDialog` trong `ZodiacScreen.kt` cho phép chia sẻ thẻ Cung Hoàng Đạo.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Dịch ngược thuật toán `TuViChart` & `TuViPeriods`**: Xác minh quy tắc an Tử Vi theo Ngũ Hành Cục, an Tứ Hóa theo Thiên Can năm sinh (trường phái Bắc Phái hay Nam Phái/Việt Nam) và cách tính tuổi khởi Đại Vận.
2. **Dịch ngược `TarotState.capNhatHat`**: Xác định cách sinh seed (ngẫu nhiên thuần túy hay dựa trên `julian_day` + `hat`) và cơ chế đồng bộ `tarot_draw` với `WidgetPayloadPublisher`.
3. **Kiểm tra `ThanSoHoc`**: Xác định cách xử lý chữ cái tiếng Việt (bỏ dấu trước khi quy đổi Pythagoras hay giữ nguyên) và công thức tính `rulingNumber` vs `lifePath`.
