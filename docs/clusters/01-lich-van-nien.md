# Cụm 1: Lõi Lịch Vạn Niên, Thiên Văn & Tra Cứu Ngày

> **Phạm vi bằng chứng**: Phân tích tĩnh từ `evidence/utf16-full.txt`, `evidence/objc-shared-classes.txt`, `evidence/symbols-by-package.md`, `evidence/strings-vi-strings.tsv` và các tệp JSON tài nguyên Compose (`holidays.json`, `nhi_thap_bat_tu.json`, `sao_tot.json`, `sao_xau.json`, `holiday_styles.json`). Không dịch ngược thân hàm arm64 nên công thức toán học bên trong thân hàm được ghi nhận ở mức **Suy luận** hoặc **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

**Quan sát**: Cụm 1 cung cấp toàn bộ tính năng xem lịch vạn niên, thiên văn học truyền thống và tra cứu ngày trên ứng dụng Lunaya Lịch Việt (`app.lunaya.lichviet` v1.0.16):
- **Xem lịch đa chế độ**:
  - **Lịch ngày (`TodayScreen.kt`, `TodayPane.kt`, `LayoutRenderer.kt`)**: Hiển thị tờ lịch ngày (Âm/Dương, Can Chi, Giờ Hoàng Đạo, Tiết khí, Pha trăng, Danh ngôn, Hình nền theo ngày/lễ, việc hôm nay).
  - **Lịch tháng (`MonthScreen.kt`, `MonthPane.kt`, `BuildMonthGrid.kt`)**: Lưới tháng có đánh dấu ngày Hoàng Đạo (`a11y_cell_good_day`: `"ngày hoàng đạo"`), ngày lễ, sự kiện; đi kèm bảng sự kiện trong ngày (`DayEventsPanel.kt`).
  - **Lịch tuần (`WeekScreen.kt`, `WeekPane.kt`, `week_title`: `"Tuần %1$s – %2$s"`)** và **Lịch năm (`YearScreen.kt`, `BuildYearGrid.kt`, `year_title`: `"Năm %1$s"`)**.
- **Chi tiết ngày (`DayDetailScreen.kt`)**: Hiển thị đầy đủ khối thông tin gồm `LunarSolarBlock`, `GoodHoursBlock` (12 khung giờ Hoàng/Hắc đạo), `SuitableActivitiesBlock` (việc nên làm), `TabooActivitiesBlock` (việc kiêng cữ), `MoonBlock` (pha trăng), `HolidayBlock` (ngày lễ + `PrayerBlock` liên kết văn khấn), `MansionBlock` (Nhị Thập Bát Tú), `StarsBlock` (Sao tốt/Sao xấu), `SolarTermBlock` (24 Tiết khí), `DayOfficerBlock` (Thập Nhị Trực), `AuspiciousDayBlock` (Hoàng đạo/Hắc đạo), `FiveElementsBlock` (Ngũ hành/Nạp âm), `ClashingAgesBlock` (Tuổi xung), `TabooDayBlock` (ngày kỵ: Nguyệt Kỵ, Tam Nương, Sát Chủ, Thọ Tử), `AgeMatchBlock` (hợp tuổi) và `NotesBlock`.
- **Đổi ngày & Công cụ tính ngày (`ConvertScreen.kt`, `ConvertModes.kt`, `ConvertLogic.kt`)**: Hỗ trợ 3 chế độ (`convert_mode_convert`: `"Đổi ngày"`, `convert_mode_distance`: `"Khoảng cách"`, `convert_mode_sexagenary`: `"Can chi"`):
  - Đổi **Dương → Âm** và **Âm → Dương** (có tuỳ chọn `convert_leap_month`: `"Tháng nhuận"`).
  - Tính khoảng cách giữa 2 ngày (`DateDistancePane`, tuỳ chọn `convert_include_end`: `"Tính cả ngày cuối"`), quy đổi ra ngày, tuần, tháng, năm.
  - Tra cứu các năm cùng Can Chi (`SexagenaryPane`, `convert_same_years`: `"Các năm cùng can chi"`) và Nạp âm (`convert_nap_am_value`: `"Nạp âm: %1$s"`).
- **Tra cứu Giờ Hoàng Đạo (`HoursScreen.kt`)**: Xem cả 12 khung giờ (`hours_open`: `"Xem cả 12 khung giờ"`) kèm giải thích theo *Hiệp Kỷ Biện Phương Thư* và bộ 6 thần Lục Nhâm (`Đại An`, `Lưu Liên`, `Tốc Hỷ`, `Xích Khẩu`, `Tiểu Cát`, `Không Vong`).
- **Ngày lễ & Ghim lễ (`HolidaysScreen.kt`, `YearHolidays.kt`, `HolidayPin`)**: Danh sách 74 ngày lễ Âm/Dương trong năm, đếm ngược ngày lễ (`HolidayCountdown`), ghim ngày lễ (`HolidayPin`) và mở chi tiết (`HolidaySheet`).
- **Tìm kiếm toàn cục (`SearchScreen.kt`, `GlobalSearch.kt`)**: Tìm theo tên ngày lễ (`HolidayHit`), sự kiện (`EventHit`), ghi chú (`NoteHit`), công cụ (`ToolHit`) hoặc nhảy thẳng đến ngày Dương/Âm (`GoToDate`, `search_go_to_date_lunar`: `"Mở ngày này (từ ngày âm)"`).

**Giới hạn & Edge case quan sát được** (từ `strings-vi-strings.tsv` và `objc-shared-classes.txt`):
- Giới hạn năm chuyển đổi: `convert_out_of_range`: **`"Chỉ hỗ trợ năm 1900–2199"`** (`SharedConvertResultOutOfRange`).
- Tháng nhuận không tồn tại trong năm âm: `convert_no_leap`: `"Năm %1$s không có tháng nhuận %2$s"` (`SharedConvertResultNoSuchLeapMonth`).
- Ngày vượt quá số ngày thực tế của tháng âm (29 hoặc 30 ngày): `convert_month_too_short`: `"Tháng %1$s âm năm %2$s chỉ có %3$s ngày"` và `convert_leap_month_too_short`: `"Tháng %1$s nhuận năm %2$s chỉ có %3$s ngày"` (`SharedConvertResultDayTooLarge`).
- Ngày nhập không hợp lệ: `convert_invalid`: `"Nhập ngày hợp lệ"` (`SharedConvertResultInvalid`).

---

## 2. Kiến trúc kỹ thuật

**Quan sát**: Các package và lớp chính xuất hiện trong `symbols-by-package.md`, `objc-shared-classes.txt` và `utf16-full.txt`:
- **Tầng lõi (`app.lunaya.calendar.core.lunar`)**:
  - `LunarMath.kt`, `LunarCalendar`, `LunarDate`, `LunarAlmanac`, `LunarNaming.kt`, `LunarMansions.kt`, `LunarNewYearDays.kt`, `ThangAm.kt`
  - `MoonPhase.kt`, `SolarTermMoment.kt`, `SexagenaryYears.kt`, `NapAm.kt`
  - `NextGoodHour.kt`, `NextMidnight.kt`, `GioChap.kt`, `IsoDate.kt`, `DateDistance.kt`
- **Tầng Domain / UseCase**:
  - `DateConverter`, `ConvertLogic.kt`, `ConvertResult` (`Ok`, `Invalid`, `OutOfRange`, `NoSuchLeapMonth`, `DayTooLarge`)
  - `BuildMonthGrid.kt`, `BuildYearGrid.kt`, `HolidayOnDate.kt`, `HolidayMeanings.kt`, `YearHolidays.kt`, `GlobalSearch.kt` (`SearchHit`: `EventHit`, `GoToDate`, `HolidayHit`, `NoteHit`, `ToolHit`)
  - `StaticContentRepository` (nạp các file JSON từ Compose Resources)
- **Tầng UI (`app.lunaya.calendar.ui.*`)**:
  - `ui.today`: `TodayScreen.kt`, `TodayPane.kt`, `LayoutRenderer.kt`, `DayComponents.kt`
  - `ui.month`: `MonthScreen.kt`, `MonthPane.kt`, `DayEventsPanel.kt`
  - `ui.week`: `WeekScreen.kt`, `WeekPane.kt`
  - `ui.year`: `YearScreen.kt`
  - `ui.detail`: `DayDetailScreen.kt`
  - `ui.convert`: `ConvertScreen.kt`, `ConvertModes.kt`
  - `ui.hours`: `HoursScreen.kt`
  - `ui.holidays`: `HolidaysScreen.kt`
  - `ui.search`: `SearchScreen.kt`

```mermaid
flowchart LR
    JSON["Compose Resources JSON (holidays, nhi_thap_bat_tu, sao_tot, sao_xau, holiday_styles)"] --> SCR["StaticContentRepository"]
    CORE["core.lunar (LunarMath, LunarAlmanac, SolarTermMoment, MoonPhase, NapAm)"] --> CONV["DateConverter & ConvertLogic"]
    CORE --> GRID["BuildMonthGrid / BuildYearGrid"]
    CORE --> DETAIL["DayDetailScreen & HoursScreen"]
    SCR --> HOL["YearHolidays / HolidayOnDate"]
    SCR --> DETAIL
    CONV --> UI_CONV["ConvertScreen (Convert / Distance / Sexagenary)"]
    HOL --> UI_HOL["HolidaysScreen & GlobalSearch"]
    GRID --> UI_CAL["TodayScreen / MonthScreen / WeekScreen / YearScreen"]
```

---

## 3. Mô hình dữ liệu

### 3.1. Dữ liệu tĩnh JSON (`composeResources/.../files/*.json`)

**Quan sát**: Đọc trực tiếp từ gói IPA:

1. **`holidays.json`** (14.650 bytes, mảng **74 phần tử**):
   - Gồm **25 ngày lễ Âm lịch** (`isLunar: true`), **49 ngày lễ Dương lịch** (`isLunar: false`), trong đó **10 mục** có `isHoliday: true` (ngày nghỉ lễ chính thức) và **74/74 mục** có trường `background`.
   - Schema:
     ```json
     {
       "id": 2,
       "day": 1,
       "month": 1,
       "isLunar": true,
       "isHoliday": true,
       "name": "Mồng 1 Tết Nguyên đán",
       "background": "tet-nguyen-dan",
       "nameEn": "Lunar New Year"
     }
     ```

2. **`holiday_styles.json`** (31.730 bytes, `version: 1`):
   - Object `holidays` ánh xạ theo `holiday.id` (74 mục: `"2"`, `"3"`, ...), phục vụ sinh/kiểm soát phong cách thẻ & hình nền lễ.
   - Schema mỗi mục: `group` (ví dụ `"vn-traditional"`), `required` (mảng mô tả chi tiết bắt buộc), `forbidden` (mảng yếu tố cấm như `"Chinese or Japanese or Korean architecture"`, `"sakura"`), `palette` (mảng 5 mã màu hex), `cardTemplate` (boolean).

3. **`nhi_thap_bat_tu.json`** (26.529 bytes, mảng **28 phần tử**):
   - Schema: `index` (0..27), `title` (ví dụ `"Hư Nhật Thử - Cái Duyên: Xấu."`), `name` (`"Hư Nhật Thử"`), `nickname` (`"Cái Duyên"`), `verdict` (`"Xấu"` / `"Tốt"` / ...), `body` (nội dung chi tiết gồm: tướng tinh, ngày thứ chủ trị, Nên làm, Kiêng cữ, Ngoại lệ).

4. **`sao_tot.json`** (18.403 bytes) & **`sao_xau.json`** (23.742 bytes):
   - Cấu trúc: `{ "note": "Dữ liệu gốc từ key 'data' gồm mảng 12 tháng, mỗi phần tử của mỗi tháng là 2 mảng CAN va CHI", "data": [ { "can": string[10][], "chi": string[12][] }, ... ] }`.
   - `data` có đúng **12 phần tử** tương ứng 12 tháng âm lịch; mỗi tháng chia thành mảng `can` (10 Thiên Can) và `chi` (12 Địa Chi) chứa danh sách tên sao (có thể kèm chú thích trong ngoặc như `"Nguyệt Không (Tốt cho việc làm nhà, làm giường)"`, `"Lỗ Ban Sát (Kỵ khởi tạo)"`).

### 3.2. DTO & Persistence

**Quan sát**:
- Không có bảng SQLDelight riêng cho dữ liệu lịch vạn niên (tính toán thuần túy offline từ `core.lunar` + JSON tĩnh), ngoại trừ cơ chế ghim ngày lễ `HolidayPin` (`app.lunaya.calendar.data.repository.HolidayPin`, `HolidayPinAdapter`, `SharedPinnedHolidays`, `SharedPinnedHolidaysBackupTable` — lưu trữ trong DataStore/Backup thay vì bảng SQLDelight riêng).
- DTO đáng chú ý trong `objc-shared-classes.txt`: `SharedLunarDate`, `SharedSolarTermMoment`, `SharedLunarMansion`, `SharedLunarNewYearDay`, `SharedMonthDto`, `SharedMonthCellDto`, `SharedClockHourDto`, `SharedGoodHourSlot`, `SharedGoodHourCountdown`, `SharedHolidayCountdown`.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

1. **Miền năm & Kiểm tra hợp lệ chuyển đổi (`ConvertResult`)** — **Quan sát**:
   - Hỗ trợ chuyển đổi trong khoảng **1900–2199** (`convert_out_of_range`: `"Chỉ hỗ trợ năm 1900–2199"`).
   - Sealed class `ConvertResult` gồm 5 nhánh rõ ràng: `Ok`, `Invalid`, `OutOfRange`, `NoSuchLeapMonth`, `DayTooLarge`.

2. **Múi giờ tính lịch** — **Quan sát & Suy luận**:
   - **Quan sát**: Trong `utf16-full.txt` có sự hiện diện của cả `"Asia/Ho_Chi_Minh"` (dòng 24520) và `"Asia/Saigon"` (dòng 24498).
   - **Suy luận**: Lịch Việt dùng múi giờ Việt Nam (UTC+7 / `Asia/Ho_Chi_Minh`, fallback `Asia/Saigon`) làm chuẩn xác định điểm Sóc (ngày mồng 1 âm) và thời điểm Tiết khí; **Chưa rõ** liệu ứng dụng có xử lý chuyển đổi múi giờ lịch sử trước năm 1975 (UTC+7/UTC+8) trong `LunarMath.kt` hay cố định UTC+7.

3. **Luật 12 Thần Hoàng Đạo / Hắc Đạo (áp dụng cho cả Ngày và Giờ)** — **Quan sát**:
   - Chuỗi nhúng trực tiếp trong `utf16-full.txt` (dòng 90) ghi nguyên văn quy tắc từ *Hiệp Kỷ Biện Phương Thư*:
     - Thứ tự 12 thần: `Thanh Long`, `Minh Đường`, `Thiên Hình`, `Chu Tước`, `Kim Quỹ`, `Bảo Quang`, `Bạch Hổ`, `Ngọc Đường`, `Thiên Lao`, `Huyền Vũ`, `Tư Mệnh`, `Câu Trận`.
     - **6 thần Hoàng Đạo**: `Thanh Long`, `Minh Đường`, `Kim Quỹ`, `Bảo Quang`, `Ngọc Đường`, `Tư Mệnh` (ứng với `hours_than_0, 1, 4, 5, 7, 10`).
     - **6 thần Hắc Đạo**: `Thiên Hình`, `Chu Tước`, `Bạch Hổ`, `Thiên Lao`, `Huyền Vũ`, `Câu Trận` (ứng với `hours_than_2, 3, 6, 8, 9, 11`).
     - **Bảng khởi Thanh Long** (xem giờ lấy Chi ngày; xem ngày lấy Chi tháng):
       - `Dần, Thân` → khởi ở `Tý`
       - `Mão, Dậu` → khởi ở `Dần`
       - `Thìn, Tuất` → khởi ở `Thìn`
       - `Tỵ, Hợi` → khởi ở `Ngọ`
       - `Tý, Ngọ` → khởi ở `Thân`
       - `Sửu, Mùi` → khởi ở `Tuất`
     - Chuỗi cũng ghi chú sự khác biệt: *Hiệp Kỷ Biện Phương Thư* tính tháng theo Tiết khí (tháng Dần từ Lập Xuân), còn lịch Việt quen tính theo tháng âm (tháng Giêng là tháng Dần).

4. **Lục Nhâm & Giờ Chạp (`GioChap.kt`, `hours_ln_0..5`)** — **Quan sát**:
   - Bên cạnh 12 thần Hoàng/Hắc đạo, tra cứu giờ còn hiển thị 6 cung Lục Nhâm: `Đại An`, `Lưu Liên`, `Tốc Hỷ`, `Xích Khẩu`, `Tiểu Cát`, `Không Vong` (`strings-vi-strings.tsv`).
   - Có lớp `GioChap.kt`, `NextGoodHour.kt` (tìm giờ tốt tiếp theo), `NextMidnight.kt` (tính giao thừa/nửa đêm kế tiếp).

5. **Các ngày kỵ truyền thống & Hệ thống Sao** — **Quan sát**:
   - Ngày kỵ gồm 4 nhóm chính: `ky_nguyet_ky` (`"Nguyệt Kỵ"`), `ky_tam_nuong` (`"Tam Nương"`), `ky_sat_chu` (`"Sát Chủ"`), `ky_tho_tu` (`"Thọ Tử"`).
   - Sao tốt/xấu tra cứu theo ma trận `(Tháng âm 1..12) × (Thiên Can ngày 0..9 + Địa Chi ngày 0..11)` từ `sao_tot.json` và `sao_xau.json`.
   - Nhị Thập Bát Tú gồm 28 sao xoay vòng theo chu kỳ 28 ngày (`nhi_thap_bat_tu.json`), có ghi nhận ngày thứ trong tuần chủ trị và các ngoại lệ theo Địa Chi / Can Chi.

6. **Tiết khí & Pha trăng (`SolarTermMoment.kt`, `MoonPhase.kt`)** — **Quan sát & Suy luận**:
   - **Quan sát**: `SolarTermMoment(index=..., nextSolarTermIndex=...)` lưu thời điểm giao tiết khí chính xác (hiển thị qua `tiet_khi_moment`: `"%1$s · %2$d/%3$d"`).
   - **Suy luận**: `LunarMath.kt` / `SolarTermMoment.kt` nhiều khả năng dùng thuật toán thiên văn (như Hồ Ngọc Đức / Meeus tính kinh độ Mặt Trời 0°–360° mỗi 15° cho 24 tiết khí và pha Trăng), nhưng **Chưa rõ** hằng số và độ chính xác chi tiết do binary đã strip symbol.

---

## 5. Tích hợp ngoài / nền tảng

**Quan sát**:
- **Siri AppIntents**: Cụm 1 phục vụ trực tiếp các Intent tra cứu nhanh: `NgayAmIntent`, `GioHoangDaoIntent`, `GioHoangDaoNgayIntent`, `TietKhiIntent`, `NgayLeIntent`, `DaysUntilIntent`, `DanhNgonIntent` (xử lý qua `SiriBridge.kt`).
- **Home Screen Quick Actions**: Action `CONVERT` mở thẳng màn hình Đổi ngày (`ConvertDestination`).
- **Deep Links**: `lunaya://day/` (mở chi tiết/tờ lịch ngày).
- **WidgetKit & Apple Watch**: `WidgetPayloadPublisher` và `WatchDayCalculator` tái sử dụng `core.lunar` để tính ngày Âm, pha trăng (`LunayaMoonWidget`), tiết khí và đếm ngược ngày lễ (`LunayaCountdownWidget`).

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Thuật toán `LunarMath.kt` & `SolarTermMoment.kt`**: Cần dịch ngược hàm trong binary `Lunaya` để xác định app tính lịch Âm theo thuật toán thiên văn thời gian thực (Jean Meeus / Hồ Ngọc Đức) hay bảng tra nén (bit-packed table) cho giai đoạn 1900–2199.
2. **Múi giờ lịch sử**: Xác nhận xem `LunarMath` có áp dụng múi giờ UTC+8 cho miền Nam giai đoạn 1960–1975 hay đồng nhất UTC+7 (`Asia/Ho_Chi_Minh`) cho toàn bộ 1900–2199.
3. **Quy tắc tính Tháng Dần trong `DayDetailScreen`**: Xác nhận cụ thể màn hình chi tiết ngày dùng tháng âm lịch hay tháng tiết khí khi tra `sao_tot.json` / `sao_xau.json` và khởi Thanh Long.
4. **Cơ chế `HolidayPin`**: Kiểm tra cấu trúc lưu trữ `PinnedHolidays` trong DataStore và cách đồng bộ/backup qua `SharedPinnedHolidaysBackupTable`.
