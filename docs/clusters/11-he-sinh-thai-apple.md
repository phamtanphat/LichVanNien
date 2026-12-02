# Cụm 11: Hệ Sinh Thái Apple (WidgetKit, Live Activity, Apple Watch, Siri AppIntents, StoreKit)

> **Phạm vi & Phương pháp**: Phân tích tĩnh dựa trên `Metadata.appintents/extract.actionsdata` (App chính & Widget Extension), `widget-strings.txt`, `lunaya-strings.txt`, `utf16-full.txt`, `objc-shared-classes.txt` và `strings-vi-strings.tsv` của **Lunaya Lịch Việt** (`app.lunaya.lichviet` v1.0.16, build 498). Không chạy app; mọi nhận định được phân tách rõ giữa **Quan sát**, **Suy luận** và **Chưa rõ**.

---

## 1. Tóm tắt nghiệp vụ

- **Quan sát**:
  - **WidgetKit (7 Widget chính + ToolWidget + 2 ControlWidget)**: Hiển thị tờ lịch ngày (`LunayaWidget`), lịch tháng có nút chuyển tháng/tuần tương tác (`LunayaMonthWidget` + `ChuyenThangIntent`), pha trăng (`LunayaMoonWidget`), kế hoạch hôm nay trên Home Screen (`LunayaPlanWidget`) và Lock Screen (`LunayaPlanLockWidget`), đếm ngược sự kiện (`LunayaCountdownWidget`), đồng hồ giờ Hoàng Đạo & báo thức (`LunayaClockWidget`), widget công cụ (`ToolWidgetOf<SpecHolidays | SpecGoodDay>`), và 2 Control Center Widget iOS 18+ (`OpenCalendarControl`, `DreamNoteControl`).
  - **Live Activity (`PrepLiveActivity`)**: Hiển thị tiến trình chuẩn bị sự kiện trực tiếp trên Lock Screen / Dynamic Island (`PrepActivityAttributes`, `PrepActivityLockView`), đồng bộ trạng thái qua `PrepActivityService`.
  - **Apple Watch (`WatchConnectivity`)**: Đẩy dữ liệu lịch nhiều tháng, kế hoạch ngày, đếm ngược và chuỗi hiển thị (`watch-data.json`) sang Apple Watch; nhận lệnh đánh dấu hoàn thành việc (`WatchTodoCommand`) từ Watch qua hàng đợi `WatchCommandQueue` để cập nhật ngược về DB chính (`WatchTodoApply.kt`).
  - **Siri & Shortcuts (15 AppIntents: 12 App chính + 3 Widget)**: Cho phép hỏi ngày âm, giờ hoàng đạo hôm nay/ngày khác, tiết khí, ngày lễ sắp tới, đếm ngược đến sự kiện, xem việc hôm nay, đọc danh ngôn trên tờ lịch, thêm việc mới, mở Sổ ghi nhanh (Memory/Quick Note) và điều hướng widget.
  - **Ủng hộ nhà phát triển (StoreKit In-App Purchase)**: 3 gói tip (`COFFEE`, `LUNCH`, `GENEROUS`) quản lý qua `DonateStore` và `DonateBridgeImpl`.

---

## 2. Kiến trúc kỹ thuật

### 2.1. Các thành phần & Luồng dữ liệu (**Quan sát** từ `objc-shared-classes.txt`, `widget-strings.txt`, `lunaya-strings.txt`)
- **Shared Container (App Group)**: `group.app.lunaya.lichviet` (`SharedContainer_ios.kt`). App chính ghi 3 tệp JSON dùng chung:
  - `widget-data.json` (snapshot cho WidgetKit)
  - `watch-data.json` (snapshot cho Apple Watch)
  - `resolved-theme.json` (theme đã giải mã để đồng bộ giao diện — **Suy luận**)
- **Kotlin → Swift Bridges (`iosApp`)**:
  - `WidgetKitBridgeImpl`: Nhận `WidgetPayload` từ `WidgetPayloadPublisher` và gọi reload timeline WidgetKit.
  - `WatchBridgeImpl` + `WatchCommandQueue`: Gửi `WatchPayload` qua `WCSession` và xếp hàng `WatchTodoCommand` nhận từ Watch.
  - `PrepActivityBridgeImpl`: Khởi tạo/cập nhật/kết thúc `Activity<PrepActivityAttributes>` qua ActivityKit.
  - `DonateBridgeImpl`: Tải sản phẩm và thực hiện giao dịch StoreKit 2 cho `DonateStore`.
- **Extension `LunayaWidget.appex` (SwiftUI thuần)**: Chạy `LunayaWidgetBundle`, đọc trực tiếp `widget-data.json` trong `group.app.lunaya.lichviet` qua `LunayaProvider` (`TimelineProvider`).

```mermaid
flowchart TD
    KMP["KMP Domain & Repositories"] --> WPP["WidgetPayloadPublisher"]
    KMP --> WDC["WatchDayCalculator"]
    KMP --> PAS["PrepActivityService"]
    KMP --> DS["DonateStore"]
    WPP -->|"Ghi widget-data.json"| AG["App Group: group.app.lunaya.lichviet"]
    AG -->|"Đọc snapshot"| WB["LunayaWidgetBundle (LunayaWidget.appex)"]
    WDC -->|"watch-data.json"| WBR["WatchBridgeImpl (WCSession)"]
    WBR <-->|"WatchTodoCommand"| WCQ["WatchCommandQueue -> WatchTodoApply"]
    PAS --> PAB["PrepActivityBridgeImpl (ActivityKit)"]
    DS --> DBR["DonateBridgeImpl (StoreKit)"]
```

---

## 3. Mô hình dữ liệu

### 3.1. `WidgetPayload` (`widget-data.json`) (**Quan sát** từ `utf16-full.txt` dòng 89881–89979)
- **Trường chính của `WidgetPayload`**:
  - Ngày & Âm lịch: `solarDay` (`ngay`), `weekday`, `monthYear`, `canChi`, `goodHours` (`gioHoangDao`), `travelDirections` (`huongXuatHanh`), `isGoodDay` (`ngayHoangDao`), `goodDayLabel` (`nhanHoangDao`).
  - Mặt trăng & Con giáp: `moonLit`, `moonWaxing`, `moonPhase`, `zodiacPng`, `zodiacPngs`, `zodiacMaskPngs`.
  - Lưới tháng: `monthGrid`, `monthHeaders`, `monthTitle` (dùng `MonthDto(y=, m=, ti=, cells=)` và `MonthCellDto(d=, l=, im=, r=, t=)`).
  - Đồng hồ & Công cụ: `clock` (`ClockPayloadDto(alarms=)` với `ClockAlarmDto(id=, at=, time=, detail=)` và `ClockHourDto(start=, good=)`), `tools` (`ToolEntry(id=, line=, image=, nextDayLine=, backImage=, summary=)`).
  - Kế hoạch & Đếm ngược: `PlanDayDto(date=)` chứa `PlanItemDto(title=, startMs=, isTask=, done=, prep=, due=)`, `CountdownDto(title=, jd=)`.

### 3.2. `WatchPayload` & `WatchTodoCommand` (**Quan sát** từ `utf16-full.txt` dòng 89871–89880, 103775–103784)
- `WatchPayload(v=, builtOn=, months=, plan=, strings=, countdowns=)` lưu tại `watch-data.json`.
- `WatchDayFacts(date=, goodChi=)`, `GoodHourSlot(chiIndex=, endMs=)`, `UpNext(date=, item=)`, `HolidayCountdown(name=)`.
- `WatchTodoCommand(id=, ..., seq=)` — có số thứ tự `seq` để đảm bảo thứ tự/chống trùng lặp khi áp dụng về DB (**Suy luận**).

### 3.3. `PrepActivityAttributes` (**Quan sát** từ `utf16-full.txt` dòng 90484, 95432; `widget-strings.txt` dòng 71–72)
- Kotlin model: `PrepActivity(eventId=)` và `PrepActivityView(key=, subtitle=)`.
- Swift ActivityKit: `PrepActivityAttributes` kèm `ContentState`.

---

## 4. Luật nghiệp vụ & thuật toán quan sát được

### 4.1. Danh sách đầy đủ 15 AppIntents (**Quan sát** từ `extract.actionsdata` của Main App & Widget)
**12 AppIntents trong Main App (`Payload/Lunaya.app/Metadata.appintents/extract.actionsdata`)**:

| Identifier | Tiêu đề (`title.key`) | Tham số (`parameters`) | Mô tả nghiệp vụ |
|---|---|---|---|
| `AddTodoIntent` | Thêm việc | `task: Việc (primitive)`, `date: Ngày (primitive)` | Thêm một việc cả ngày vào Kế hoạch |
| `TodayPlanIntent` | Việc hôm nay | *(không)* | Trả về sự kiện và việc chưa xong của hôm nay |
| `NgayAmIntent` | Ngày âm hôm nay | *(không)* | Trả về ngày âm lịch và can chi hôm nay |
| `GioHoangDaoIntent` | Giờ hoàng đạo hôm nay | *(không)* | Các khung giờ tốt trong ngày hôm nay |
| `GioHoangDaoNgayIntent` | Giờ hoàng đạo ngày khác | `lechNgay: Số ngày kể từ hôm nay (primitive)` | Giờ tốt của ngày cách hôm nay `lechNgay` ngày |
| `TietKhiIntent` | Tiết khí hiện tại | *(không)* | Tiết khí hôm nay và ý nghĩa |
| `NgayLeIntent` | Ngày lễ sắp tới | *(không)* | Ngày lễ lớn gần nhất và số ngày còn lại |
| `DaysUntilIntent` | Còn bao nhiêu ngày | `name: Sự kiện (primitive)` | Số ngày tới một sự kiện hoặc ngày lễ |
| `DanhNgonIntent` | Danh ngôn hôm nay | *(không)* | Câu danh ngôn đúng câu trên tờ lịch ngày |
| `OpenQuickNoteIntent` | Ghi nhanh | *(không)* | Mở bản ghi mới trong Sổ ghi nhanh |
| `WriteMemoryIntent` | Ghi nhanh | *(không)* | Mở bản ghi mới trong Sổ ghi nhanh (biến thể viết ký ức) |
| `MoLichIntent` | Mở Lịch Việt | *(không)* | Mở ứng dụng Lịch Việt |

**3 AppIntents trong Widget Extension (`LunayaWidget.appex/Metadata.appintents/extract.actionsdata`)**:
- `ChuyenThangIntent` (*"Đổi tháng trên widget"*): tham số `buoc: Bước (primitive)`, `laTuan: Tuần (primitive)` — chuyển trang tháng/tuần trực tiếp trên widget qua key `widget.month.page.month` / `widget.month.offset.`.
- `MoLichIntent` (*"Mở Lịch Việt"*): không tham số.
- `OpenQuickNoteIntent` (*"Ghi nhanh"*): không tham số.

### 4.2. Định danh Widget & ControlWidget (`widget-strings.txt` dòng 1348–1378)
- `LunayaWidget`: `app.lunaya.lichviet.widget`
- `LunayaMonthWidget`: `app.lunaya.lichviet.widget.month`
- `LunayaMoonWidget`: `app.lunaya.lichviet.widget.moon`
- `LunayaPlanWidget`: `app.lunaya.lichviet.widget.plan`
- `LunayaPlanLockWidget`: `app.lunaya.lichviet.widget.plan.today`
- `LunayaCountdownWidget`: `app.lunaya.lichviet.widget.countdown`
- `LunayaClockWidget`: `app.lunaya.lichviet.widget.clock`
- `ToolWidgetOf<SpecHolidays | SpecGoodDay>`: tiền tố `app.lunaya.lichviet.tool.`
- `OpenCalendarControl`: `app.lunaya.lichviet.control.open`
- `DreamNoteControl`: `app.lunaya.lichviet.control.dream`

### 4.3. Gói Ủng Hộ StoreKit (`DonateTier`) (**Quan sát** từ `utf16-full.txt` dòng 95379–95394)
- Enum `DonateTier`: `COFFEE`, `LUNCH`, `GENEROUS`.
- Product IDs trên App Store: `donate.coffee`, `donate.lunch`, `donate.generous`.
- Trạng thái `DonateStore`: `Loading`, `Ready(offers=)`, `Unavailable(detail=)`, `Unreachable(detail=)`, lỗi `"App Store trả lỗi: "` / `"App Store không trả sản phẩm nào cho "`.

---

## 5. Tích hợp ngoài / nền tảng

- **App Group**: `group.app.lunaya.lichviet` (chia sẻ `widget-data.json`, `watch-data.json`, `resolved-theme.json`).
- **Background Tasks**: `BGTaskSchedulerPermittedIdentifiers` = `["app.lunaya.lichviet.refresh"]` (`BackgroundRefreshBridge.kt`) làm mới snapshot widget và nhắc lịch nền.
- **Apple Frameworks**: `WidgetKit`, `ActivityKit` (Live Activity), `AppIntents` (Siri/Shortcuts/Interactive Widget/ControlWidget iOS 18+), `WatchConnectivity` (`WCSession`), `StoreKit` (IAP).

---

## 6. Câu hỏi mở & đề xuất phân tích sâu

1. **Chưa rõ** cấu trúc chi tiết các trường bên trong `PrepActivityAttributes.ContentState` và `WatchTodoCommand` ngoài `id` và `seq`.
2. **Chưa rõ** tần suất `TimelineProvider` (`LunayaProvider`) yêu cầu làm mới theo giờ Hoàng Đạo hay theo nửa đêm, và số lượng ngày/tháng tối đa đóng gói trong `WatchPayload.months`.
3. **Đề xuất**: Kiểm tra binary `LunayaWidget` bằng `swift-demangle` / Hopper quanh `LunayaProvider` và `PrepActivityAttributes` để xác nhận chính xác chu kỳ `TimelineReloadPolicy`.
