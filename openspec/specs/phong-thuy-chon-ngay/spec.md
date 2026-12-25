# Phong Thủy, Chọn Ngày, Xem Tuổi & Kiến Trúc

## Context & Entry

### Routes & Màn hình (`app.lunaya.calendar.ui.nav.*`, `Destinations.kt`)
| Route Destination | File UI chính | Chức năng |
|---|---|---|
| `ChonNgayDestination` | `ui.chonngay/ChonNgayScreen.kt` | Chọn ngày tốt theo 12 loại việc cổ truyền |
| `CompassDestination` | `ui.compass/CompassScreen.kt` | La bàn xuất hành (360°, 24 sơn, Hỷ Thần / Tài Thần) |
| `GeomancyDestination` | `ui.compass/GeomancyScreen.kt` | La bàn phong thủy 8 vành (Bát Trạch, Sơn hướng, Thấu địa) |
| `LamNhaDestination` | `ui.lamnha/LamNhaScreen.kt` | Xem tuổi làm nhà (Kim Lâu, Hoang Ốc, Tam Tai) |
| `LoBanDestination` | `ui.loban/LoBanScreen.kt` | Thước Lỗ Ban (52,2 cm / 42,9 cm / 38,8 cm) |
| `CayDestination` | `ui.cay/FengShuiPlantScreen.kt` | Gợi ý cây phong thủy theo Ngũ hành & hướng Cung phi |
| `XemTuoiDestination` | `ui.xemtuoi/XemTuoiScreen.kt`, `XemNhom.kt` | Xem tuổi hợp hai người & cả nhóm |

- **Lớp Domain & Platform (`app.lunaya.calendar.*`)**:
  - `domain.model`: `BangChonNgay`, `ViecChonNgay`, `DieuKienNgay`.
  - `domain.usecase`: `ChonNgay`, `NgayHopTuoiUseCase`, `NgayHopTuoi`, `SoTuoi.kt` (`SoTuoiHai`, `NguoiSoTuoi`, `HoSoSoTuoi`), `NhomSoTuoi.kt` (`SoTuoiNhom`), `QuanHeChi` (`QuanHeChiLoai`), `QuanHeHanh` (`QuanHeHanhLoai`), `LamNha.kt` (`KimLau`, `HoangOc`), `LoBan.kt` (`LoBanRuler`, `LoBanPalace`, `LoBanResult`, `LoBanSuggestion`), `FengShuiPlants` (`Plant`, `Suggestion`), `MauVaSo.kt`, `MauTheoMenh`, `Compass.kt` (`CompassHeading`), `CompassRules`, `BatTrach.kt`, `BatQuai.kt`, `SonHuong.kt`, `ThauDia.kt` (`ThauDiaLong`).
  - `ui.compass/CompassDrawing.kt`, `platform/HeadingSupport_ios.kt` (cảm biến từ kế / `CLHeading` qua CoreLocation trên iOS).
- **Tích hợp & Dữ liệu offline**:
  - Hoạt động hoàn toàn offline, không gọi mạng; dùng `composeResources/.../files/chon_ngay.json` (kết hợp `sao_tot.json`, `sao_xau.json` và `core.lunar`).
  - **Đọc thông tin người dùng (`NguonNguoi`)**: `Toi` (Hồ sơ cá nhân `HoSoCuaToi.kt`), `GiaPha` (`family_member`), `NguoiQuen` (`acquaintance`), `NhapNgay` (nhập tay).
  - `LunayaWidget.appex`: `ToolWidgetOf<SpecGoodDay>` hiển thị nhanh ngày tốt trên Widget.

## Workflow & Rules

### 1. Chọn ngày tốt & Xem tuổi hợp (`ChonNgayScreen.kt`, `XemTuoiScreen.kt`, `XemNhom.kt`)
- **Chọn ngày (`NgayHopTuoiUseCase`, `chon_ngay.json`)**: Quét **60 ngày tới** (`chon_ngay_dang_quet`) cho 12 việc; hỗ trợ **chiếu tuổi 1 hoặc 2 người** (`chon_ngay_chieu_tuoi`) để cảnh báo `chon_ngay_xung_1`, `chon_ngay_xung_2`, `chon_ngay_xung_ca_hai`.
- **Tách bạch mốc tháng**: `than_sat` tra theo **Nguyệt Kiến (tiết khí)**, còn `sao_app` tra theo **tháng âm**. Phân loại ngày thành 3 mức: **Hợp** (`chon_ngay_muc_tot`), **Bình thường** (`chon_ngay_muc_duoc`), **Nên tránh** (`chon_ngay_muc_ky`).
- **Xem tuổi (`SoTuoiHai`, `SoTuoiNhom`)**: Đánh giá cặp đôi hoặc nhóm trên 4 trục: **Bản mệnh** (`QuanHeHanh`: Tương sinh / Tương khắc / Cùng hành), **Thiên can** (Ngũ hợp hoá khí / Can khắc), **Địa chi** (`QuanHeChi`: Tam hợp, Lục hợp, Lục xung, Lục hại, Tứ hành xung), **Cung phi** (Đông tứ mệnh / Tây tứ mệnh).

### 2. Xem tuổi làm nhà (`LamNha.kt`, `LamNhaScreen.kt`)
- Kiểm tra đồng thời 3 hạn theo **tuổi mụ** và gợi ý năm gần nhất không phạm (`lamnha_next_year`):
  - **Kim Lâu** (`lamnha_kim_lau_rule`): `tuổi mụ % 9` dư `1` (`Kim Lâu Thân`), `3` (`Kim Lâu Thê`), `6` (`Kim Lâu Tử`), `8` (`Kim Lâu Lục Súc`).
  - **Hoang Ốc** (`lamnha_hoang_oc_rule`): Dưới 10 tuổi không tính; vòng 6 cung `10: Nhất Cát (tốt)`, `20: Nhì Nghi (tốt)`, `30: Tam Địa Sát (xấu)`, `40: Tứ Tấn Tài (tốt)`, `50: Ngũ Thọ Tử (xấu)`, `60: Lục Hoang Ốc (xấu)`, `70: Nhất Cát`..., cộng 1 cung mỗi tuổi lẻ.
  - **Tam Tai** (`lamnha_tam_tai_rule`): 3 năm liên tiếp xấu theo Địa Chi năm sinh (chu kỳ 12 năm).

### 3. La bàn, Thước Lỗ Ban & Cây phong thủy
- **24 sơn**: Mỗi sơn `15°`, tâm tại bội số `15°` (sơn Tý `352,5°–7,5°`), gồm 12 Chi + 8 Can (trừ Mậu, Kỷ) + 4 Quái (`Càn, Khôn, Cấn, Tốn`).
- **La bàn xuất hành (`CompassScreen.kt`)**: Vẽ 2 quạt `45°` chỉ **Hỷ Thần** (lục) và **Tài Thần** (son) theo Thiên Can ngày (ghi chú độ lệch từ thiên ở VN ~`1°` nhỏ hơn nửa cung nên không đổi tên hướng).
- **La bàn phong thủy 8 vành (`GeomancyScreen.kt`)**: Bổ sung **Du niên Bát Trạch** (4 tốt: `Sinh khí, Thiên y, Diên niên, Phục vị`; 4 xấu: `Tuyệt mệnh, Ngũ quỷ, Lục sát, Hoạ hại` — chưa khai giới tính tạm mặc định **nam**: `birth_gender_unknown_self`), **Thấu địa 60 long** (`6°`/long, khởi Giáp Tý ở đầu sơn Nhâm `337,5°`), **Thiên bàn phùng châm** & **Nhân bàn trung châm** (`±7,5°`), **Bát quái hậu thiên**, Thái cực. Hỗ trợ khóa góc quay (`geomancy_lock`), nhắc hiệu chuẩn số 8, và fallback vẽ mặt la bàn khi thiếu từ kế (`compass_no_sensor`).
- **Thước Lỗ Ban (`LoBan.kt`)**: Nhập `mm`, `cm`, `m`, tra 3 thước: `52,2 cm` (Thông thủy: `Quý Nhân, Hiểm Hoạ, Thiên Tai, Thiên Tài, Nhân Lộc, Cô Độc, Thiên Tặc, Tể Tướng`), `42,9 cm` (Dương trạch: `Tài, Bệnh, Ly, Nghĩa, Quan, Kiếp, Hại, Bản`), `38,8 cm` (Âm phần: `Đinh, Hại, Vượng, Khổ, Nghĩa, Quan, Tử, Thất, Tài`), gợi ý khoảng đẹp gần nhất (`loban_suggest_range`).
- **Cây phong thủy (`FengShuiPlants`)**: Gợi ý 3 nhóm (`nourishing`, `kindred`, `avoid`) theo Ngũ hành và liên kết hướng đặt cây theo Cung phi sang `GeomancyDestination`.

## Data & State

### Schema `chon_ngay.json` (`composeResources/.../files/chon_ngay.json`)
- **Metadata**: `_nguon` (`"欽定協紀辨方書 (1741) quyển 11・用事, zh.wikisource {{PD-old}}"`), `_sinh_boi` (`"python3 tools/data/gen_chon_ngay.py"`), `_moc_thang`.
- **Mảng `viec` (12 phần tử `ViecChonNgay`: `id`, `han`, `viet`, `nen`, `kieng`)**:
  - `gia-thu` (10/20), `khai-truong` (6/19), `dong-tho` (11/17), `dung-cot` (11/14), `nhap-trach` (14/15), `xuat-hanh` (16/16), `ky-hop-dong` (7/19), `cau-tai` (12/16), `an-sang` (1/14), `te-tu` (16/2), `an-tang` (8/16), `trong-trot` (13/20).
- **Điều kiện `DieuKienNgay(k, v, ten)` (5 loại `k`)**:
  - `sao_app`: Tên sao chuỗi (tra theo tháng âm).
  - `than_sat`: Mã thần sát viết hoa (tra theo Nguyệt Kiến tiết khí).
  - `truc`: Chỉ số trực `Int` `0..11`.
  - `chi`: Mảng chỉ số Địa Chi `List<Int>` `0..11`.
  - `can`: Mảng chỉ số Thiên Can `List<Int>` `0..9`.

### Dữ liệu nhúng & Trạng thái
- **`FengShuiPlants`**: `Plant(slug, element, onDesk)` và `Suggestion(nourishing, kindred, avoid)` với ít nhất 16 loại (`kim-tien`, `trau-ba`, `ngu-gia-bi`, `van-nien-thanh`, `hong-mon`, `phu-quy`, `trang-nguyen`, `luoi-ho-vang`, `sen-da`, `xuong-rong`, `la-soc-dua-hau`, `ngoc-ngan`, `lan-y`, `phat-loc`, `thuy-tung`, `duoi-cong`).
- **Lưu trữ**: Không có bảng SQLDelight riêng; dùng state bộ nhớ tạm và đọc dữ liệu người dùng từ `HoSoCuaToi`, `family_member`, `acquaintance`.

## Locked Decisions

### Decision D3 — Age Compatibility Scoring Rubric & Year Boundary (`SoTuoiEngine`, `NhomSoTuoiEngine`)
- **100-Point Transparent 5-Factor Rubric (`SoTuoiHai`):**
  1. **Ngũ hành Nạp Âm (`30` pts):** Tương Sinh (`30`), Bình Hòa / Cùng Hành (`20`), Tương Khắc (`6`).
  2. **Cung Phi Bát Trạch (`25` pts):** Sinh Khí (`25`), Diên Niên (`22`), Thiên Y (`20`), Phục Vị (`16`), Họa Hại (`10`), Lục Sát (`8`), Ngũ Quỷ (`5`), Tuyệt Mệnh (`2`).
  3. **Địa Chi (`25` pts):** Tam Hợp (`25`), Lục Hợp (`23`), Bình Hòa (`15`), Tương Hại / Tương Hình (`8`), Lục Xung / Tứ Hành Xung (`4`).
  4. **Thiên Can (`10` pts):** Ngũ Hợp Hóa Khí (`10`), Tương Sinh (`8`), Bình Hòa (`6`), Tương Phá / Tương Xung (`2`).
  5. **Cung Mệnh Thiên Mệnh (`10` pts):** Cùng nhóm Đông/Tây Tứ Mệnh (`10`), Khác nhóm có Cung Phi tương sinh (`6`), Khác nhóm tương khắc (`3`).
- **Context Framing:** `Đôi lứa · Vợ chồng`, `Hợp tác làm ăn`, `Nhóm nhiều người (3–6)`. Scores below 50 are framed constructively (*Cần dung hòa · Gợi ý hóa giải*), never fatalistically.
- **Year Boundary Mode (`YearBoundaryMode`):** User-visible toggle between `TET` (default Vietnamese folk convention: year changes on Mùng 1 Tết Nguyên Đán) and `LAP_XUAN` (solar-term convention: year changes at Tiết Lập Xuân ~Feb 4).
- **Group Score (`NhomSoTuoiEngine`):** Evaluates all `N*(N-1)/2` pairs for `3..6` members, averages pairwise totals, and highlights the strongest pair and bottleneck pair.

## Open Questions

- **Công thức chấm điểm `NgayHopTuoiUseCase`**: Trọng số cộng/trừ của từng loại `DieuKienNgay` (`sao_app`, `than_sat`, `truc`, `chi`, `can`), Hoàng Đạo và mức phạt `xung tuổi` để phân ngưỡng `Hợp` / `Bình thường` / `Nên tránh`.
- **Bộ lọc cảm biến `CompassRules`**: Thuật toán lọc nhiễu/rung của `CLHeading` (`HeadingSupport_ios.kt`) trước khi render lên `CompassDrawing.kt`.
