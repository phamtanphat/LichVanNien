# Cụm 6: Phong Thủy, Chọn Ngày, Xem Tuổi & Kiến Trúc

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `chon_ngay.json`, `utf16-full.txt`, `strings-vi-strings.tsv`, `symbols-by-package.md` và `objc-shared-classes.txt`. Phân tách rõ **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

### Quan sát
1. **Chọn ngày tốt (`ChonNgayScreen.kt`, `chon_ngay.json`)**:
   - Hỗ trợ tra cứu ngày tốt trong **60 ngày tới** (`chon_ngay_dang_quet`: `Đang xét 60 ngày tới…`) cho **12 loại việc** cổ truyền (Giá thú, Khai trương, Động thổ, Dựng cột, Nhập trạch, Xuất hành, Ký hợp đồng, Cầu tài, An sàng, Tế tự, An táng, Trồng trọt).
   - Cho phép **chiếu tuổi 1 hoặc 2 người** (`chon_ngay_chieu_tuoi`) để lọc/cảnh báo ngày xung tuổi (`chon_ngay_xung_1`, `chon_ngay_xung_2`, `chon_ngay_xung_ca_hai`), phân loại ngày thành 3 mức: **Hợp** (`chon_ngay_muc_tot`), **Bình thường** (`chon_ngay_muc_duoc`), **Nên tránh** (`chon_ngay_muc_ky`).
2. **Xem tuổi hợp (`XemTuoiScreen.kt`, `XemNhom.kt`)**:
   - Hỗ trợ so tuổi **hai người** (`SoTuoiHai`) hoặc **cả nhóm** (`SoTuoiNhom`, lấy người từ Hồ sơ cá nhân `Tôi`, `Gia phả`, `Người quen`, hoặc `Nhập ngày`).
   - Đánh giá trên 4 trục: **Bản mệnh** (Ngũ hành Tương sinh / Tương khắc / Cùng hành), **Thiên can** (Ngũ hợp hoá khí / Can khắc), **Địa chi** (Tam hợp, Lục hợp, Lục xung, Lục hại, Tứ hành xung), và **Cung phi** (Đông tứ mệnh / Tây tứ mệnh).
3. **Xem tuổi làm nhà (`LamNhaScreen.kt`)**:
   - Kiểm tra đồng thời 3 hạn lớn theo tuổi mụ: **Kim Lâu**, **Hoang Ốc**, **Tam Tai**.
   - Tự động gợi ý năm gần nhất không phạm hạn nào (`lamnha_next_year`: `Năm gần nhất không phạm: %1$d`).
4. **La bàn xuất hành & La bàn phong thủy (`CompassScreen.kt`, `GeomancyScreen.kt`)**:
   - **La bàn xuất hành**: Hiển thị thang độ 360°, 24 sơn, 8 hướng, kèm 2 quạt màu 45° chỉ hướng **Hỷ Thần** (lục) và **Tài Thần** (son) của ngày hôm nay, có chiếu hợp tuổi.
   - **La bàn phong thủy (8 vành)**: Bổ sung vành **Du niên Bát Trạch** (theo cung phi người dùng), **Thấu địa 60 long** (mỗi long 6°, đánh dấu long châu báu cát), **Thiên bàn phùng châm** & **Nhân bàn trung châm** (lệch ±7,5°), **Bát quái hậu thiên** và Thái cực.
   - Hỗ trợ nút **Khoá/Mở khoá** góc quay (`geomancy_lock`), cảnh báo hiệu chuẩn hình số 8, và vẫn vẽ được mặt la bàn khi thiết bị không có từ kế (`compass_no_sensor`).
5. **Thước Lỗ Ban (`LoBanScreen.kt`)**:
   - Tra cứu kích thước theo đơn vị `mm`, `cm`, `m` trên cả **3 loại thước**: **52,2 cm (Thông thủy)**, **42,9 cm (Dương trạch)**, **38,8 cm (Âm phần)**.
   - Hiển thị cung lớn, tiểu cung, đánh giá tốt/xấu và gợi ý khoảng kích thước đẹp gần nhất (`loban_suggest_range`).
6. **Cây phong thủy (`FengShuiPlantScreen.kt`)**:
   - Gợi ý cây đặt bàn/trong nhà theo **Bản mệnh Ngũ hành** (chia 3 nhóm: cây tương sinh bồi đắp, cây tương trợ cùng hành, cây khắc mệnh nên tránh) và **hướng đặt cây theo Cung phi** (liên kết trực tiếp sang La bàn phong thủy).

---

## 2. Kiến trúc kỹ thuật

### Quan sát
- **Packages & Classes chính** (`objc-shared-classes.txt`, `app-logic.md`):
  - `domain.model`: `BangChonNgay`, `ViecChonNgay`, `DieuKienNgay`.
  - `domain.usecase`: `ChonNgay`, `NgayHopTuoiUseCase`, `NgayHopTuoi`, `SoTuoi.kt` (`SoTuoiHai`, `NguoiSoTuoi`, `HoSoSoTuoi`), `NhomSoTuoi.kt` (`SoTuoiNhom`), `QuanHeChi` (`QuanHeChiLoai`), `QuanHeHanh` (`QuanHeHanhLoai`), `LamNha.kt` (`KimLau`, `HoangOc`), `LoBan.kt` (`LoBanRuler`, `LoBanPalace`, `LoBanResult`, `LoBanSuggestion`), `FengShuiPlants` (`Plant`, `Suggestion`), `MauVaSo.kt`, `MauTheoMenh`, `Compass.kt` (`CompassHeading`), `CompassRules`, `BatTrach.kt`, `BatQuai.kt`, `SonHuong.kt`, `ThauDia.kt` (`ThauDiaLong`).
  - `platform`: `HeadingSupport_ios.kt` (đọc cảm biến từ kế / CoreLocation heading trên iOS).
  - `ui.*`: `ChonNgayScreen.kt`, `CompassScreen.kt`, `GeomancyScreen.kt`, `CompassDrawing.kt`, `LamNhaScreen.kt`, `LoBanScreen.kt`, `FengShuiPlantScreen.kt`, `XemTuoiScreen.kt`, `XemNhom.kt`.

```mermaid
flowchart LR
    User["Ngày sinh + Giới tính (Hồ sơ / Gia phả / Người quen)"] --> Lunar["core.lunar (Can Chi, Nạp Âm, Cung Phi)"]
    Sensor["HeadingSupport_ios (CoreLocation/Magnetometer)"] --> Compass["CompassScreen / GeomancyScreen"]
    Lunar --> Compass
    Lunar --> ChonNgay["NgayHopTuoiUseCase + chon_ngay.json"]
    Lunar --> Tuoi["SoTuoi / NhomSoTuoi / LamNha"]
    Lunar --> Cay["FengShuiPlants + BatTrach"]
    Input["Số đo (mm/cm/m)"] --> LoBan["LoBan (52.2 / 42.9 / 38.8 cm)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Schema `chon_ngay.json` (`composeResources/.../files/chon_ngay.json`)
- **Metadata gốc**:
  - `_nguon`: `"欽定協紀辨方書 (1741) quyển 11・用事, zh.wikisource {{PD-old}}"` (Khâm Định Hiệp Kỷ Biện Phương Thư).
  - `_sinh_boi`: `"python3 tools/data/gen_chon_ngay.py"`.
  - `_moc_thang`: `"Thần sát tra theo NGUYỆT KIẾN (tiết khí); sao app tra theo tháng âm."`
- **Mảng `viec` (12 phần tử)**: Mỗi phần tử (`ViecChonNgay`) có `id`, `han`, `viet`, `nen` (`List<DieuKienNgay>`), `kieng` (`List<DieuKienNgay>`):
  - `gia-thu` (嫁娶 - Giá thú, 10 nên / 20 kiêng), `khai-truong` (開市 - Khai trương, 6/19), `dong-tho` (興造動土 - Động thổ, 11/17), `dung-cot` (豎柱上梁 - Dựng cột, 11/14), `nhap-trach` (般移 - Nhập trạch, 14/15), `xuat-hanh` (行幸遣使 - Xuất hành, 16/16), `ky-hop-dong` (立劵交易 - Ký kết/mua bán, 7/19), `cau-tai` (納財 - Cầu tài, 12/16), `an-sang` (安牀 - An sàng, 1/14), `te-tu` (祭祀 - Tế tự, 16/2), `an-tang` (安葬 - An táng, 8/16), `trong-trot` (栽種 - Trồng trọt, 13/20).
- **Cấu trúc điều kiện `DieuKienNgay(k, v, ten)`** với **5 loại `k`**:
  1. `sao_app`: tên sao chuỗi (vd `"Thiên Đức"`, `"Kiếp Sát"`), tra theo tháng âm.
  2. `than_sat`: mã thần sát viết hoa (vd `"THIEN_NGUYEN"`, `"BAT_TUONG"`, `"TAI_SAT"`), tra theo Nguyệt Kiến (tiết khí).
  3. `truc`: chỉ số trực `Int` `0..11` (vd `6` = `"trực Phá"`, `11` = `"trực Bế"`).
  4. `chi`: mảng chỉ số Địa Chi `List<Int>` `0..11` (vd `[11]` = `"ngày Hợi"`).
  5. `can`: mảng chỉ số Thiên Can `List<Int>` `0..9` (vd `[1]` = `"ngày Ất"`).

### 3.2. Dữ liệu nhúng trong code (`utf16-full.txt` dòng 91476–91541)
- **`FengShuiPlants`**: Danh sách cây phong thủy hardcoded với `Plant(slug=, element=, onDesk=...)` và `Suggestion(nourishing=, kindred=, avoid=...)` (quan sát được ít nhất 14 loại: `kim-tien`, `trau-ba`, `ngu-gia-bi`, `van-nien-thanh`, `hong-mon`, `phu-quy`, `trang-nguyen`, `luoi-ho-vang`, `sen-da`, `xuong-rong`, `la-soc-dua-hau`, `ngoc-ngan`, `lan-y`, `phat-loc`, `thuy-tung`, `duoi-cong`).

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### Quan sát
1. **Xem tuổi làm nhà (`LamNha.kt`, `strings-vi-strings.tsv`)**:
   - **Kim Lâu** (`lamnha_kim_lau_rule`): Lấy **tuổi mụ chia 9**, nếu dư **1, 3, 6, 8** là phạm: dư 1 → `Kim Lâu Thân` (hại gia chủ), dư 3 → `Kim Lâu Thê` (hại vợ), dư 6 → `Kim Lâu Tử` (hại con), dư 8 → `Kim Lâu Lục Súc` (hại gia súc).
   - **Hoang Ốc** (`lamnha_hoang_oc_rule`): Dưới 10 tuổi không tính. Vòng 6 cung: `10: Nhất Cát (tốt)` → `20: Nhì Nghi (tốt)` → `30: Tam Địa Sát (xấu)` → `40: Tứ Tấn Tài (tốt)` → `50: Ngũ Thọ Tử (xấu)` → `60: Lục Hoang Ốc (xấu)` → `70: Nhất Cát`... Từ cung số chục đếm tiếp mỗi tuổi lẻ 1 cung.
   - **Tam Tai** (`lamnha_tam_tai_rule`): 3 năm liền xấu theo Địa Chi năm sinh, chu kỳ 12 năm lặp lại 1 lần.
2. **La bàn & Bát Trạch (`geomancy_guide_*`, `compass_guide_*`)**:
   - **24 sơn**: Mỗi sơn rộng `15°`, tâm tại bội số của `15°` (sơn Tý từ `352,5°` đến `7,5°`). Gồm 12 Chi + 8 Can (trừ Mậu, Kỷ thuộc trung ương) + 4 Quái (`Càn, Khôn, Cấn, Tốn`).
   - **Thiên bàn / Nhân bàn**: Lệch `±7,5°` so với Địa bàn chính châm.
   - **Thấu địa 60 long**: Chia đều `360°`, mỗi long `6°`, khởi từ Giáp Tý ở đầu sơn Nhâm (`337,5°`).
   - **Bát Trạch (Du niên)**: 4 hướng tốt (`Sinh khí, Thiên y, Diên niên, Phục vị`) và 4 hướng xấu (`Tuyệt mệnh, Ngũ quỷ, Lục sát, Hoạ hại`) phụ thuộc Cung Phi (theo năm sinh & giới tính; nếu chưa khai giới tính tạm mặc định **nam**: `birth_gender_unknown_self`).
   - **Hỷ Thần / Tài Thần**: Tra theo Thiên Can của ngày, mỗi quạt phủ trọn `45°`. Độ lệch từ thiên ở VN ~`1°` được ghi chú là nhỏ hơn nửa cung nên không đổi tên hướng.
3. **Thước Lỗ Ban (`loban_*`)**:
   - 3 thước: `52,2 cm` (Thông thủy: cửa, cổng, ô thoáng), `42,9 cm` (Dương trạch: bậc thềm, bệ bếp, tủ, giường), `38,8 cm` (Âm phần: mồ mả, bàn thờ).
   - Các cung quan sát được: `Quý Nhân`, `Hiểm Hoạ`, `Thiên Tai`, `Thiên Tài`, `Nhân Lộc`, `Cô Độc`, `Thiên Tặc`, `Tể Tướng` (52.2); `Tài`, `Bệnh`, `Ly`, `Nghĩa`, `Quan`, `Kiếp`, `Hại`, `Bản` (42.9); `Đinh`, `Hại`, `Vượng`, `Khổ`, `Nghĩa`, `Quan`, `Tử`, `Thất`, `Tài` (38.8).
4. **Chọn ngày (`NgayHopTuoiUseCase`, `chon_ngay.json`)**:
   - Tách bạch 2 mốc tháng khi xét điều kiện: `than_sat` tra theo **Nguyệt Kiến (tiết khí)**, còn `sao_app` tra theo **tháng âm**.

### Chưa rõ
- Công thức trọng số chấm điểm cụ thể trong `NgayHopTuoiUseCase` để xếp hạng ngày thành `Hợp` / `Bình thường` / `Nên tránh` khi kết hợp `nen`, `kieng`, Hoàng Đạo và xung tuổi.
- Bảng điểm tổng hợp của `SoTuoiHai` và `SoTuoiNhom` (cách tính điểm trung bình/xung khắc cho nhóm >2 người).

---

## 5. Tích hợp ngoài / nền tảng

### Quan sát
- **Cảm biến iOS (`HeadingSupport_ios.kt`)**: Đọc hướng từ trường (`CLHeading` / CoreLocation) để xoay kim/đĩa la bàn; có fallback không cảm biến.
- **Dữ liệu tĩnh offline**: `chon_ngay.json` (kèm `sao_tot.json`, `sao_xau.json` ở Cụm 1) nhúng sẵn trong `composeResources`, không gọi mạng.
- **Tích hợp Widget / AppIntents**: `LunayaWidget.appex` có `ToolWidgetOf<SpecGoodDay>` hiển thị nhanh ngày tốt.

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Hàm tính điểm `NgayHopTuoiUseCase`**: Cần dịch ngược để biết điểm cộng/trừ của từng loại `DieuKienNgay` (`sao_app`, `than_sat`, `truc`, `chi`, `can`) và mức phạt khi `xung tuổi`.
2. **Xử lý tiết Lập Xuân trong `LamNha` và `BatTrach`**: Tuổi làm nhà và Cung phi Bát Trạch tính theo năm âm lịch (mùng 1 Tết) hay theo tiết Lập Xuân?
3. **Thuật toán lọc `CompassRules`**: Cách lọc độ nhạy/rung của cảm biến từ kế (`HeadingSupport_ios.kt`) trước khi render lên `CompassDrawing.kt`.
