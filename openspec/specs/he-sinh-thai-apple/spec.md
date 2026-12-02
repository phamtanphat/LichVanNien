# Hệ Sinh Thái Apple (WidgetKit, Live Activity, Apple Watch, Siri AppIntents, StoreKit)

## Context & Entry

- **Phạm vi**: Tích hợp hệ sinh thái Apple của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498) thuộc các package `data.shared`, `watch`, `platform`, và extension `LunayaWidget.appex` (`app.lunaya.lichviet.widget`).
- **Entry Points & Giao diện**:
  - **Widget Extension (`PlugIns/LunayaWidget.appex`)**: `LunayaWidgetBundle` (SwiftUI thuần) đăng ký toàn bộ Widget, `PrepLiveActivity` và ControlWidget; đọc snapshot qua `LunayaProvider` (`TimelineProvider`).
  - **Siri & Shortcuts**: `SiriBridge.kt`, `PlanIntentBridge.kt` xử lý 12 AppIntents trong app chính (`Payload/Lunaya.app/Metadata.appintents/extract.actionsdata`); 3 AppIntents trong `LunayaWidget.appex/Metadata.appintents/extract.actionsdata`.
  - **Background Refresh**: `AppDelegate` & `BackgroundRefreshBridge.kt` đăng ký `BGTaskSchedulerPermittedIdentifiers = ["app.lunaya.lichviet.refresh"]`.
  - **StoreKit UI**: Mục Ủng hộ/Donate nằm trong `SettingsSectionDestination` (`ui.settings/SettingsScreen.kt`).
- **Tệp Kotlin & Swift Bridges (`iosApp`)**:
  - **WidgetKit**: `WidgetPayloadPublisher`, `WidgetPayloadStore.kt`, `WidgetHost`, `WidgetRefresh_ios.kt`, `SharedContainer_ios.kt` ↔ `WidgetKitBridgeImpl` (Swift).
  - **Apple Watch**: `WatchLogic.kt`, `WatchPayload.kt`, `WatchDayCalculator`, `WatchCommandBridge.kt`, `WatchTodoApply.kt`, `WatchSender_ios.kt` ↔ `WatchBridgeImpl` + `WatchCommandQueue` (Swift, `WCSession`).
  - **Live Activity**: `PrepActivityService` ↔ `PrepActivityBridgeImpl` (Swift, `ActivityKit`).
  - **StoreKit IAP**: `Donate.kt`, `Donate_ios.kt`, `DonateStore` ↔ `DonateBridgeImpl` (Swift, StoreKit 2).
- **Kênh IPC & Apple Frameworks**:
  - **App Group Shared Container**: `group.app.lunaya.lichviet` (`SharedContainer_ios.kt`), chia sẻ 3 tệp JSON: `widget-data.json`, `watch-data.json`, `resolved-theme.json`.
  - **Frameworks**: `WidgetKit`, `ActivityKit`, `AppIntents`, `WatchConnectivity` (`WCSession`), `StoreKit`, `BackgroundTasks`.

## Workflow & Rules

- **WidgetKit (7 Widget chính + `ToolWidgetOf` + 2 ControlWidget iOS 18+)**:
  - `LunayaWidget` (`app.lunaya.lichviet.widget`): Tờ lịch ngày (âm/dương, can chi, giờ tốt, danh ngôn).
  - `LunayaMonthWidget` (`app.lunaya.lichviet.widget.month`): Lịch tháng có nút chuyển tháng/tuần tương tác qua `ChuyenThangIntent`.
  - `LunayaMoonWidget` (`app.lunaya.lichviet.widget.moon`): Pha trăng.
  - `LunayaPlanWidget` (`app.lunaya.lichviet.widget.plan`): Kế hoạch hôm nay trên Home Screen.
  - `LunayaPlanLockWidget` (`app.lunaya.lichviet.widget.plan.today`): Kế hoạch hôm nay trên Lock Screen.
  - `LunayaCountdownWidget` (`app.lunaya.lichviet.widget.countdown`): Đếm ngược sự kiện.
  - `LunayaClockWidget` (`app.lunaya.lichviet.widget.clock`): Đồng hồ giờ Hoàng Đạo & báo thức.
  - `ToolWidgetOf<SpecHolidays | SpecGoodDay>` (tiền tố `app.lunaya.lichviet.tool.`): Widget công cụ ngày lễ / ngày tốt.
  - `OpenCalendarControl` (`app.lunaya.lichviet.control.open`) & `DreamNoteControl` (`app.lunaya.lichviet.control.dream`): Control Center Widget iOS 18+.
  - `WidgetPayloadPublisher` ghi `widget-data.json` vào App Group và gọi `WidgetKitBridgeImpl` reload timeline.
- **Live Activity (`PrepLiveActivity`)**:
  - `PrepActivityService` gọi `PrepActivityBridgeImpl` để khởi tạo, cập nhật và kết thúc `Activity<PrepActivityAttributes>` hiển thị tiến trình chuẩn bị sự kiện trên Lock Screen / Dynamic Island (`PrepActivityLockView`).
- **Apple Watch (`WatchConnectivity`)**:
  - `WatchDayCalculator` tạo `WatchPayload` (`watch-data.json`) gồm lịch nhiều tháng, kế hoạch ngày, đếm ngược và chuỗi hiển thị gửi sang Watch qua `WatchBridgeImpl` (`WCSession`).
  - Lệnh đánh dấu hoàn thành việc từ Watch (`WatchTodoCommand`) được xếp vào `WatchCommandQueue`, chuyển qua `WatchCommandBridge.kt` và áp dụng ngược vào DB chính qua `WatchTodoApply.kt` (dùng `seq` để đảm bảo thứ tự và chống trùng lặp).
- **15 Siri & Widget AppIntents**:
  - **12 Main AppIntents**:
    - `AddTodoIntent` (*"Thêm việc"*): tham số `task: Việc (primitive)`, `date: Ngày (primitive)` — thêm việc cả ngày vào Kế hoạch.
    - `TodayPlanIntent` (*"Việc hôm nay"*): trả về sự kiện và việc chưa xong hôm nay.
    - `NgayAmIntent` (*"Ngày âm hôm nay"*): trả về ngày âm lịch và can chi hôm nay.
    - `GioHoangDaoIntent` (*"Giờ hoàng đạo hôm nay"*): khung giờ tốt hôm nay.
    - `GioHoangDaoNgayIntent` (*"Giờ hoàng đạo ngày khác"*): tham số `lechNgay: Số ngày kể từ hôm nay (primitive)`.
    - `TietKhiIntent` (*"Tiết khí hiện tại"*): tiết khí hôm nay và ý nghĩa.
    - `NgayLeIntent` (*"Ngày lễ sắp tới"*): ngày lễ lớn gần nhất và số ngày còn lại.
    - `DaysUntilIntent` (*"Còn bao nhiêu ngày"*): tham số `name: Sự kiện (primitive)` — số ngày tới sự kiện/ngày lễ.
    - `DanhNgonIntent` (*"Danh ngôn hôm nay"*): câu danh ngôn khớp với tờ lịch ngày.
    - `OpenQuickNoteIntent` (*"Ghi nhanh"*): mở bản ghi mới trong Sổ ghi nhanh.
    - `WriteMemoryIntent` (*"Ghi nhanh"*): biến thể mở bản ghi mới trong Sổ ghi nhanh (viết ký ức).
    - `MoLichIntent` (*"Mở Lịch Việt"*): mở ứng dụng Lịch Việt.
  - **3 Widget Extension AppIntents**:
    - `ChuyenThangIntent` (*"Đổi tháng trên widget"*): tham số `buoc: Bước (primitive)`, `laTuan: Tuần (primitive)`, lưu trạng thái qua key `widget.month.page.month` / `widget.month.offset.`.
    - `MoLichIntent` (*"Mở Lịch Việt"*), `OpenQuickNoteIntent` (*"Ghi nhanh"*).
- **Ủng hộ Nhà phát triển (StoreKit 2)**:
  - `DonateStore` gọi `DonateBridgeImpl` tải 3 gói tip (`donate.coffee`, `donate.lunch`, `donate.generous`) và xử lý giao dịch. Báo lỗi chuẩn hoá: `"App Store trả lỗi: "` / `"App Store không trả sản phẩm nào cho "`.

## Data & State

- **`WidgetPayload` (`widget-data.json`)**:
  - Ngày & Âm lịch: `solarDay` (`ngay`), `weekday`, `monthYear`, `canChi`, `goodHours` (`gioHoangDao`), `travelDirections` (`huongXuatHanh`), `isGoodDay` (`ngayHoangDao`), `goodDayLabel` (`nhanHoangDao`).
  - Mặt trăng & Con giáp: `moonLit`, `moonWaxing`, `moonPhase`, `zodiacPng`, `zodiacPngs`, `zodiacMaskPngs`.
  - Lưới tháng: `monthGrid`, `monthHeaders`, `monthTitle` sử dụng `MonthDto(y=, m=, ti=, cells=)` và `MonthCellDto(d=, l=, im=, r=, t=)`.
  - Đồng hồ & Công cụ: `clock` (`ClockPayloadDto(alarms=)` chứa `ClockAlarmDto(id=, at=, time=, detail=)` và `ClockHourDto(start=, good=)`), `tools` (`ToolEntry(id=, line=, image=, nextDayLine=, backImage=, summary=)`).
  - Kế hoạch & Đếm ngược: `PlanDayDto(date=)` chứa `PlanItemDto(title=, startMs=, isTask=, done=, prep=, due=)`, `CountdownDto(title=, jd=)`.
- **`WatchPayload` & `WatchTodoCommand` (`watch-data.json`)**:
  - `WatchPayload(v=, builtOn=, months=, plan=, strings=, countdowns=)`.
  - Các DTO phụ: `WatchDayFacts(date=, goodChi=)`, `GoodHourSlot(chiIndex=, endMs=)`, `UpNext(date=, item=)`, `HolidayCountdown(name=)`.
  - `WatchTodoCommand(id=, ..., seq=)`.
- **`PrepActivityAttributes` (đã xác thực qua `__swift5_reflstr` & `PrepActivityBridgeImpl` @ `0x100021168`)**:
  - Kotlin: `PrepActivity(eventId=)`, `PrepActivityView(key=, subtitle=)`.
  - Swift Bridge selectors: `showView:` (`0x100021168`), `endAll` (`0x10002169c`).
  - Swift ActivityKit: `PrepActivityAttributes(key: String)` kèm `ContentState(title, subtitle, done, total, next, startAt)`.
- **StoreKit (`DonateTier` & `DonateStore` State)**:
  - Enum `DonateTier`: `COFFEE` (`donate.coffee`), `LUNCH` (`donate.lunch`), `GENEROUS` (`donate.generous`).
  - Trạng thái `DonateStore`: `Loading`, `Ready(offers=)`, `Unavailable(detail=)`, `Unreachable(detail=)`.

## Open Questions

- **Schema chi tiết**: Chưa rõ toàn bộ các trường bên trong `PrepActivityAttributes.ContentState` và các trường trung gian của `WatchTodoCommand` ngoài `id` và `seq`.
- **Chính sách làm mới & Dung lượng**: Chưa rõ tần suất `LunayaProvider` yêu cầu làm mới timeline (theo giờ Hoàng Đạo hay theo nửa đêm) và số lượng ngày/tháng tối đa đóng gói trong `WatchPayload.months`.
- **Đề xuất phân tích sâu**: Kiểm tra binary `LunayaWidget` bằng `swift-demangle` / Hopper quanh `LunayaProvider` và `PrepActivityAttributes` để xác nhận chính xác `TimelineReloadPolicy`.
