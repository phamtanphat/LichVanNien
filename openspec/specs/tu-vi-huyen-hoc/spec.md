# Tử Vi, Chiêm Tinh & Huyền Học (`tu-vi-huyen-hoc`)

## Context & Entry

Phân hệ Tử Vi, Chiêm Tinh & Huyền Học (`app.lunaya.lichviet` v1.0.16) gom 8 công cụ tử vi, chiêm tinh và tra cứu/bói toán dân gian, vận hành hoàn toàn offline với dữ liệu nhúng/JSON và tùy chọn tải thêm bộ bài từ CDN.

### Routes (`app.lunaya.calendar.ui.nav.*`) & UI Screens
- `LaSoDestination` → `ui.laso/LaSoScreen.kt`, `BanCo.kt` (`PalaceBoard`, `PalaceCell`, `CenterBlock`, `PalacePanel`): An sao 12 cung theo ngày giờ sinh, đại vận/tiểu vận.
- `HoroscopeDestination` → `ui.horoscope/HoroscopeScreen.kt`: Tử vi năm / Cửu Diệu (sao chiếu mệnh, hạn, tam tai theo năm sinh, giới tính `Nam`/`Nữ`, tuổi mụ/tuổi dương).
- `ZodiacDestination` → `ui.horoscope/ZodiacScreen.kt` (`ShareSignDialog`): 12 Cung Hoàng Đạo theo ngày sinh dương lịch, luận giải theo *Tetrabiblos* (Ptolemy), hỗ trợ xem cả 12 cung (`zodiac_all`).
- `TarotDestination` → `ui.tarot/TarotScreen.kt` (`TarotDeckPicker.kt`, `DeckDownloads.kt`, `CardBack.kt`, `NacreParts.kt`): Trải bài Tarot 1 lá (`tarot_trai_mot`) hoặc 3 lá (`tarot_trai_ba`: QUÁ KHỨ / HIỆN TẠI / TƯƠNG LAI), bộ mặc định Rider–Waite 1909 + 4 bộ tải thêm.
- `TarotCardDestination` → `ui.tarot/TarotCardScreen.kt`: Chi tiết nghĩa xuôi/ngược (`tarot_nghia_xuoi` / `tarot_nghia_nguoc`) của lá bài Tarot.
- `TarotHistoryDestination` → `ui.tarot/TarotHistoryScreen.kt`: Lịch sử trải bài Tarot.
- `BaiTayDestination` → `ui.baitay/BaiTayScreen.kt` (`BaiTayStrings.kt`, `FestivalHutParts.kt`): Bói 52 lá bài tây (trải 1 hoặc 3 lá) + 15 bộ bài tải thêm.
- `BaiTayHistoryDestination` → `ui.baitay/BaiTayScreen.kt`: Lịch sử bói Bài Tây.
- `GieoQueDestination` → `ui.gieoque/GieoQueScreen.kt` (`DongXu.kt`, `TrigramArt.kt`, `LacquerParts.kt`): Mô phỏng gieo 3 đồng xu × 6 lần lập 64 quẻ Kinh Dịch.
- `ThanSoHocDestination` → `ui.thansohoc/ThanSoHocScreen.kt` (`BrocadeBand.kt`, `BirthChartGrid`): Thần Số Học Pythagoras.
- `TuongTayDestination` → `ui.tuongtay/TuongTayScreen.kt` (`BanTayVe.kt`, `PalmMap`): Tra cứu chỉ tay, gò bàn tay, hình dáng bàn tay.
- `GiaiMongDestination` → `ui.giaimong/DreamDictionaryScreen.kt` (`PuppetParts.kt`): Từ điển giải mã giấc mơ (Chu Công giải mộng).

### Tích hợp nền tảng, IPC & Endpoints
- **CDN tài nguyên (`DeckStore`)**: `https://art.vanvolabs.com/v1/` — tải ảnh `.webp` theo hash SHA-256 cho 19 bộ bài (`deck_catalog.json`) và bộ icon hoàng đạo (`zodiac_catalog.json`).
- **WidgetKit (`LunayaWidget.appex`)**: Đồng bộ trạng thái đã rút/chưa rút bài hôm nay qua App Group (`WidgetPayloadPublisher` → `widget-data.json`, `WidgetKitBridgeImpl` Swift bridge; khóa UI `widget_tarot_da_lat`, `widget_tarot_chua_lat`, `widget_baitay_da_lat`, `widget_baitay_chua_lat`).
- **Chia sẻ hệ thống**: `ShareSignDialog` (`ZodiacScreen.kt`) xuất thẻ Cung Hoàng Đạo qua iOS Share Sheet (`ShareSheet_ios.kt`).

## Workflow & Rules

### 1. Tử Vi (`TuViChart`, `TuViPeriods`, `TuViSao`, `ChartBirthDate.kt`, `NgaySinhXem.kt`, `HoSoCuaToi.kt`)
- **Ràng buộc Cục**: Kiểm tra `"số cục phải là 2..6, nhận "` (Thủy nhị, Mộc tam, Kim tứ, Thổ ngũ, Hỏa lục).
- **Kiểm tra Nạp Âm**: Báo lỗi `"nạp âm không hợp lệ: can= ... chi="` nếu cặp Can–Chi không hợp lệ.
- **12 Cung & Hệ thống sao**: Đầy đủ 12 cung (`Mệnh`, `Phụ mẫu`, `Phúc đức`, `Điền trạch`, `Quan lộc`, `Nô bộc`, `Thiên di`, `Tật ách`, `Tài bạch`, `Tử tức`, `Thê thiếp`, `Huynh đệ`), 14 Chính tinh, Tứ Hóa, Vòng Tràng Sinh, Vòng Bác Sỹ (12 sao), Vòng Thái Tuế (12 sao), Lục Cát/Lục Sát và phụ tinh.
- **Thiếu ngày sinh**: Màn hình `HoroscopeScreen` (`horoscope_need_birth`) và `ZodiacScreen` yêu cầu nhập/chọn ngày sinh từ hồ sơ trước khi luận giải.

### 2. Tarot & Bói Bài Tây (`Tarot`, `TarotState`, `TarotHistoryRepository`, `DeckCatalog.kt`, `DeckStore`, `BaiTay`, `PlayingCardDeck.kt`)
- **Cơ chế Seed & Lật bài (`TarotState`)**: Quản lý trạng thái qua các coroutine/flow `laMotLaDaLat`, `capNhatHat`, `hatHienTai`, `hatDaDat`, `giaiLich` để cố định hoặc cập nhật kết quả rút bài trong ngày và đồng bộ Widget.
- **Ghi đè theo ngày**: Khóa chính bảng `tarot_draw` là `<julian_day>:<kieu_trai>:<vi_tri>`; dùng `INSERT OR REPLACE` nên rút lại cùng vị trí trong cùng ngày sẽ ghi đè bản ghi cũ.
- **Tách biệt Tarot & Bài Tây**: Dùng chung bảng `tarot_draw` nhưng phân biệt bằng dải `kieu_trai` (`1`/`3` cho Tarot; `101`/`103` cho Bài Tây). Xóa lịch sử Bài Tây (`bai_tay_history_clear_confirm`) chỉ xóa dải `101..103`, không ảnh hưởng Tarot và lá của hôm nay.
- **Tải bộ bài (`DeckStore`, `rememberUsableDeck`)**: Kiểm tra tiến độ `DeckProgress(done=...)`, khóa đồng thời bằng mutex (`withLock`), fallback về bộ mặc định đóng gói sẵn (`files/tarot/`, `files/baitay/classic/`) khi offline.

### 3. Thần Số Học (`ThanSoHoc`, `NumerologyMeanings.kt`)
- Tính chỉ số từ ngày sinh và họ tên: Đường đời (`lifePath`), Sứ mệnh (`expression`), Linh hồn (`soulUrge`), Nhân cách (`personality`), Số chủ đạo (`rulingNumber`), Năm/Tháng/Ngày cá nhân, Nợ nghiệp (`13, 14, 16, 19`), Đỉnh cao (`pinnacle`, tính qua `stageAges` và `shownValue`), Thử thách (`challenge`), Mũi tên (`arrow`), Số thiếu/lặp, Biểu đồ ngày sinh (`BirthChartGrid`).
- Quy tắc Master Number: `11`, `22`, `33` giữ nguyên không rút gọn tiếp (xác nhận tại `numerology_meanings.json["11"]`).

### 4. Tướng Tay (`TuongTay`, `TuongTayTables.kt`) & Giải Mộng (`GiaiMong`, `GiaiMongTables.kt`)
- Dữ liệu được biên dịch trực tiếp thành bảng Kotlin (`*TablesKt`) trong binary kèm bản dịch tiếng Anh (`tuongEn`, `chuVeEn`), không nạp từ JSON rời.

## Data & State

### SQLDelight: Bảng `tarot_draw` (`TarotDrawQueries`)
```sql
CREATE TABLE tarot_draw (
    id         TEXT    NOT NULL PRIMARY KEY, -- "<julian_day>:<kieu_trai>:<vi_tri>"
    julian_day INTEGER NOT NULL,
    kieu_trai  INTEGER NOT NULL,             -- 1/3 (Tarot), 101/103 (Bài Tây)
    vi_tri     INTEGER NOT NULL,             -- 0-based (0..2 cho trải 3 lá)
    slug       TEXT    NOT NULL,             -- khớp LaBai.slug (vd: major_03_empress)
    reversed   INTEGER NOT NULL DEFAULT 0,   -- 0 = xuôi, 1 = ngược
    drawn_at   INTEGER NOT NULL              -- epoch millis
);
CREATE INDEX tarot_draw_day_idx ON tarot_draw(julian_day DESC);
```
- Truy vấn chính: `WHERE kieu_trai BETWEEN ? AND ?` (tách Tarot `1..3` vs Bài Tây `101..103`), `WHERE julian_day = ? ORDER BY kieu_trai, vi_tri`.

### Tài nguyên JSON & Assets (`composeResources/.../files/`)
- **`tarot_meanings.json`**: 78 lá bài (588.7 KB), mỗi lá gồm 4 khóa (nghĩa/từ khóa xuôi–ngược & mô tả chi tiết cho 78 lá Rider–Waite).
- **`deck_catalog.json`**: `version: 1`, `baseUrl: "https://art.vanvolabs.com/v1/"`, **19 bộ bài** (`decks[]` với `id`, `files: [{name, file: "<sha256>.webp", sha256, bytes}]`, `borrowed: []`):
  - 4 bộ Tarot (78 lá/bộ): `tarot/lacquer` (4.72 MB), `tarot/flat` (2.03 MB), `tarot/dongho` (5.17 MB), `tarot/silk` (2.29 MB).
  - 15 bộ Bài Tây (53 file/bộ, ~0.87–1.24 MB): `baitay/art_deco`, `children`, `christmas`, `dongho`, `double_fifth`, `flowers`, `halloween`, `hung_kings`, `mid_autumn`, `national`, `teachers`, `tet`, `traditional`, `valentine`, `vu_lan`.
- **`zodiac_catalog.json`**: `version: 1`, `baseUrl: "https://art.vanvolabs.com/v1/"`, **264 file** ảnh `.webp` cho hệ thống Hoàng Đạo (`files/zodiac/`).
- **`numerology_meanings.json`**: Object gồm **17 khóa số** (`1..9, 10, 11, 13, 14, 16, 19, 22, 33`), mỗi mục `{ keywords: {vi, en}, text: {vi, en} }`.
- **`numerology_readings.json`**: Object gồm **18 nhóm luận giải** song ngữ (`vi`, `en`): `lifePath`, `rulingNumber` (`2..11, 22`), `expression`, `soulUrge`, `personality`, `birthday`, `personalYear`, `personalMonth`, `personalDay`, `lifeCycle`, `karmicDebt`, `attitude`, `maturity`, `pinnacle`, `challenge`, `arrow`, `missingDigit`, `repeatedDigit`.
- **Bundle mặc định offline**: `files/tarot/` (78 `.webp`), `files/baitay/classic/` (52 `.webp`), `files/card-backs/` (12 `.webp`), `files/deck-thumbs/` (19 ảnh), `files/zodiac/` (264 `.webp`).
- **DTOs chính**: `TuViChart.Chart(lifePalace, bodyPalace, phase, stars, palaceNames)`, `CuuDieuKt`, `CungHoangDao`, `CungHoangDaoLuanKt`, `Quai`, `LaBai(slug)`, `DeckProgress(done)`, `MucTuongTay(slug, tuong, tuongEn)`, `CungTay(slug, chuVe, chuVeEn)`, `VanChinh(slug)`.

## Open Questions

1. **Thuật toán an sao `TuViChart` & `TuViPeriods`** *(cần dịch ngược arm64)*: Chưa rõ công thức an 14 Chính tinh theo Ngũ Hành Cục, quy tắc an Tứ Hóa theo Thiên Can năm sinh (trường phái Bắc Phái hay Nam Phái/Việt Nam) và cách tính tuổi khởi Đại Vận/Tiểu Vận.
2. **Cơ chế sinh seed `TarotState.capNhatHat`** *(cần dịch ngược)*: Chưa xác minh seed được sinh ngẫu nhiên thuần túy hay băm từ `julian_day` + `hat`, và luồng gọi cụ thể tới `WidgetPayloadPublisher`.
3. **Quy đổi chữ cái tiếng Việt trong `ThanSoHoc`** *(cần dịch ngược)*: Chưa rõ hàm chuẩn hóa có bỏ dấu tiếng Việt trước khi quy đổi bảng Pythagoras hay giữ nguyên, và công thức phân biệt `rulingNumber` (không có số 1 trong JSON) với `lifePath`.
4. **Schema chi tiết 4 khóa của `tarot_meanings.json` & cấu trúc phân nhóm `zodiac_catalog.json`**: Cần kiểm tra trực tiếp tên 4 khóa trên từng object lá bài và quy ước đặt tên 264 file trong `zodiac_catalog.json`.
