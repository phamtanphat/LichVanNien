# Báo Cáo Kiểm Định Độ Tin Cậy (Trust Audit v3 — Đã Disassemble Mã Máy `arm64`) — `openspec/specs/`

- **Đối tượng đối chiếu**: `app.lunaya.lichviet` v1.0.16 (Build `498`) — [app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa](file:///Users/phatdroid94/Desktop/lich-van-nien/references/artifacts/app.lunaya.lichviet-1.0.16-eeveedecrypter.ipa)
- **Phương pháp kiểm chứng**:
  1. REA (`inspect-artifact`, `extract-artifact`, `inspect-plist`, `inspect-macho`, `inspect-native-dispatch-metadata`).
  2. Trích xuất toàn bộ 31 bảng SQLDelight, 19 tệp JSON, 49 theme JSON, `import-calendar.js`, `extract.actionsdata`, 291 selector ObjC (`otool -ov`), Swift field reflection (`__swift5_reflstr`) và 108k chuỗi UTF-16LE/ASCII.
  3. **Disassemble trực tiếp mã máy `arm64` (`xcrun objdump` + quét tham chiếu chéo `ADRP`/`ADD`/`BL` 64-bit trên `LC_FUNCTION_STARTS` gồm 120.364 hàm)** cho toàn bộ các điểm còn thiếu thuộc Nhóm 1 (E2EE, Firestore, Backup), Nhóm 2 (NoteFormat `fmt` v1, AI fallback) và Nhóm 3 (Lunar JDN, Gia phả, Live Activity, `PerfTier`).

---

## 1. Bảng Điểm Độ Tin Cậy Từng Cụm Spec (Sau Khi Đọc Mã Máy `arm64`)

| # | Cụm Spec (`openspec/specs/`) | Độ tin cậy | Bằng chứng đã xác thực (bao gồm địa chỉ hàm / hằng số `arm64`) | Phần còn lại chưa mở hết (chỉ là chi tiết phụ hoặc nằm trên server) |
|---|---|---|---|---|
| 1 | [tai-khoan-e2ee-sync-backup](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/tai-khoan-e2ee-sync-backup/spec.md) | **Cao** *(nâng từ TB)* | Xác thực byte-level: Firestore path `users/{uid}/keys/dek` (`0x10000f6bc`) & `users/{uid}/{collection}/{pathId}` (`0x10002f090`); `HKDF-SHA256` (`seed` 16B, `salt="lunaya/dek/v1/"+uid`, `info="lunaya/kek/v1"`, `len=32` @ `0x10192d318`); `KeyDoc` AAD `"lunaya/keys/dek\|v1\|"+uid+"\|"+kid` (`0x10192d178`); `AES-GCM` `nonce(12B)\|\|cipher\|\|tag(16B)` (`0x10192da38`) & record AAD `uid+"/"+collection+"\|e1\|"+pathId` (`0x10192a310`); `.lunayabackup` 29-byte header (`LUNAYABK` + `v=1` + BE32 `iterations` + 16B `salt`), mặc định **`600.000`** vòng PBKDF2 (`1..5.000.000`), trần **`16 MiB`** (`0x103ebee30`) | Chỉ còn Firestore Security Rules nằm phía server Firebase |
| 2 | [ghi-chu-memory-ai](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/ghi-chu-memory-ai/spec.md) | **Cao** *(nâng từ TB)* | Xác thực `fmt` v1 `{"v":1,"l":[...]}` với khóa `"t"`, `"h"`, `"c"`, `"s"` và 6 block (`"p"`, `"h1"`, `"h2"`, `"ul"`, `"ol"`, `"todo"`) + inline spans (`"b"`, `"i"`, `"u"`, `"s"`) (`0x10198c724..0x1019934b0`); xác thực 7 route AI & fallback `cbz` bỏ qua header `X-Firebase-AppCheck` khi token `null` (`0x1017c11d0`, `0x1017c2154`) | System prompt, model AI và hạn mức `X-Quota-Limit` nằm trên Cloudflare Worker server |
| 3 | [dong-bo-lich-ngoai](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/dong-bo-lich-ngoai/spec.md) | **Cao** | Toàn văn `import-calendar.js`, `ical.es5.min.cjs`, `timezones.json` (597), `vendor.json`, 3 bảng SQL, giới hạn `2 MiB` / `200000` steps | Không có rủi ro chặn triển khai |
| 4 | [he-sinh-thai-apple](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/he-sinh-thai-apple/spec.md) | **Cao** | 15 AppIntents (`extract.actionsdata`), App Group, `WidgetPayload` & `PrepActivityAttributes.ContentState(title, subtitle, done, total, next, startAt)` (`__swift5_reflstr`, `0x100021168`), StoreKit `donate.*` | Chu kỳ reload timeline chi tiết của `LunayaProvider` |
| 5 | [van-hoa-thiep](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/van-hoa-thiep/spec.md) | **Cao** | `quotes.json` (350), `holiday_quotes.json`, `van_khan.json` (8), `van_te.json` (3), `card_art_catalog.json` (312), bảng `prayer` | Tham số căn lề pixel nội bộ trong `BakedDraw` |
| 6 | [theme-engine](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/theme-engine/spec.md) | **Cao** | `slots.v2.json`, `theme-rules.json`, `builtin-index.json`, 49 theme JSON, `background_catalog.json`, 16 `CFBundleAlternateIcons` | Hệ số kẹp màu chi tiết trong `OkLab.kt` |
| 7 | [ha-tang-nen-tang](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/ha-tang-nen-tang/spec.md) | **Cao** | `AppModule`, `lunaya.db` v36, DataStore `NoBackup`, `StartGateStep` (4 bước), `StartupPhase` (5 mốc), và ngưỡng RAM `PerfTier.ios.kt` **`>= 3,5 GiB`** (`0x1029fe4b4..0x1029fe564`) | Công thức trọng số `FrequentTools` |
| 8 | [lich-van-nien](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/lich-van-nien/spec.md) | **Cao** *(nâng từ TB)* | `holidays.json`, `nhi_thap_bat_tu.json`, `sao_tot/xau.json`, luật Hiệp Kỷ/Lục Nhâm, miền `1900–2199`, và xác thực hằng số JDN **Fliegel–Van Flandern / Hồ Ngọc Đức** (`4800`, `153`, `365`, `-32045`, `-32083` @ `0x101a5f8f4`) | Cần chạy bộ test đối chiếu điểm Sóc/Tiết khí ở các năm biên khi tái tạo |
| 9 | [gia-pha](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/gia-pha/spec.md) | **Cao** *(nâng từ TB)* | 5 bảng `family_*`, 317 chuỗi xưng hô 3 miền, 17 `FamilyKinshipKind`, `BulkReminders`, và xác thực ngưỡng **`tuổi >= 60`** (`hưởng thọ` vs `hưởng dương`, giới hạn `120` tuổi @ `0x10219584c..0x102195c50`) | Ngưỡng pixel `FamilyPngTooLarge` và toạ độ đa thê trong `LayoutFamilyGraph` |
| 10 | [su-kien-ke-hoach](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/su-kien-ke-hoach/spec.md) | **Trung bình - Cao** | 15 bảng SQLDelight + view `event_meta_full`, `plan_templates.json` (11 mẫu), selector `AlarmKit`/`PrepActivity`, link `lunaya.vanvolabs.com/e` | Quy ước fallback sự kiện lặp âm lịch vào tháng nhuận / ngày 30 thiếu trong `EventOccurrencesKt` |
| 11 | [phong-thuy-chon-ngay](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/phong-thuy-chon-ngay/spec.md) | **Trung bình - Cao** | `chon_ngay.json` (12 việc), `NguonNguoi`, luật Kim Lâu/Hoang Ốc/Tam Tai, 3 thước Lỗ Ban, 8 vành La bàn | Trọng số cộng/trừ điểm trong `NgayHopTuoiUseCase` (`0x101a5e8bc`) & `SoTuoi` |
| 12 | [tu-vi-huyen-hoc](file:///Users/phatdroid94/Desktop/lich-van-nien/openspec/specs/tu-vi-huyen-hoc/spec.md) | **Trung bình - Cao** | `tarot_meanings.json` (78), `deck_catalog.json` (19), `zodiac_catalog.json` (264), `numerology_*.json`, bảng `tarot_draw` | Bảng an phụ tinh chi tiết trong `TuViChart` (`0x101a...`) & bảng tra `TuongTay`/`GiaiMong` nhúng trong binary |

---

## 2. Tổng Hợp Các Hằng Số & Quy Tắc Cốt Lõi Vừa Giải Mã Từ Mã Máy `arm64`

| Hạng mục | Địa chỉ trong `Lunaya` | Kết quả xác thực chính xác |
|---|---|---|
| **Firestore Entity Path** | `0x10002f090..0x10002f10c` | `users/{uid}/{collection}/{pathId}` |
| **Firestore KeyDoc Path** | `0x10000f6e0..0x10000f794` | `users/{uid}/keys/dek` |
| **HKDF-SHA256 KEK** | `0x10192d318..0x10192d3e8` | `ikm = seed(16B)`, `salt = "lunaya/dek/v1/" + uid`, `info = "lunaya/kek/v1"`, `len = 32B` |
| **KeyDoc Wrap AAD** | `0x10192d178..0x10192d1bc` | `"lunaya/keys/dek\|v1\|" + uid + "\|" + kid` |
| **AES-GCM Blob & Record AAD** | `0x10192a310..0x10192dd20` | `nonce(12B) \|\| ciphertext \|\| tag(16B)` (tối thiểu 28B); AAD = `uid + "/" + collection + "\|e1\|" + pathId` |
| **Backup `.lunayabackup`** | `0x10190c6c0..0x10190f070`, `0x103ebee30` | Header 29B: `"LUNAYABK"(8B) \|\| 0x01(1B) \|\| BE32_iter(4B) \|\| salt(16B)`; `PBKDF2-HMAC-SHA256` mặc định **`600.000`** vòng (`1..5.000.000`); trần **`16 MiB`** (`16.777.216` B); AAD = `header[0..28]` |
| **RichNote `fmt` v1** | `0x10198c724..0x1019934b0` | `{"v":1,"l":[...]}` với khóa `"t"`, `"h"`, `"c"`, `"s"`; 6 loại block `"p"`, `"h1"`, `"h2"`, `"ul"`, `"ol"`, `"todo"` |
| **`AiClient` AppCheck Fallback** | `0x1017c11d0`, `0x1017c2154` | Khi `appCheckToken == null` (`cbz`), bỏ qua header `X-Firebase-AppCheck` và vẫn gửi request |
| **Lịch Âm JDN** | `0x101a5f8f4..0x101a5f9b0` | Công thức JDN Fliegel–Van Flandern / Hồ Ngọc Đức (`4800`, `153`, `365`, `-32045`, `-32083`) |
| **Gia phả `hưởng thọ/dương`** | `0x10219584c..0x102195c50` | `tuổi >= 60` (`> 59`) → `hưởng thọ`, `< 60` → `hưởng dương` (trần kiểm tra `120` tuổi) |
| **Live Activity `ContentState`** | `__swift5_reflstr`, `0x100021168` | `PrepActivityAttributes(key)` · `ContentState(title, subtitle, done, total, next, startAt)` |
| **Ngưỡng `PerfTier` iOS** | `0x1029fe4b4..0x1029fe564` | `physicalMemory >= 3,5 GiB` (`3.758.096.384` B) → tầng đầy đủ (`slot 0`), ngược lại tầng rút gọn (`slot 1`) |

---

## 3. Kết Luận Mức Độ Sẵn Sàng Triển Khai

- **9/12 cụm đạt mức Độ tin cậy Cao** (bao gồm cả **E2EE / Cloud Sync / `.lunayabackup`** và **Ghi chú RichNote / AI Client** — đủ toàn bộ thông số byte-level để đọc/ghi tương thích định dạng `.lunayabackup` và giải mã bản ghi E2EE khi có mã khôi phục).
- **3/12 cụm đạt mức Trung bình - Cao** (`su-kien-ke-hoach`, `phong-thuy-chon-ngay`, `tu-vi-huyen-hoc`): toàn bộ dữ liệu tĩnh, schema SQL và luật chính đã xác thực; chỉ cần viết bộ unit test đối chiếu hoặc đọc tiếp hàm chấm điểm (`NgayHopTuoiUseCase` @ `0x101a5e8bc`, `TuViChart`) nếu yêu cầu khớp tuyệt đối từng điểm số phụ với bản gốc.
