# Lịch Vạn Niên, Thiên Văn & Tra Cứu Ngày

## Context & Entry

- **Phạm vi**: Cụm 1 của Lunaya Lịch Việt (`app.lunaya.lichviet` v1.0.16, build `498`), bao phủ lõi tính lịch Âm–Dương, thiên văn truyền thống và tra cứu ngày (`app.lunaya.calendar.core.lunar`, `ui.today`, `ui.month`, `ui.week`, `ui.year`, `ui.detail`, `ui.convert`, `ui.hours`, `ui.holidays`, `ui.search`, `ui.tools`).
- **Routes điều hướng (`app.lunaya.calendar.ui.nav.*`)**:

| Route Destination | Màn hình / Tệp UI chính | Vai trò |
|---|---|---|
| `TopDestination.Today` | `TodayScreen.kt`, `TodayPane.kt`, `LayoutRenderer.kt`, `DayComponents.kt` | Tờ lịch ngày (Âm/Dương, Can Chi, giờ tốt, tiết khí, pha trăng, danh ngôn, hình nền, việc hôm nay) |
| `TopDestination.Month` | `MonthScreen.kt`, `MonthPane.kt`, `BuildMonthGrid.kt`, `DayEventsPanel.kt` | Lưới lịch tháng đánh dấu ngày Hoàng Đạo, ngày lễ, sự kiện + bảng sự kiện trong ngày |
| `DayDetailDestination` | `ui.detail/DayDetailScreen.kt` | Chi tiết ngày (16 khối thông tin lịch pháp & phong thủy) |
| `WeekDestination` | `ui.week/WeekScreen.kt`, `WeekPane.kt` | Xem lịch theo tuần (`week_title`: `"Tuần %1$s – %2$s"`) |
| `YearDestination` | `ui.year/YearScreen.kt`, `BuildYearGrid.kt` | Tổng quan lịch năm (`year_title`: `"Năm %1$s"`) |
| `ConvertDestination` | `ui.convert/ConvertScreen.kt`, `ConvertModes.kt` | Đổi ngày Âm ↔ Dương, tính khoảng cách ngày, tra Can Chi / Nạp âm |
| `HoursDestination` | `ui.hours/HoursScreen.kt` | Tra cứu 12 khung Giờ Hoàng/Hắc Đạo & 6 cung Lục Nhâm |
| `HolidaysDestination` | `ui.holidays/HolidaysScreen.kt` | Danh sách 74 ngày lễ Âm/Dương, đếm ngược, ghim lễ (`HolidayPin`) |
| `SearchDestination` | `ui.search/SearchScreen.kt` | Tìm kiếm toàn cục & nhảy đến ngày Dương/Âm |
| `ToolsDestination` | `ui.tools/ToolsScreen.kt` | Trung tâm tiện ích & sắp xếp công cụ hay dùng |

- **Deep Links, Quick Actions, AppIntents & IPC**:
  - Deep link `lunaya://day/` và launch actions (`OPEN_DAY`, `CONVERT`, `OPEN_TOOL`) qua `LaunchActionBridge.kt`, `LaunchUrl.kt`, `LaunchIntentLedger.kt`.
  - Home Screen Quick Action `CONVERT` mở thẳng `ConvertDestination`.
  - Siri AppIntents (`SiriBridge.kt`): `NgayAmIntent`, `GioHoangDaoIntent`, `GioHoangDaoNgayIntent`, `TietKhiIntent`, `NgayLeIntent`, `DaysUntilIntent`, `DanhNgonIntent`, `MoLichIntent`, `ChuyenThangIntent`.
  - WidgetKit & Apple Watch (`LunayaWidget.appex` qua App Group `widget-data.json`): `WidgetPayloadPublisher` và `WatchDayCalculator` dùng `core.lunar` cho `LunayaWidget`, `LunayaMonthWidget`, `LunayaMoonWidget`, `LunayaCountdownWidget`.
- **Network endpoints**: Không có; toàn bộ tính toán và tra cứu chạy offline từ `core.lunar` và JSON tĩnh.

## Workflow & Rules

- **Xem lịch & Chi tiết ngày (`DayDetailScreen.kt`)**:
  - `MonthScreen.kt` đánh dấu ngày Hoàng Đạo với nhãn trợ năng `a11y_cell_good_day` (`"ngày hoàng đạo"`).
  - `DayDetailScreen.kt` hiển thị 16 khối: `LunarSolarBlock`, `GoodHoursBlock` (12 khung giờ Hoàng/Hắc đạo), `SuitableActivitiesBlock`, `TabooActivitiesBlock`, `MoonBlock`, `HolidayBlock` (liên kết `PrayerBlock`), `MansionBlock`, `StarsBlock`, `SolarTermBlock`, `DayOfficerBlock`, `AuspiciousDayBlock`, `FiveElementsBlock`, `ClashingAgesBlock`, `TabooDayBlock`, `AgeMatchBlock`, `NotesBlock`.
- **Đổi ngày & Công cụ tính ngày (`ConvertScreen.kt`, `ConvertModes.kt`, `ConvertLogic.kt`, `DateConverter`)**:
  - 3 chế độ:
    - `convert_mode_convert` (`"Đổi ngày"`): đổi Dương ↔ Âm, hỗ trợ `convert_leap_month` (`"Tháng nhuận"`).
    - `convert_mode_distance` (`"Khoảng cách"` — `DateDistancePane`, `DateDistance.kt`): tính khoảng cách ngày/tuần/tháng/năm, tuỳ chọn `convert_include_end` (`"Tính cả ngày cuối"`).
    - `convert_mode_sexagenary` (`"Can chi"` — `SexagenaryPane`, `SexagenaryYears.kt`, `NapAm.kt`): tra `convert_same_years` (`"Các năm cùng can chi"`) và `convert_nap_am_value` (`"Nạp âm: %1$s"`).
  - Validation & Error Handling (`ConvertResult` sealed class):
    - `OutOfRange` (`SharedConvertResultOutOfRange`): ngoài miền **1900–2199** → `convert_out_of_range` (`"Chỉ hỗ trợ năm 1900–2199"`).
    - `NoSuchLeapMonth` (`SharedConvertResultNoSuchLeapMonth`): năm âm không có tháng nhuận → `convert_no_leap` (`"Năm %1$s không có tháng nhuận %2$s"`).
    - `DayTooLarge` (`SharedConvertResultDayTooLarge`): vượt số ngày tháng âm (29/30) → `convert_month_too_short` (`"Tháng %1$s âm năm %2$s chỉ có %3$s ngày"`) hoặc `convert_leap_month_too_short` (`"Tháng %1$s nhuận năm %2$s chỉ có %3$s ngày"`).
    - `Invalid` (`SharedConvertResultInvalid`): ngày không hợp lệ → `convert_invalid` (`"Nhập ngày hợp lệ"`).
    - `Ok` (`SharedConvertResultOk`): chuyển đổi thành công.
- **Múi giờ tính lịch**: Hỗ trợ `"Asia/Ho_Chi_Minh"` và fallback `"Asia/Saigon"` (UTC+7) để xác định điểm Sóc và giao Tiết khí.
- **Luật 12 Thần Hoàng Đạo / Hắc Đạo (`HoursScreen.kt`, `hours_open`: `"Xem cả 12 khung giờ"`)**:
  - Thứ tự 12 thần theo *Hiệp Kỷ Biện Phương Thư*: `Thanh Long`, `Minh Đường`, `Thiên Hình`, `Chu Tước`, `Kim Quỹ`, `Bảo Quang`, `Bạch Hổ`, `Ngọc Đường`, `Thiên Lao`, `Huyền Vũ`, `Tư Mệnh`, `Câu Trận`.
  - **6 thần Hoàng Đạo** (`hours_than_0, 1, 4, 5, 7, 10`): `Thanh Long`, `Minh Đường`, `Kim Quỹ`, `Bảo Quang`, `Ngọc Đường`, `Tư Mệnh`.
  - **6 thần Hắc Đạo** (`hours_than_2, 3, 6, 8, 9, 11`): `Thiên Hình`, `Chu Tước`, `Bạch Hổ`, `Thiên Lao`, `Huyền Vũ`, `Câu Trận`.
  - **Bảng khởi Thanh Long** (giờ lấy Chi ngày; ngày lấy Chi tháng): `Dần, Thân` → `Tý`; `Mão, Dậu` → `Dần`; `Thìn, Tuất` → `Thìn`; `Tỵ, Hợi` → `Ngọ`; `Tý, Ngọ` → `Thân`; `Sửu, Mùi` → `Tuất`.
- **Lục Nhâm, Giờ Chạp, Ngày Kỵ & Sao**:
  - 6 cung Lục Nhâm (`hours_ln_0..5`): `Đại An`, `Lưu Liên`, `Tốc Hỷ`, `Xích Khẩu`, `Tiểu Cát`, `Không Vong`; kèm `GioChap.kt`, `NextGoodHour.kt`, `NextMidnight.kt`.
  - 4 ngày kỵ: `ky_nguyet_ky` (`"Nguyệt Kỵ"`), `ky_tam_nuong` (`"Tam Nương"`), `ky_sat_chu` (`"Sát Chủ"`), `ky_tho_tu` (`"Thọ Tử"`).
  - Sao tốt/xấu tra theo ma trận `(12 tháng âm) × (10 Thiên Can + 12 Địa Chi)`; Nhị Thập Bát Tú xoay vòng 28 ngày (`LunarMansions.kt`).
  - Tiết khí & Pha trăng (`SolarTermMoment.kt`, `MoonPhase.kt`, `tiet_khi_moment`: `"%1$s · %2$d/%3$d"`).
- **Ngày lễ, Tìm kiếm & Tiện ích**:
  - `HolidaysScreen.kt` (`YearHolidays.kt`, `HolidayOnDate.kt`, `HolidayMeanings.kt`): 74 ngày lễ Âm/Dương, đếm ngược (`HolidayCountdown`), ghim lễ (`HolidayPin`), chi tiết (`HolidaySheet`).
  - `SearchScreen.kt` (`GlobalSearch.kt`): trả về `SearchHit` (`HolidayHit`, `EventHit`, `NoteHit`, `ToolHit`, `GoToDate` với `search_go_to_date_lunar`: `"Mở ngày này (từ ngày âm)"`).
  - `ToolsScreen.kt` (`ToolUsage.kt`, `FrequentTools.kt`): trung tâm tiện ích và sắp xếp công cụ hay dùng.

## Data & State

- **Tệp Kotlin lõi (`app.lunaya.calendar.core.lunar` & domain)**: `LunarMath.kt`, `LunarCalendar`, `LunarDate`, `LunarAlmanac`, `LunarNaming.kt`, `LunarMansions.kt`, `LunarNewYearDays.kt`, `ThangAm.kt`, `MoonPhase.kt`, `SolarTermMoment.kt`, `SexagenaryYears.kt`, `NapAm.kt`, `NextGoodHour.kt`, `NextMidnight.kt`, `GioChap.kt`, `IsoDate.kt`, `DateDistance.kt`, `StaticContentRepository`.
- **JSON tài nguyên tĩnh (`composeResources/.../files/*.json`)**:
  - `holidays.json` (14.650 bytes, **74 phần tử**: 25 `isLunar: true`, 49 `isLunar: false`, 10 `isHoliday: true`, 74/74 có `background`; schema: `id, day, month, isLunar, isHoliday, name, background, nameEn`).
  - `holiday_styles.json` (31.730 bytes, `version: 1`, object `holidays` gồm 74 mục theo `holiday.id`: `group, required[], forbidden[], palette[5], cardTemplate`).
  - `nhi_thap_bat_tu.json` (26.529 bytes, **28 phần tử**: `index (0..27), title, name, nickname, verdict, body`).
  - `sao_tot.json` (18.403 bytes) & `sao_xau.json` (23.742 bytes): `{ note, data[12]: { can: string[10][], chi: string[12][] } }`.
- **SQLite & Persistence**: Không có bảng SQLDelight riêng; trạng thái ghim lễ `HolidayPin` (`HolidayPinAdapter`, `SharedPinnedHolidays`, `SharedPinnedHolidaysBackupTable`) lưu trong DataStore/Backup.
- **ObjC/Swift DTOs (`Shared*`)**: `SharedLunarDate`, `SharedSolarTermMoment`, `SharedLunarMansion`, `SharedLunarNewYearDay`, `SharedMonthDto`, `SharedMonthCellDto`, `SharedClockHourDto`, `SharedGoodHourSlot`, `SharedGoodHourCountdown`, `SharedHolidayCountdown`, `SharedConvertResult{Ok,Invalid,OutOfRange,NoSuchLeapMonth,DayTooLarge}`.

## Open Questions

- **Đã xác thực thuật toán Julian Day Number (`0x101a5f8f4..0x101a5f9b0`)**: Mã máy `arm64` chứa chính xác bộ hằng số chuyển đổi JDN của Fliegel–Van Flandern / Hồ Ngọc Đức (`amlich`: `4800`, `12`, `153`, `365`, `-32045` cho lịch Gregory và `-32083` cho lịch Julius).
- **Còn cần đối chiếu kiểm thử**: Xác nhận chi tiết xấp xỉ kinh độ Mặt Trời / điểm Sóc trong `LunarMath.kt` & `SolarTermMoment.kt` ở các năm biên và kiểm tra có xử lý riêng múi giờ lịch sử miền Nam giai đoạn 1960–1975 hay cố định UTC+7 (`Asia/Ho_Chi_Minh`).
